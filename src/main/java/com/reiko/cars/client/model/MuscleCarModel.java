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
 * Muscle Car: the same model as {@code blockbench/muscle_car.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/muscle_car.png}, by {@code tools/models/build.py muscle_car}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class MuscleCarModel {
    private static final Set<Direction> EDU = EnumSet.of(Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> NDU = EnumSet.of(Direction.NORTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NED = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NEDU = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NS = EnumSet.of(Direction.NORTH, Direction.SOUTH);
    private static final Set<Direction> NSD = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.DOWN);
    private static final Set<Direction> NSDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSED = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NSEDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSEU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.UP);
    private static final Set<Direction> NSU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.UP);
    private static final Set<Direction> NSWD = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> NSWDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSWE = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> NSWED = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NSWEU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> NSWU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> NU = EnumSet.of(Direction.NORTH, Direction.UP);
    private static final Set<Direction> NWD = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWED = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWEU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> S = EnumSet.of(Direction.SOUTH);
    private static final Set<Direction> SD = EnumSet.of(Direction.SOUTH, Direction.DOWN);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SED = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWD = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> SWDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWE = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> SWED = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> WD = EnumSet.of(Direction.WEST, Direction.DOWN);
    private static final Set<Direction> WE = EnumSet.of(Direction.WEST, Direction.EAST);

    private MuscleCarModel() {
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
        signalR(root);
        signalL(root);
        return LayerDefinition.create(mesh, 256, 128);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(148, 105).addBox(-12.8F, -8.0F, -29.4F, 25.6F, 2.0F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(108, 121).addBox(-0.8942F, -1.1355F, 0.0F, 1.7743F, 1.8707F, 0.0F, N), PartPose.offsetAndRotation(-12.375F, -5.6F, -28.8F, -0.0129F, 0.9321F, -0.6324F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(112, 121).addBox(-0.8801F, -1.1355F, 0.0F, 1.7743F, 1.8707F, 0.0F, N), PartPose.offsetAndRotation(12.375F, -5.6F, -28.8F, -0.0129F, -0.9321F, 0.6324F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(33, 116).addBox(-2.4041F, -0.9435F, 0.0F, 4.8083F, 1.8869F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -4.9F, -26.1F, -0.7822F, 1.2706F, -1.176F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(43, 116).addBox(-2.4041F, -0.9435F, 0.0F, 4.8083F, 1.8869F, 0.0F, N), PartPose.offsetAndRotation(13.1F, -4.9F, -26.1F, -0.7822F, -1.2706F, 1.176F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(0, 93).addBox(-2.5416F, -1.8333F, 0.0F, 4.92F, 3.0911F, 0.0F, N), PartPose.offsetAndRotation(-13.55F, -7.1F, -26.1F, -1.1134F, 1.2753F, -1.2075F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(10, 93).addBox(-2.3783F, -1.8333F, 0.0F, 4.92F, 3.0911F, 0.0F, N), PartPose.offsetAndRotation(13.55F, -7.1F, -26.1F, -1.1134F, -1.2753F, 1.2075F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(34, 103).addBox(-2.1473F, -0.9577F, 0.0F, 4.2899F, 2.0145F, 0.0F, N), PartPose.offsetAndRotation(-13.525F, -9.35F, -26.1F, 0.2538F, 1.4462F, 0.3865F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(43, 103).addBox(-2.1426F, -0.9577F, 0.0F, 4.2899F, 2.0145F, 0.0F, N), PartPose.offsetAndRotation(13.525F, -9.35F, -26.1F, 0.2538F, -1.4462F, -0.3865F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(103, 117).addBox(-2.1178F, -0.8635F, 0.0F, 4.2356F, 1.727F, 0.0F, N), PartPose.offsetAndRotation(-13.075F, -11.1F, -26.1F, -0.0053F, 1.4433F, 0.3805F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(112, 117).addBox(-2.1178F, -0.8635F, 0.0F, 4.2356F, 1.727F, 0.0F, N), PartPose.offsetAndRotation(13.075F, -11.1F, -26.1F, -0.0053F, -1.4433F, -0.3805F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(12, 103).addBox(-2.542F, -1.0567F, 0.0F, 5.0799F, 2.2126F, 0.0F, N), PartPose.offsetAndRotation(-13.825F, -9.45F, -21.5F, 1.0337F, 1.5274F, 1.1526F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(23, 103).addBox(-2.538F, -1.0567F, 0.0F, 5.0799F, 2.2126F, 0.0F, N), PartPose.offsetAndRotation(13.825F, -9.45F, -21.5F, 1.0337F, -1.5274F, -1.1526F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(209, 115).addBox(-2.528F, -0.8631F, 0.0F, 5.0559F, 1.7262F, 0.0F, N), PartPose.offsetAndRotation(-13.375F, -11.3F, -21.5F, 0.7208F, 1.5261F, 1.1071F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(220, 115).addBox(-2.528F, -0.8631F, 0.0F, 5.0559F, 1.7262F, 0.0F, N), PartPose.offsetAndRotation(13.375F, -11.3F, -21.5F, 0.7208F, -1.5261F, -1.1071F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(96, 113).addBox(-4.8187F, -0.9656F, 0.0F, 9.6375F, 1.9311F, 0.0F, N), PartPose.offsetAndRotation(-13.25F, -4.3F, -14.2F, -2.771F, 1.5292F, 3.1416F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(116, 113).addBox(-4.8187F, -0.9656F, 0.0F, 9.6375F, 1.9311F, 0.0F, N), PartPose.offsetAndRotation(13.25F, -4.3F, -14.2F, -2.771F, -1.5292F, -3.1416F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(224, 85).addBox(-4.8083F, -1.6031F, 0.0F, 9.6167F, 3.2062F, 0.0F, N), PartPose.offsetAndRotation(-13.7F, -6.8F, -14.2F, -3.0792F, 1.5292F, 3.1416F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(0, 89).addBox(-4.8083F, -1.6031F, 0.0F, 9.6167F, 3.2062F, 0.0F, N), PartPose.offsetAndRotation(13.7F, -6.8F, -14.2F, -3.0792F, -1.5292F, -3.1416F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(128, 100).addBox(-4.8213F, -1.1318F, 0.0F, 9.6422F, 2.3133F, 0.0F, N), PartPose.offsetAndRotation(-13.675F, -9.525F, -14.2F, 2.7909F, 1.5273F, 2.9012F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(148, 100).addBox(-4.8208F, -1.1318F, 0.0F, 9.6422F, 2.3133F, 0.0F, N), PartPose.offsetAndRotation(13.675F, -9.525F, -14.2F, 2.7909F, -1.5273F, -2.9012F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(136, 113).addBox(-4.8263F, -0.8632F, 0.0F, 9.6526F, 1.7264F, 0.0F, N), PartPose.offsetAndRotation(-13.225F, -11.45F, -14.2F, 2.5112F, 1.5279F, 2.8966F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(156, 113).addBox(-4.8263F, -0.8632F, 0.0F, 9.6526F, 1.7264F, 0.0F, N), PartPose.offsetAndRotation(13.225F, -11.45F, -14.2F, 2.5112F, -1.5279F, -2.8966F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(104, 111).addBox(-6.1565F, -0.9656F, 0.0F, 12.313F, 1.9313F, 0.0F, N), PartPose.offsetAndRotation(-12.95F, -4.3F, -3.15F, -2.7707F, 1.5545F, -3.1416F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(129, 111).addBox(-6.1565F, -0.9656F, 0.0F, 12.313F, 1.9313F, 0.0F, N), PartPose.offsetAndRotation(12.95F, -4.3F, -3.15F, -2.7707F, -1.5545F, 3.1416F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(174, 85).addBox(-6.1524F, -1.6031F, 0.0F, 12.3049F, 3.2062F, 0.0F, N), PartPose.offsetAndRotation(-13.4F, -6.8F, -3.15F, -3.0792F, 1.5545F, 3.1416F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(199, 85).addBox(-6.1524F, -1.6031F, 0.0F, 12.3049F, 3.2062F, 0.0F, N), PartPose.offsetAndRotation(13.4F, -6.8F, -3.15F, -3.0792F, -1.5545F, -3.1416F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(78, 100).addBox(-6.1528F, -1.1568F, 0.0F, 12.3057F, 2.3135F, 0.0F, N), PartPose.offsetAndRotation(-13.375F, -9.55F, -3.15F, 3.0333F, 1.5545F, 3.1416F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(103, 100).addBox(-6.1528F, -1.1568F, 0.0F, 12.3057F, 2.3135F, 0.0F, N), PartPose.offsetAndRotation(13.375F, -9.55F, -3.15F, 3.0333F, -1.5545F, -3.1416F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(154, 111).addBox(-6.1561F, -0.8635F, 0.0F, 12.3122F, 1.727F, 0.0F, N), PartPose.offsetAndRotation(-12.925F, -11.5F, -3.15F, 2.7558F, 1.5545F, -3.1416F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(179, 111).addBox(-6.1561F, -0.8635F, 0.0F, 12.3122F, 1.727F, 0.0F, N), PartPose.offsetAndRotation(12.925F, -11.5F, -3.15F, 2.7558F, -1.5545F, 3.1416F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(176, 113).addBox(-4.0296F, -0.9654F, 0.0F, 8.0593F, 1.9308F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -4.3F, 7.0F, 0.3702F, 1.5084F, 0.0F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(193, 113).addBox(-4.0296F, -0.9654F, 0.0F, 8.0593F, 1.9308F, 0.0F, N), PartPose.offsetAndRotation(13.1F, -4.3F, 7.0F, 0.3702F, -1.5084F, 0.0F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(20, 89).addBox(-4.1559F, -1.7475F, 0.0F, 8.2894F, 3.7937F, 0.0F, N), PartPose.offsetAndRotation(-13.55F, -6.95F, 7.0F, 0.9135F, 1.4722F, 0.8587F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(37, 89).addBox(-4.1335F, -1.7475F, 0.0F, 8.2894F, 3.7937F, 0.0F, N), PartPose.offsetAndRotation(13.55F, -6.95F, 7.0F, 0.9135F, -1.4722F, -0.8587F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(238, 99).addBox(-4.1619F, -1.2246F, 0.0F, 8.3071F, 2.5975F, 0.0F, N), PartPose.offsetAndRotation(-13.525F, -9.925F, 7.0F, 0.9704F, 1.4439F, 1.0759F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(168, 100).addBox(-4.1452F, -1.2246F, 0.0F, 8.3071F, 2.5975F, 0.0F, N), PartPose.offsetAndRotation(13.525F, -9.925F, 7.0F, 0.9704F, -1.4439F, -1.0759F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(210, 113).addBox(-4.1021F, -0.8607F, 0.0F, 8.2042F, 1.7215F, 0.0F, N), PartPose.offsetAndRotation(-13.075F, -11.95F, 7.0F, 0.6738F, 1.4428F, 1.0637F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(227, 113).addBox(-4.1021F, -0.8607F, 0.0F, 8.2042F, 1.7215F, 0.0F, N), PartPose.offsetAndRotation(13.075F, -11.95F, 7.0F, 0.6738F, -1.4428F, -1.0637F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(0, 114).addBox(-4.0296F, -0.9654F, 0.0F, 8.0593F, 1.9308F, 0.0F, N), PartPose.offsetAndRotation(-13.6F, -4.3F, 15.0F, 0.3702F, 1.5084F, 0.0F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(17, 114).addBox(-4.0296F, -0.9654F, 0.0F, 8.0593F, 1.9308F, 0.0F, N), PartPose.offsetAndRotation(13.6F, -4.3F, 15.0F, 0.3702F, -1.5084F, 0.0F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(135, 76).addBox(-4.1187F, -1.9997F, 0.0F, 8.2274F, 4.1989F, 0.0F, N), PartPose.offsetAndRotation(-14.05F, -7.2F, 15.0F, 0.7129F, 1.49F, 0.6646F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(152, 76).addBox(-4.1087F, -1.9997F, 0.0F, 8.2274F, 4.1989F, 0.0F, N), PartPose.offsetAndRotation(14.05F, -7.2F, 15.0F, 0.7129F, -1.49F, -0.6646F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(185, 102).addBox(-4.112F, -1.3526F, 0.0F, 8.2166F, 2.8045F, 0.0F, N), PartPose.offsetAndRotation(-14.025F, -10.55F, 15.0F, 0.7898F, 1.4743F, 0.8844F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(202, 102).addBox(-4.1046F, -1.3526F, 0.0F, 8.2166F, 2.8045F, 0.0F, N), PartPose.offsetAndRotation(14.025F, -10.55F, 15.0F, 0.7898F, -1.4743F, -0.8844F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(34, 114).addBox(-4.0585F, -0.8626F, 0.0F, 8.117F, 1.7252F, 0.0F, N), PartPose.offsetAndRotation(-13.575F, -12.7F, 15.0F, 0.4882F, 1.4735F, 0.8761F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(51, 114).addBox(-4.0585F, -0.8626F, 0.0F, 8.117F, 1.7252F, 0.0F, N), PartPose.offsetAndRotation(13.575F, -12.7F, 15.0F, 0.4882F, -1.4735F, -0.8761F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(100, 115).addBox(-3.5182F, -0.9655F, 0.0F, 7.0364F, 1.9311F, 0.0F, N), PartPose.offsetAndRotation(-13.7F, -4.3F, 22.5F, -2.771F, 1.528F, -3.1416F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(115, 115).addBox(-3.5182F, -0.9655F, 0.0F, 7.0364F, 1.9311F, 0.0F, N), PartPose.offsetAndRotation(13.7F, -4.3F, 22.5F, -2.771F, -1.528F, 3.1416F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(169, 76).addBox(-3.6158F, -1.999F, 0.0F, 7.243F, 4.1974F, 0.0F, N), PartPose.offsetAndRotation(-14.15F, -7.2F, 22.5F, -2.1819F, 1.4987F, -2.2306F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(184, 76).addBox(-3.6272F, -1.999F, 0.0F, 7.243F, 4.1974F, 0.0F, N), PartPose.offsetAndRotation(14.15F, -7.2F, 22.5F, -2.1819F, -1.4987F, 2.2306F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(219, 102).addBox(-3.5848F, -1.4782F, 0.0F, 7.1667F, 2.9066F, 0.0F, N), PartPose.offsetAndRotation(-14.125F, -10.625F, 22.5F, -2.2965F, 1.4999F, -2.2078F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(234, 102).addBox(-3.5819F, -1.4782F, 0.0F, 7.1667F, 2.9066F, 0.0F, N), PartPose.offsetAndRotation(14.125F, -10.625F, 22.5F, -2.2965F, -1.4999F, 2.2078F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(130, 115).addBox(-3.5267F, -0.8633F, 0.0F, 7.0535F, 1.7265F, 0.0F, N), PartPose.offsetAndRotation(-13.675F, -12.85F, 22.5F, -2.7427F, 1.5103F, -2.3562F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(145, 115).addBox(-3.5267F, -0.8633F, 0.0F, 7.0535F, 1.7265F, 0.0F, N), PartPose.offsetAndRotation(13.675F, -12.85F, 22.5F, -2.7427F, -1.5103F, 2.3562F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(53, 116).addBox(-2.4007F, -0.947F, 0.0F, 4.8013F, 1.8941F, 0.0F, N), PartPose.offsetAndRotation(-13.2F, -4.9F, 28.1F, 2.4949F, 1.2514F, 2.0989F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(63, 116).addBox(-2.4007F, -0.947F, 0.0F, 4.8013F, 1.8941F, 0.0F, N), PartPose.offsetAndRotation(13.2F, -4.9F, 28.1F, 2.4949F, -1.2514F, -2.0989F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(20, 93).addBox(-2.3459F, -2.2679F, 0.0F, 4.9351F, 3.6714F, 0.0F, N), PartPose.offsetAndRotation(-13.65F, -7.25F, 28.1F, 2.1535F, 1.2591F, 2.0622F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(30, 93).addBox(-2.5892F, -2.2679F, 0.0F, 4.9351F, 3.6714F, 0.0F, N), PartPose.offsetAndRotation(13.65F, -7.25F, 28.1F, 2.1535F, -1.2591F, -2.0622F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(40, 93).addBox(-2.3424F, -1.666F, 0.0F, 4.664F, 3.184F, 0.0F, N), PartPose.offsetAndRotation(-13.625F, -10.225F, 28.1F, -2.5181F, 1.357F, -2.4253F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(50, 93).addBox(-2.3215F, -1.666F, 0.0F, 4.664F, 3.184F, 0.0F, N), PartPose.offsetAndRotation(13.625F, -10.225F, 28.1F, -2.5181F, -1.357F, 2.4253F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(121, 117).addBox(-2.1372F, -0.8635F, 0.0F, 4.2743F, 1.727F, 0.0F, N), PartPose.offsetAndRotation(-13.175F, -12.55F, 28.1F, -3.1229F, 1.3914F, -2.7367F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(130, 117).addBox(-2.1372F, -0.8635F, 0.0F, 4.2743F, 1.727F, 0.0F, N), PartPose.offsetAndRotation(13.175F, -12.55F, 28.1F, -3.1229F, -1.3914F, 2.7367F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(12, 48).addBox(-6.8235F, -3.5035F, 0.0F, 13.5059F, 7.0068F, 0.0F, N), PartPose.offsetAndRotation(-6.675F, -13.85F, 22.5F, -1.6142F, 0.0F, -0.03F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(12, 56).addBox(-6.6824F, -3.5035F, 0.0F, 13.5059F, 7.0068F, 0.0F, N), PartPose.offsetAndRotation(6.675F, -13.85F, 22.5F, -1.6142F, 0.0F, 0.03F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(27, 76).addBox(-6.7734F, -2.1065F, 0.0F, 13.2061F, 4.2122F, 0.0F, N), PartPose.offsetAndRotation(-6.425F, -13.55F, 28.1F, -1.6446F, -0.0001F, -0.0311F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(54, 76).addBox(-6.4327F, -2.1065F, 0.0F, 13.2061F, 4.2122F, 0.0F, N), PartPose.offsetAndRotation(6.425F, -13.55F, 28.1F, -1.6446F, 0.0001F, 0.0311F));
        body.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(52, 97).addBox(-13.0F, -1.4F, 0.0F, 26.0F, 2.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -7.6F, 31.0F, -3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(104, 97).addBox(-13.0F, -1.4F, 0.0F, 26.0F, 2.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -10.4F, 31.0F, -3.1416F, 0.0F, -3.1416F));
        body.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(0, 28).addBox(-7.209F, -2.5735F, 0.0F, 15.7411F, 9.1437F, 0.0F, N), PartPose.offsetAndRotation(11.9109F, -16.4861F, -4.0667F, 1.5708F, -0.5439F, -1.7801F));
        body.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(126, 37).addBox(-8.5321F, -2.5735F, 0.0F, 15.7411F, 9.1437F, 0.0F, N), PartPose.offsetAndRotation(-11.9109F, -16.4861F, -4.0667F, 1.5708F, 0.5439F, 1.7801F));
        body.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(25, 16).addBox(-6.1611F, -5.1666F, 0.0F, 10.777F, 11.8164F, 0.0F, N), PartPose.offsetAndRotation(11.464F, -18.5906F, 6.6F, 1.5708F, -1.5274F, -1.7801F));
        body.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(213, 25).addBox(-4.616F, -5.1666F, 0.0F, 10.777F, 11.8164F, 0.0F, N), PartPose.offsetAndRotation(-11.464F, -18.5906F, 6.6F, 1.5708F, 1.5274F, 1.7801F));
        body.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(40, 56).addBox(-8.4195F, -2.1563F, 0.0F, 13.902F, 7.7097F, 0.0F, N), PartPose.offsetAndRotation(12.1882F, -15.1806F, 16.1833F, -1.5708F, -0.8802F, 1.3615F));
        body.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(68, 56).addBox(-5.4825F, -2.1563F, 0.0F, 13.902F, 7.7097F, 0.0F, N), PartPose.offsetAndRotation(-12.1882F, -15.1806F, 16.1833F, -1.5708F, 0.8802F, -1.3615F));
        body.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(122, 85).addBox(-6.466F, -1.6681F, 0.0F, 12.9321F, 3.3363F, 0.0F, N), PartPose.offsetAndRotation(11.1106F, -17.9F, -6.2F, 0.0F, 0.5537F, 1.5708F));
        body.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(148, 85).addBox(-6.4661F, -1.6681F, 0.0F, 12.9321F, 3.3363F, 0.0F, N), PartPose.offsetAndRotation(-11.1106F, -17.9F, -6.2F, 0.0F, 0.5537F, 1.5708F));
        body.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(82, 81).addBox(-7.715F, -1.5301F, 0.0F, 15.4302F, 3.0602F, 0.0F, N), PartPose.offsetAndRotation(-10.9726F, -18.55F, 15.4F, -3.1416F, -0.891F, 1.5708F));
        body.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(68, 114).addBox(-3.9F, -0.8846F, 0.0F, 7.8F, 1.7692F, 0.0F, N), PartPose.offsetAndRotation(-9.75F, -24.2F, 3.3F, -0.8254F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(84, 115).addBox(-3.9F, -0.8846F, 0.0F, 7.8F, 1.7692F, 0.0F, N), PartPose.offsetAndRotation(9.75F, -24.2F, 3.3F, -0.8254F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(88, 89).addBox(-3.9F, -1.5133F, 0.0F, 7.8F, 3.0265F, 0.0F, N), PartPose.offsetAndRotation(-7.6F, -25.0F, 3.3F, -1.4382F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-3.9F, -1.5133F, 0.0F, 7.8F, 3.0265F, 0.0F, N), PartPose.offsetAndRotation(7.6F, -25.0F, 3.3F, -1.7033F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(96, 56).addBox(-6.1F, -3.9F, 0.0F, 12.2F, 7.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -25.2F, 3.3F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(207, 93).addBox(-10.4F, -1.4213F, 0.0F, 20.8F, 2.8425F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -24.3F, -1.7F, -0.8851F, 0.0F, 0.0F));
        body.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(207, 96).addBox(-10.4F, -1.4213F, 0.0F, 20.8F, 2.8425F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -24.3F, 8.3F, 2.2565F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(0, 71).addBox(0.0F, -0.45F, -1.8F, 13.2F, 0.9F, 3.6F, NSEDU)
            .texOffs(199, 75).addBox(-13.2F, -0.45F, -1.8F, 13.2F, 0.9F, 3.6F, NSWDU), PartPose.offsetAndRotation(0.0F, -13.85F, 29.2F, 0.1745F, 0.0F, 0.0F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(0, 123).addBox(-12.4F, -6.0F, -29.4F, 24.8F, 0.6F, 0.0F, N)
            .texOffs(50, 123).addBox(-12.2F, -11.5F, -29.4F, 24.4F, 0.3F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(105, 119).addBox(-1.268F, -0.6725F, 0.0F, 2.5519F, 1.3908F, 0.0F, N), PartPose.offsetAndRotation(-12.95F, -7.2F, -28.8F, 1.0853F, 0.02F, 1.4113F));
        body_detail.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(111, 119).addBox(-1.2839F, -0.6725F, 0.0F, 2.5519F, 1.3908F, 0.0F, N), PartPose.offsetAndRotation(12.95F, -7.2F, -28.8F, 1.0853F, -0.02F, -1.4113F));
        body_detail.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(48, 120).addBox(-1.2392F, -0.6911F, 0.0F, 2.4004F, 1.3467F, 0.0F, N), PartPose.offsetAndRotation(-13.0125F, -9.25F, -28.8F, -1.1538F, -0.0154F, -1.4945F));
        body_detail.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(53, 120).addBox(-1.1611F, -0.6911F, 0.0F, 2.4004F, 1.3467F, 0.0F, N), PartPose.offsetAndRotation(13.0125F, -9.25F, -28.8F, -1.1538F, 0.0154F, 1.4945F));
        body_detail.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(116, 121).addBox(-0.84F, -0.6361F, 0.0F, 1.7241F, 1.2994F, 0.0F, N), PartPose.offsetAndRotation(-12.6375F, -10.9F, -28.8F, -1.2306F, -0.0192F, -1.1307F));
        body_detail.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(120, 121).addBox(-0.8842F, -0.6361F, 0.0F, 1.7241F, 1.2994F, 0.0F, N), PartPose.offsetAndRotation(12.6375F, -10.9F, -28.8F, -1.2306F, 0.0192F, 1.1307F));
        body_detail.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(219, 124).addBox(-0.9657F, -0.05F, 0.0F, 1.9313F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(-13.05F, -4.3F, -9.35F, 1.5708F, 0.0F, 1.1999F));
        body_detail.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(223, 124).addBox(-0.9657F, -0.05F, 0.0F, 1.9313F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(13.05F, -4.3F, -9.35F, -1.5708F, 0.0F, 1.9417F));
        body_detail.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(249, 123).addBox(-1.6031F, -0.05F, 0.0F, 3.2062F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(-13.5F, -6.8F, -9.35F, 1.5708F, 0.0F, 1.5084F));
        body_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(152, 124).addBox(-1.6031F, -0.05F, 0.0F, 3.2062F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(13.5F, -6.8F, -9.35F, -1.5708F, 0.0F, 1.6332F));
        body_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(199, 124).addBox(-1.1568F, -0.05F, 0.0F, 2.3135F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(-13.475F, -9.55F, -9.35F, 1.5708F, 0.0F, 1.6791F));
        body_detail.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(204, 124).addBox(-1.1568F, -0.05F, 0.0F, 2.3135F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(13.475F, -9.55F, -9.35F, -1.5708F, 0.0F, 1.4625F));
        body_detail.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(227, 124).addBox(-0.8635F, -0.05F, 0.0F, 1.727F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(-13.025F, -11.5F, -9.35F, 1.5708F, 0.0F, 1.9567F));
        body_detail.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(231, 124).addBox(-0.8635F, -0.05F, 0.0F, 1.727F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(13.025F, -11.5F, -9.35F, -1.5708F, 0.0F, 1.1849F));
        body_detail.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(124, 121).addBox(-0.9816F, -0.6889F, 0.0F, 1.9189F, 1.2252F, 0.0F, N), PartPose.offsetAndRotation(-12.525F, -5.65F, 30.6F, -2.3013F, -0.076F, -2.0262F));
        body_detail.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(128, 121).addBox(-0.9373F, -0.6889F, 0.0F, 1.9189F, 1.2252F, 0.0F, N), PartPose.offsetAndRotation(12.525F, -5.65F, 30.6F, -2.3013F, 0.076F, 2.0262F));
        body_detail.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(187, 124).addBox(-1.3504F, -0.478F, 0.0F, 2.8281F, 0.9791F, 0.0F, N), PartPose.offsetAndRotation(-13.05F, -7.5F, 30.6F, -2.148F, 0.008F, -1.7004F));
        body_detail.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(193, 124).addBox(-1.4777F, -0.478F, 0.0F, 2.8281F, 0.9791F, 0.0F, N), PartPose.offsetAndRotation(13.05F, -7.5F, 30.6F, -2.148F, -0.008F, 1.7004F));
        body_detail.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(159, 124).addBox(-1.6176F, -0.4352F, 0.0F, 3.4364F, 0.874F, 0.0F, N), PartPose.offsetAndRotation(-13.0875F, -10.2F, 30.6F, 1.9769F, 0.0011F, 1.6461F));
        body_detail.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(166, 124).addBox(-1.8189F, -0.4352F, 0.0F, 3.4364F, 0.874F, 0.0F, N), PartPose.offsetAndRotation(13.0875F, -10.2F, 30.6F, 1.9769F, -0.0011F, -1.6461F));
        body_detail.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(235, 124).addBox(-0.892F, -0.442F, 0.0F, 1.7207F, 0.939F, 0.0F, N), PartPose.offsetAndRotation(-12.6625F, -12.3F, 30.6F, 2.0152F, -0.0367F, 2.0335F));
        body_detail.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(239, 124).addBox(-0.8288F, -0.442F, 0.0F, 1.7207F, 0.939F, 0.0F, N), PartPose.offsetAndRotation(12.6625F, -12.3F, 30.6F, 2.0152F, 0.0367F, -2.0335F));
        body_detail.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(52, 110).addBox(-6.1886F, -0.5168F, 0.0F, 12.5063F, 1.0622F, 0.0F, N), PartPose.offsetAndRotation(-6.175F, -13.075F, 30.6F, 2.2561F, -0.0018F, 3.1118F));
        body_detail.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(78, 110).addBox(-6.3177F, -0.5168F, 0.0F, 12.5063F, 1.0622F, 0.0F, N), PartPose.offsetAndRotation(6.175F, -13.075F, 30.6F, 2.2561F, 0.0018F, -3.1118F));
        body_detail.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(168, 122).addBox(-12.6F, -0.4F, 0.0F, 25.2F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -5.8F, 31.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(168, 121).addBox(-12.8F, -0.4F, 0.0F, 25.6F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -12.2F, 31.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(99, 123).addBox(-12.2F, -0.2F, 0.0F, 24.4F, 0.3F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -12.7F, 31.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(28, 108).addBox(-6.5707F, -0.3F, -0.3F, 13.1415F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.4306F, -17.9F, -6.2F, 1.1813F, 0.5439F, 1.3615F));
        body_detail.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(56, 108).addBox(-6.5708F, -0.3F, -0.3F, 13.1415F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.4306F, -17.9F, -6.2F, 1.9603F, 0.5439F, 1.7801F));
        body_detail.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(100, 106).addBox(-7.7836F, -0.3F, -0.3F, 15.5671F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.2926F, -18.55F, 15.4F, -1.3019F, -0.8802F, 1.3615F));
        body_detail.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(133, 107).addBox(-7.7835F, -0.3F, -0.3F, 15.5671F, 0.6F, 0.6F, NSWED), PartPose.offsetAndRotation(-11.2926F, -18.55F, 15.4F, -1.8396F, -0.8802F, 1.7801F));
        body_detail.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(117, 119).addBox(-1.557F, -0.4463F, 0.0F, 2.9138F, 1.3388F, 0.0F, N), PartPose.offsetAndRotation(9.9667F, -23.9333F, -1.3333F, 1.469F, -0.8557F, -2.3192F));
        body_detail.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(231, 115).addBox(-2.5989F, -0.9839F, 0.0F, 5.1546F, 1.4759F, 0.0F, N), PartPose.offsetAndRotation(8.5333F, -24.4667F, -1.3333F, -1.0064F, 0.441F, 0.3964F));
        body_detail.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(123, 119).addBox(-1.3567F, -0.4463F, 0.0F, 2.9138F, 1.3388F, 0.0F, N), PartPose.offsetAndRotation(-9.9667F, -23.9333F, -1.3333F, 1.469F, 0.8557F, 2.3192F));
        body_detail.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(242, 115).addBox(-2.5557F, -0.9839F, 0.0F, 5.1546F, 1.4759F, 0.0F, N), PartPose.offsetAndRotation(-8.5333F, -24.4667F, -1.3333F, -1.0064F, -0.441F, -0.3964F));
        body_detail.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(129, 119).addBox(-1.3568F, -0.4463F, 0.0F, 2.9138F, 1.3388F, 0.0F, N), PartPose.offsetAndRotation(9.9667F, -23.9333F, 7.9333F, -1.6726F, -0.8557F, 0.8224F));
        body_detail.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(0, 116).addBox(-2.5556F, -0.9839F, 0.0F, 5.1546F, 1.4759F, 0.0F, N), PartPose.offsetAndRotation(8.5333F, -24.4667F, 7.9333F, 2.1352F, 0.441F, -2.7452F));
        body_detail.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(135, 119).addBox(-1.5569F, -0.4463F, 0.0F, 2.9138F, 1.3388F, 0.0F, N), PartPose.offsetAndRotation(-9.9667F, -23.9333F, 7.9333F, -1.6726F, 0.8557F, -0.8224F));
        body_detail.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(11, 116).addBox(-2.599F, -0.9839F, 0.0F, 5.1546F, 1.4759F, 0.0F, N), PartPose.offsetAndRotation(-8.5333F, -24.4667F, 7.9333F, 2.1352F, -0.441F, 2.7452F));
        body_detail.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(141, 119).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.5F, 0.9F, NSWDU), PartPose.offsetAndRotation(13.7F, -5.0F, -19.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(147, 119).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, -19.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(153, 119).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, -19.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(159, 119).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, -19.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(165, 119).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, -19.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(171, 119).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, -19.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(177, 119).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, -19.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(183, 119).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, -19.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(189, 119).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, -19.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(195, 119).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, -19.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(201, 119).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.5F, 0.9F, NSEDU), PartPose.offsetAndRotation(13.7F, -5.0F, -19.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(207, 119).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.5F, 0.9F, NSWDU), PartPose.offsetAndRotation(-13.7F, -5.0F, -19.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(213, 119).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, -19.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(219, 119).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, -19.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(225, 119).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, -19.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(231, 119).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, -19.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(237, 119).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, -19.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(243, 119).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, -19.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(249, 119).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, -19.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(0, 120).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, -19.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(6, 120).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, -19.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(12, 120).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.5F, 0.9F, NSEDU), PartPose.offsetAndRotation(-13.7F, -5.0F, -19.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(163, 117).addBox(-1.0691F, -7.45F, -0.45F, 2.1383F, 0.5F, 0.9F, NSWDU), PartPose.offsetAndRotation(13.9F, -6.0F, 19.0F, 1.5708F, -0.0029F, -1.5708F));
        body_detail.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(170, 117).addBox(-1.0691F, -7.45F, -0.45F, 2.1383F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(13.9F, -6.0F, 19.0F, 1.5708F, -0.288F, -1.5708F));
        body_detail.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(177, 117).addBox(-1.0691F, -7.45F, -0.45F, 2.1383F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(13.9F, -6.0F, 19.0F, 1.5708F, -0.573F, -1.5708F));
        body_detail.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(184, 117).addBox(-1.0691F, -7.45F, -0.45F, 2.1383F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(13.9F, -6.0F, 19.0F, 1.5708F, -0.8581F, -1.5708F));
        body_detail.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(191, 117).addBox(-1.0691F, -7.45F, -0.45F, 2.1383F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(13.9F, -6.0F, 19.0F, 1.5708F, -1.1432F, -1.5708F));
        body_detail.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(198, 117).addBox(-1.0691F, -7.45F, -0.45F, 2.1383F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(13.9F, -6.0F, 19.0F, 1.5708F, -1.4283F, -1.5708F));
        body_detail.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(205, 117).addBox(-1.0691F, -7.45F, -0.45F, 2.1383F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(13.9F, -6.0F, 19.0F, -1.5708F, -1.4283F, 1.5708F));
        body_detail.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(212, 117).addBox(-1.0691F, -7.45F, -0.45F, 2.1383F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(13.9F, -6.0F, 19.0F, -1.5708F, -1.1432F, 1.5708F));
        body_detail.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(219, 117).addBox(-1.0691F, -7.45F, -0.45F, 2.1383F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(13.9F, -6.0F, 19.0F, -1.5708F, -0.8581F, 1.5708F));
        body_detail.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(226, 117).addBox(-1.0691F, -7.45F, -0.45F, 2.1383F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(13.9F, -6.0F, 19.0F, -1.5708F, -0.573F, 1.5708F));
        body_detail.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(233, 117).addBox(-1.0691F, -7.45F, -0.45F, 2.1383F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(13.9F, -6.0F, 19.0F, -1.5708F, -0.288F, 1.5708F));
        body_detail.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(240, 117).addBox(-1.0691F, -7.45F, -0.45F, 2.1383F, 0.5F, 0.9F, NSEDU), PartPose.offsetAndRotation(13.9F, -6.0F, 19.0F, -1.5708F, -0.0029F, 1.5708F));
        body_detail.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(247, 117).addBox(-1.0691F, -7.45F, -0.45F, 2.1383F, 0.5F, 0.9F, NSWDU), PartPose.offsetAndRotation(-13.9F, -6.0F, 19.0F, 1.5708F, -0.0029F, -1.5708F));
        body_detail.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(0, 118).addBox(-1.0691F, -7.45F, -0.45F, 2.1383F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.9F, -6.0F, 19.0F, 1.5708F, -0.288F, -1.5708F));
        body_detail.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(7, 118).addBox(-1.0691F, -7.45F, -0.45F, 2.1383F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.9F, -6.0F, 19.0F, 1.5708F, -0.573F, -1.5708F));
        body_detail.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(14, 118).addBox(-1.0691F, -7.45F, -0.45F, 2.1383F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.9F, -6.0F, 19.0F, 1.5708F, -0.8581F, -1.5708F));
    }

    private static void body2(PartDefinition root) {
        PartDefinition body = root.getChild("body");
        PartDefinition body_detail = root.getChild("body").getChild("detail");
        body_detail.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(21, 118).addBox(-1.0691F, -7.45F, -0.45F, 2.1383F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.9F, -6.0F, 19.0F, 1.5708F, -1.1432F, -1.5708F));
        body_detail.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(28, 118).addBox(-1.0691F, -7.45F, -0.45F, 2.1383F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.9F, -6.0F, 19.0F, 1.5708F, -1.4283F, -1.5708F));
        body_detail.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(35, 118).addBox(-1.0691F, -7.45F, -0.45F, 2.1383F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.9F, -6.0F, 19.0F, -1.5708F, -1.4283F, 1.5708F));
        body_detail.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(42, 118).addBox(-1.0691F, -7.45F, -0.45F, 2.1383F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.9F, -6.0F, 19.0F, -1.5708F, -1.1432F, 1.5708F));
        body_detail.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(49, 118).addBox(-1.0691F, -7.45F, -0.45F, 2.1383F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.9F, -6.0F, 19.0F, -1.5708F, -0.8581F, 1.5708F));
        body_detail.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(56, 118).addBox(-1.0691F, -7.45F, -0.45F, 2.1383F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.9F, -6.0F, 19.0F, -1.5708F, -0.573F, 1.5708F));
        body_detail.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(63, 118).addBox(-1.0691F, -7.45F, -0.45F, 2.1383F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.9F, -6.0F, 19.0F, -1.5708F, -0.288F, 1.5708F));
        body_detail.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(70, 118).addBox(-1.0691F, -7.45F, -0.45F, 2.1383F, 0.5F, 0.9F, NSEDU), PartPose.offsetAndRotation(-13.9F, -6.0F, 19.0F, -1.5708F, -0.0029F, 1.5708F));
        PartDefinition hood = body.addOrReplaceChild("hood", CubeListBuilder.create(), PartPose.offset(0.0F, -12.6969F, -9.3999F));
        hood.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(34, 71).addBox(-6.6249F, -2.1026F, 0.0F, 13.0062F, 4.2055F, 0.0F, N), PartPose.offsetAndRotation(-6.375F, 0.5969F, -16.7001F, -1.5214F, 0.0F, -0.0314F));
        hood.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(0, 76).addBox(-6.3812F, -2.1026F, 0.0F, 13.0062F, 4.2055F, 0.0F, N), PartPose.offsetAndRotation(6.375F, 0.5969F, -16.7001F, -1.5214F, 0.0F, 0.0314F));
        hood.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(121, 64).addBox(-6.575F, -2.502F, 0.0F, 13.1061F, 5.0041F, 0.0F, N), PartPose.offsetAndRotation(-6.525F, 0.3969F, -12.1001F, -1.5305F, 0.0F, -0.0306F));
        hood.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(65, 70).addBox(-6.5311F, -2.502F, 0.0F, 13.1061F, 5.0041F, 0.0F, N), PartPose.offsetAndRotation(6.525F, 0.3969F, -12.1001F, -1.5305F, 0.0F, 0.0306F));
        hood.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(158, 37).addBox(-6.6545F, -4.8003F, 0.0F, 13.1092F, 9.6005F, 0.0F, N), PartPose.offsetAndRotation(-6.45F, 0.2469F, -4.8001F, -1.561F, 0.0F, -0.031F));
        hood.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(185, 37).addBox(-6.4546F, -4.8003F, 0.0F, 13.1092F, 9.6005F, 0.0F, N), PartPose.offsetAndRotation(6.45F, 0.2469F, -4.8001F, -1.561F, 0.0F, 0.031F));
        hood.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(120, 13).addBox(-3.8F, -5.5F, -1.0F, 7.6F, 11.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -0.5031F, -9.5001F, -1.597F, 0.0F, 0.0F));
        hood.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(218, 0).addBox(-4.4F, -5.3F, -0.7F, 8.8F, 10.6F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -0.0031F, -8.9001F, -1.597F, 0.0F, 0.0F));
        PartDefinition hood_detail = hood.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        hood_detail.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(0, 110).addBox(-6.3177F, -0.6834F, 0.0F, 12.5063F, 1.3885F, 0.0F, N), PartPose.offsetAndRotation(-6.175F, 1.0219F, -19.4001F, -1.0718F, -0.0015F, -0.0292F));
        hood_detail.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(26, 110).addBox(-6.1886F, -0.6834F, 0.0F, 12.5063F, 1.3885F, 0.0F, N), PartPose.offsetAndRotation(6.175F, 1.0219F, -19.4001F, -1.0718F, 0.0015F, 0.0292F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(92, 70).addBox(0.0F, -10.8F, -29.9F, 11.8F, 4.4F, 0.9F, NS)
            .texOffs(118, 70).addBox(-11.8F, -10.8F, -29.9F, 11.8F, 4.4F, 0.9F, NS)
            .texOffs(113, 81).addBox(0.0F, -5.9F, -31.4F, 13.8F, 1.9F, 1.4F, NSEDU)
            .texOffs(144, 81).addBox(-13.8F, -5.9F, -31.4F, 13.8F, 1.9F, 1.4F, NSWDU)
            .texOffs(62, 85).addBox(0.0F, -4.0F, -30.4F, 12.4F, 1.2F, 2.4F, NSEDU)
            .texOffs(92, 85).addBox(-12.4F, -4.0F, -30.4F, 12.4F, 1.2F, 2.4F, NSWDU)
            .texOffs(81, 76).addBox(0.0F, -12.4F, 30.7F, 12.4F, 4.0F, 0.65F, NSEDU)
            .texOffs(108, 76).addBox(-12.4F, -12.4F, 30.7F, 12.4F, 4.0F, 0.65F, NSWDU)
            .texOffs(118, 93).addBox(4.2F, -12.0F, 31.0F, 2.4F, 3.2F, 0.55F, SWEDU)
            .texOffs(124, 93).addBox(6.8F, -12.0F, 31.0F, 2.4F, 3.2F, 0.55F, SWEDU)
            .texOffs(130, 93).addBox(9.4F, -12.0F, 31.0F, 2.4F, 3.2F, 0.55F, SWEDU)
            .texOffs(136, 93).addBox(-6.6F, -12.0F, 31.0F, 2.4F, 3.2F, 0.55F, SWEDU)
            .texOffs(142, 93).addBox(-9.2F, -12.0F, 31.0F, 2.4F, 3.2F, 0.55F, SWEDU)
            .texOffs(148, 93).addBox(-11.8F, -12.0F, 31.0F, 2.4F, 3.2F, 0.55F, SWEDU)
            .texOffs(0, 85).addBox(0.0F, -6.0F, 31.2F, 13.8F, 1.8F, 1.3F, NSEDU)
            .texOffs(31, 85).addBox(-13.8F, -6.0F, 31.2F, 13.8F, 1.8F, 1.3F, NSWDU)
            .texOffs(199, 80).addBox(-3.4F, -9.3F, 31.45F, 6.8F, 3.8F, 0.3F, NSWED)
            .texOffs(176, 89).addBox(-3.0F, -8.9F, 31.55F, 6.0F, 3.0F, 0.4F, SWED)
            .texOffs(106, 47).addBox(-11.6F, -11.4F, -9.2F, 23.2F, 7.8F, 0.6F, NSWEU)
            .texOffs(65, 64).addBox(-11.6F, -13.0F, -10.8F, 23.2F, 1.2F, 4.4F, CubeDeformation.NONE)
            .texOffs(199, 70).addBox(-11.6F, -11.8F, -9.6F, 23.2F, 2.2F, 2.8F, NSU)
            .texOffs(0, 81).addBox(-11.6F, -9.6F, -9.6F, 23.2F, 1.6F, 2.0F, NSEU)
            .texOffs(233, 75).addBox(3.0F, -14.0F, -8.8F, 6.0F, 1.6F, 2.7F, NSWED)
            .texOffs(169, 56).addBox(-10.7F, -5.6F, 8.8F, 21.4F, 1.8F, 4.4F, CubeDeformation.NONE)
            .texOffs(44, 47).addBox(-11.4F, -13.4F, 13.6F, 22.8F, 0.8F, 7.8F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(140, 13).addBox(-14.7867F, -7.7276F, 0.0F, 31.0285F, 11.9697F, 0.0F, N), PartPose.offsetAndRotation(11.5386F, -16.0732F, 5.0333F, 1.5708F, -1.5274F, -1.7801F));
        trim.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(47, 15).addBox(-16.2418F, -7.7276F, 0.0F, 31.0285F, 11.9697F, 0.0F, N), PartPose.offsetAndRotation(-11.5386F, -16.0732F, 5.0333F, 1.5708F, 1.5274F, 1.7801F));
        trim.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(154, 47).addBox(-8.5F, -4.4982F, 0.0F, 14.4F, 8.9963F, 0.0F, N), PartPose.offsetAndRotation(11.4362F, -17.7584F, 1.1F, -0.2093F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(183, 47).addBox(-5.9F, -4.4982F, 0.0F, 14.4F, 8.9963F, 0.0F, N), PartPose.offsetAndRotation(-11.4362F, -17.7584F, 1.1F, -0.2093F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(54, 89).addBox(-4.1301F, -2.08F, 0.0F, 8.3829F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(11.4022F, -17.9184F, 10.32F, -1.5708F, 0.0F, 1.3615F));
        trim.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(71, 89).addBox(-4.1302F, -1.92F, 0.0F, 8.3829F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-11.4022F, -17.9184F, 10.32F, 1.5708F, 0.0F, 1.7801F));
        trim.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(120, 0).addBox(-11.9788F, -6.4661F, 0.0F, 23.9575F, 12.9321F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -17.8369F, -6.0979F, -0.5537F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-11.7027F, -7.7151F, 0.0F, 23.4053F, 15.4302F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -18.4567F, 15.3246F, 2.2506F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(47, 27).addBox(-9.9F, -5.4F, 0.0F, 19.8F, 10.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -23.25F, 3.3F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(238, 80).addBox(-1.4188F, -2.35F, -6.4F, 2.8377F, 4.7F, 0.2F, NSWDU), PartPose.offsetAndRotation(11.35F, -5.0F, -19.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(238, 80).addBox(-1.4188F, -2.35F, -6.4F, 2.8377F, 4.7F, 0.2F, NSDU), PartPose.offsetAndRotation(11.35F, -5.0F, -19.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(238, 80).addBox(-1.4188F, -2.35F, -6.4F, 2.8377F, 4.7F, 0.2F, NSD), PartPose.offsetAndRotation(11.35F, -5.0F, -19.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(238, 80).addBox(-1.4188F, -2.35F, -6.4F, 2.8377F, 4.7F, 0.2F, NSDU), PartPose.offsetAndRotation(11.35F, -5.0F, -19.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(238, 80).addBox(-1.4188F, -2.35F, -6.4F, 2.8377F, 4.7F, 0.2F, NSDU), PartPose.offsetAndRotation(11.35F, -5.0F, -19.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(238, 80).addBox(-1.4188F, -2.35F, -6.4F, 2.8377F, 4.7F, 0.2F, NSDU), PartPose.offsetAndRotation(11.35F, -5.0F, -19.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(238, 80).addBox(-1.4188F, -2.35F, -6.4F, 2.8377F, 4.7F, 0.2F, NSDU), PartPose.offsetAndRotation(11.35F, -5.0F, -19.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(238, 80).addBox(-1.4188F, -2.35F, -6.4F, 2.8377F, 4.7F, 0.2F, NSEDU), PartPose.offsetAndRotation(11.35F, -5.0F, -19.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(168, 0).addBox(-6.2F, -6.2F, 0.0F, 12.4F, 12.4F, 0.0F, N), PartPose.offsetAndRotation(9.0F, -5.0F, -19.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(238, 80).addBox(-1.4188F, -2.35F, -6.4F, 2.8377F, 4.7F, 0.2F, NSWDU), PartPose.offsetAndRotation(-11.35F, -5.0F, -19.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(238, 80).addBox(-1.4188F, -2.35F, -6.4F, 2.8377F, 4.7F, 0.2F, NSDU), PartPose.offsetAndRotation(-11.35F, -5.0F, -19.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(238, 80).addBox(-1.4188F, -2.35F, -6.4F, 2.8377F, 4.7F, 0.2F, NSU), PartPose.offsetAndRotation(-11.35F, -5.0F, -19.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(238, 80).addBox(-1.4188F, -2.35F, -6.4F, 2.8377F, 4.7F, 0.2F, NSDU), PartPose.offsetAndRotation(-11.35F, -5.0F, -19.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(238, 80).addBox(-1.4188F, -2.35F, -6.4F, 2.8377F, 4.7F, 0.2F, SDU), PartPose.offsetAndRotation(-11.35F, -5.0F, -19.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(238, 80).addBox(-1.4188F, -2.35F, -6.4F, 2.8377F, 4.7F, 0.2F, NSDU), PartPose.offsetAndRotation(-11.35F, -5.0F, -19.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(238, 80).addBox(-1.4188F, -2.35F, -6.4F, 2.8377F, 4.7F, 0.2F, NSDU), PartPose.offsetAndRotation(-11.35F, -5.0F, -19.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(238, 80).addBox(-1.4188F, -2.35F, -6.4F, 2.8377F, 4.7F, 0.2F, NSEDU), PartPose.offsetAndRotation(-11.35F, -5.0F, -19.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(193, 0).addBox(-6.2F, -6.2F, 0.0F, 12.4F, 12.4F, 0.0F, N), PartPose.offsetAndRotation(-9.0F, -5.0F, -19.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(184, 70).addBox(-1.6405F, -2.75F, -7.4F, 3.2811F, 5.5F, 0.2F, NSWDU), PartPose.offsetAndRotation(11.15F, -6.0F, 19.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(184, 70).addBox(-1.6405F, -2.75F, -7.4F, 3.2811F, 5.5F, 0.2F, NSDU), PartPose.offsetAndRotation(11.15F, -6.0F, 19.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(184, 70).addBox(-1.6405F, -2.75F, -7.4F, 3.2811F, 5.5F, 0.2F, NSDU), PartPose.offsetAndRotation(11.15F, -6.0F, 19.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(184, 70).addBox(-1.6405F, -2.75F, -7.4F, 3.2811F, 5.5F, 0.2F, NSDU), PartPose.offsetAndRotation(11.15F, -6.0F, 19.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(184, 70).addBox(-1.6405F, -2.75F, -7.4F, 3.2811F, 5.5F, 0.2F, NSDU), PartPose.offsetAndRotation(11.15F, -6.0F, 19.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(184, 70).addBox(-1.6405F, -2.75F, -7.4F, 3.2811F, 5.5F, 0.2F, NSDU), PartPose.offsetAndRotation(11.15F, -6.0F, 19.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(184, 70).addBox(-1.6405F, -2.75F, -7.4F, 3.2811F, 5.5F, 0.2F, NSD), PartPose.offsetAndRotation(11.15F, -6.0F, 19.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(184, 70).addBox(-1.6405F, -2.75F, -7.4F, 3.2811F, 5.5F, 0.2F, NSEDU), PartPose.offsetAndRotation(11.15F, -6.0F, 19.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(47, 0).addBox(-7.2F, -7.2F, 0.0F, 14.4F, 14.4F, 0.0F, N), PartPose.offsetAndRotation(8.4F, -6.0F, 19.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(184, 70).addBox(-1.6405F, -2.75F, -7.4F, 3.2811F, 5.5F, 0.2F, NSWDU), PartPose.offsetAndRotation(-11.15F, -6.0F, 19.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(184, 70).addBox(-1.6405F, -2.75F, -7.4F, 3.2811F, 5.5F, 0.2F, NSDU), PartPose.offsetAndRotation(-11.15F, -6.0F, 19.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(184, 70).addBox(-1.6405F, -2.75F, -7.4F, 3.2811F, 5.5F, 0.2F, NSDU), PartPose.offsetAndRotation(-11.15F, -6.0F, 19.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(184, 70).addBox(-1.6405F, -2.75F, -7.4F, 3.2811F, 5.5F, 0.2F, NSDU), PartPose.offsetAndRotation(-11.15F, -6.0F, 19.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(184, 70).addBox(-1.6405F, -2.75F, -7.4F, 3.2811F, 5.5F, 0.2F, NSDU), PartPose.offsetAndRotation(-11.15F, -6.0F, 19.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(184, 70).addBox(-1.6405F, -2.75F, -7.4F, 3.2811F, 5.5F, 0.2F, SDU), PartPose.offsetAndRotation(-11.15F, -6.0F, 19.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(184, 70).addBox(-1.6405F, -2.75F, -7.4F, 3.2811F, 5.5F, 0.2F, NSU), PartPose.offsetAndRotation(-11.15F, -6.0F, 19.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(184, 70).addBox(-1.6405F, -2.75F, -7.4F, 3.2811F, 5.5F, 0.2F, NSEDU), PartPose.offsetAndRotation(-11.15F, -6.0F, 19.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(76, 0).addBox(-7.2F, -7.2F, 0.0F, 14.4F, 14.4F, 0.0F, N), PartPose.offsetAndRotation(-8.4F, -6.0F, 19.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(200, 89).addBox(-1.9F, -0.95F, -0.65F, 3.8F, 1.9F, 1.3F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.65F, -4.95F, -29.3F, 0.0F, -1.3614F, 0.0F));
        trim.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(211, 89).addBox(-1.9F, -0.95F, -0.65F, 3.8F, 1.9F, 1.3F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.65F, -4.95F, -29.3F, -3.1416F, -1.3614F, 3.1416F));
        trim.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(222, 89).addBox(-1.9F, -0.9F, -0.65F, 3.8F, 1.8F, 1.3F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.65F, -5.1F, 30.3F, -3.1416F, -1.3614F, 3.1416F));
        trim.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(233, 89).addBox(-1.9F, -0.9F, -0.65F, 3.8F, 1.8F, 1.3F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.65F, -5.1F, 30.3F, 0.0F, -1.3614F, 0.0F));
        trim.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(34, 28).addBox(5.4F, -10.0F, -4.2F, 3.2F, 8.0F, 1.6F, CubeDeformation.NONE)
            .texOffs(34, 38).addBox(-8.6F, -10.0F, -4.2F, 3.2F, 8.0F, 1.6F, CubeDeformation.NONE)
            .texOffs(203, 13).addBox(0.0F, -2.25F, -3.6F, 11.6F, 10.85F, 0.6F, NSEU)
            .texOffs(228, 13).addBox(0.0F, -13.0F, -3.6F, 11.6F, 10.75F, 0.6F, NSED)
            .texOffs(0, 16).addBox(-11.6F, -2.25F, -3.6F, 11.6F, 10.85F, 0.6F, NSWU)
            .texOffs(140, 25).addBox(-11.6F, -13.0F, -3.6F, 11.6F, 10.75F, 0.6F, NSWD)
            .texOffs(105, 0).addBox(-1.9F, -5.0F, -6.8F, 3.8F, 11.0F, 3.2F, NWED)
            .texOffs(45, 64).addBox(-1.7F, -5.0F, -8.1F, 3.4F, 5.5F, 1.3F, NWEDU)
            .texOffs(115, 103).addBox(-0.9F, 1.0F, -7.1F, 1.8F, 2.0F, 0.4F, NWEDU)
            .texOffs(148, 64).addBox(2.9F, -3.7F, -4.4F, 6.2F, 5.2F, 0.8F, WE)
            .texOffs(144, 70).addBox(-9.1F, -3.7F, -4.4F, 6.2F, 5.2F, 0.8F, WD)
            .texOffs(221, 56).addBox(3.7867F, -13.2F, -7.0F, 7.0933F, 5.2F, 1.6F, CubeDeformation.NONE)
            .texOffs(169, 63).addBox(-3.5467F, -13.2F, -7.0F, 7.0933F, 5.2F, 1.6F, NWEDU)
            .texOffs(187, 63).addBox(-10.88F, -13.2F, -7.0F, 7.0933F, 5.2F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(97, 93).addBox(8.8F, -11.6F, -14.3F, 2.6F, 3.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(111, 93).addBox(8.8F, -11.6F, 13.7F, 2.6F, 3.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(120, 89).addBox(-2.2F, -6.55F, -9.4F, 5.9F, 2.35F, 1.0F, CubeDeformation.NONE)
            .texOffs(134, 89).addBox(-2.2F, -6.55F, -3.6F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(148, 89).addBox(-2.2F, -6.55F, 2.6F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(162, 89).addBox(-2.2F, -6.55F, 8.4F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(212, 37).addBox(-8.2F, -12.8F, 11.5F, 8.2F, 8.8F, 0.5F, NSWDU)
            .texOffs(0, 38).addBox(0.0F, -12.8F, 11.5F, 8.0F, 8.8F, 0.5F, NSEDU)
            .texOffs(230, 37).addBox(-8.2F, -12.8F, -12.0F, 8.2F, 8.8F, 0.5F, NSWDU)
            .texOffs(17, 38).addBox(0.0F, -12.8F, -12.0F, 8.0F, 8.8F, 0.5F, NSEDU)
            .texOffs(98, 103).addBox(-7.0F, -7.2F, 11.3F, 2.4F, 2.4F, 0.3F, NED)
            .texOffs(104, 103).addBox(-7.0F, -7.2F, -11.6F, 2.4F, 2.4F, 0.3F, SED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(60, 93).addBox(-1.2F, -0.9F, -0.7F, 2.4F, 1.8F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(15.5F, -13.5F, -5.8F, 0.0F, -0.1571F, 0.0F));
        trim.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(68, 93).addBox(-1.2F, -0.9F, -0.7F, 2.4F, 1.8F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.5F, -13.5F, -5.8F, 0.0F, 0.1571F, 0.0F));
        trim.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(92, 103).addBox(5.0F, -12.2F, -4.95F, 2.0F, 1.6F, 0.75F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -3.0121F, 4.3869F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(212, 47).addBox(-3.3F, -3.35F, -0.7F, 6.6F, 6.7F, 1.4F, NWEDU), PartPose.offsetAndRotation(6.0F, -5.1F, 0.85F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(235, 25).addBox(2.8F, -15.0F, 3.3F, 6.4F, 9.6F, 1.4F, CubeDeformation.NONE)
            .texOffs(248, 37).addBox(8.4F, -13.0F, 2.5F, 1.0F, 6.4F, 2.0F, CubeDeformation.NONE)
            .texOffs(248, 46).addBox(2.6F, -13.0F, 2.5F, 1.0F, 6.4F, 2.0F, NSWED)
            .texOffs(214, 80).addBox(3.9F, -19.3F, 3.1F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE)
            .texOffs(110, 26).addBox(-9.2F, -15.0F, 3.3F, 6.4F, 9.6F, 1.4F, NSWED)
            .texOffs(0, 48).addBox(-3.6F, -13.0F, 2.5F, 1.0F, 6.4F, 2.0F, NSWED)
            .texOffs(6, 48).addBox(-9.4F, -13.0F, 2.5F, 1.0F, 6.4F, 2.0F, CubeDeformation.NONE)
            .texOffs(226, 80).addBox(-8.1F, -19.3F, 3.1F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -0.9081F, -1.0397F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(229, 47).addBox(-3.3F, -3.35F, -0.7F, 6.6F, 6.7F, 1.4F, NWEDU), PartPose.offsetAndRotation(-6.0F, -5.1F, 0.85F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(205, 63).addBox(3.7867F, -11.8F, 12.2F, 7.0933F, 5.4F, 1.5F, CubeDeformation.NONE)
            .texOffs(223, 63).addBox(-3.5467F, -11.8F, 12.2F, 7.0933F, 5.4F, 1.5F, CubeDeformation.NONE)
            .texOffs(0, 64).addBox(-10.88F, -11.8F, 12.2F, 7.0933F, 5.4F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -2.8011F, -1.0509F, -0.2094F, 0.0F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(84, 108).addBox(0.0F, -11.2F, -30.2F, 12.4F, 0.5F, 1.4F, NSEDU)
            .texOffs(112, 109).addBox(-12.4F, -11.2F, -30.2F, 12.4F, 0.5F, 1.4F, NSWDU)
            .texOffs(140, 109).addBox(0.0F, -6.5F, -30.2F, 12.4F, 0.5F, 1.4F, NSEDU)
            .texOffs(168, 109).addBox(-12.4F, -6.5F, -30.2F, 12.4F, 0.5F, 1.4F, NSWDU)
            .texOffs(55, 64).addBox(-12.5F, -11.0F, -30.2F, 0.6F, 4.8F, 1.4F, NSWE)
            .texOffs(60, 64).addBox(11.9F, -11.0F, -30.2F, 0.6F, 4.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(148, 117).addBox(-1.6F, -9.3F, -30.2F, 3.2F, 1.4F, 0.5F, NWEDU)
            .texOffs(199, 93).addBox(-8.4F, -6.6F, -32.0F, 1.2F, 3.2F, 0.8F, NSWEU)
            .texOffs(203, 93).addBox(7.2F, -6.6F, -32.0F, 1.2F, 3.2F, 0.8F, NSWEU)
            .texOffs(18, 120).addBox(-8.6F, -6.7F, -32.0F, 1.6F, 0.5F, 1.0F, CubeDeformation.NONE)
            .texOffs(24, 120).addBox(7.0F, -6.7F, -32.0F, 1.6F, 0.5F, 1.0F, CubeDeformation.NONE)
            .texOffs(77, 119).addBox(-12.0F, -3.9F, -30.8F, 2.6F, 0.9F, 0.8F, NWEU)
            .texOffs(84, 119).addBox(9.4F, -3.9F, -30.8F, 2.6F, 0.9F, 0.8F, NWEU)
            .texOffs(196, 109).addBox(0.0F, -12.5F, -10.4F, 11.8F, 0.5F, 1.4F, EDU)
            .texOffs(223, 109).addBox(-11.8F, -12.5F, -10.4F, 11.8F, 0.5F, 1.4F, NWDU)
            .texOffs(90, 93).addBox(8.325F, -4.075F, 30.7F, 1.35F, 1.35F, 2.0F, CubeDeformation.NONE)
            .texOffs(104, 93).addBox(-9.675F, -4.075F, 30.7F, 1.35F, 1.35F, 2.0F, CubeDeformation.NONE)
            .texOffs(189, 93).addBox(13.19F, -10.75F, 4.3F, 0.08F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(194, 93).addBox(-13.31F, -10.75F, 4.3F, 0.08F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(148, 123).addBox(-11.6F, -11.4F, -6.9F, 23.2F, 0.4F, 0.22F, SD)
            .texOffs(30, 120).addBox(9.1F, -11.15F, -6.9F, 2.2F, 1.1F, 0.35F, SWD)
            .texOffs(36, 120).addBox(-11.3F, -11.15F, -6.9F, 2.2F, 1.1F, 0.35F, SEDU)
            .texOffs(42, 120).addBox(-4.7F, -11.15F, -6.9F, 2.2F, 1.1F, 0.35F, SWEDU)
            .texOffs(22, 116).addBox(-8.6F, -9.5F, -7.7F, 5.2F, 1.2F, 0.3F, SWEU)
            .texOffs(98, 121).addBox(0.2F, -6.92F, -0.6F, 1.2F, 0.14F, 1.2F, NWD)
            .texOffs(103, 121).addBox(-1.4F, -6.92F, -0.6F, 1.2F, 0.14F, 1.2F, NWD)
            .texOffs(120, 103).addBox(-11.6F, -11.1F, -3.5F, 0.5F, 0.5F, 1.6F, NSED)
            .texOffs(125, 103).addBox(11.1F, -11.1F, -3.5F, 0.5F, 0.5F, 1.6F, NSWD)
            .texOffs(139, 117).addBox(-1.8F, -22.5F, -3.6F, 3.6F, 1.1F, 0.4F, CubeDeformation.NONE), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(50, 112).addBox(-5.1955F, -0.56F, -0.36F, 10.391F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.4577F, -17.561F, -4.4728F, 1.1694F, 0.5241F, 1.3615F));
        trim_detail.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(73, 112).addBox(-5.1955F, -0.56F, -0.36F, 10.391F, 1.12F, 0.72F, NSWDU), PartPose.offsetAndRotation(-11.4577F, -17.561F, -4.4728F, 1.9722F, 0.5241F, 1.7801F));
        trim_detail.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(58, 120).addBox(-0.8257F, -0.56F, -0.36F, 1.6514F, 1.12F, 0.72F, NSEDU), PartPose.offsetAndRotation(10.6454F, -21.3856F, 9.1078F, -1.7866F, 1.3206F, -1.7801F));
        trim_detail.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(63, 120).addBox(-0.8257F, -0.56F, -0.36F, 1.6514F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.6454F, -21.3856F, 9.1078F, -1.355F, 1.3206F, -1.3615F));
        trim_detail.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(73, 116).addBox(-1.9472F, -0.56F, -0.36F, 3.8944F, 1.12F, 0.72F, NSWDU), PartPose.offsetAndRotation(10.9786F, -19.8169F, 10.9033F, -1.9027F, 0.664F, -1.7801F));
        trim_detail.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(83, 117).addBox(-1.9472F, -0.56F, -0.36F, 3.8944F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.9786F, -19.8169F, 10.9033F, -1.2389F, 0.664F, -1.3615F));
        trim_detail.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(224, 107).addBox(-6.5707F, -0.42F, -0.3F, 13.1415F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.0237F, -17.7753F, -5.85F, 1.1813F, 0.5439F, 1.3615F));
        trim_detail.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(0, 108).addBox(-6.5707F, -0.42F, -0.3F, 13.1415F, 0.84F, 0.6F, SWEDU), PartPose.offsetAndRotation(-11.0237F, -17.7753F, -5.85F, 1.9603F, 0.5439F, 1.7801F));
        trim_detail.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(34, 106).addBox(-7.7836F, -0.42F, -0.3F, 15.5671F, 0.84F, 0.6F, SWDU), PartPose.offsetAndRotation(10.8857F, -18.4253F, 15.05F, -1.3019F, -0.8802F, 1.3615F));
        trim_detail.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(67, 106).addBox(-7.7835F, -0.42F, -0.3F, 15.5671F, 0.84F, 0.6F, NSWDU), PartPose.offsetAndRotation(-10.8857F, -18.4253F, 15.05F, -1.8396F, -0.8802F, 1.7801F));
        trim_detail.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(166, 107).addBox(-6.5707F, -0.24F, -0.5F, 13.1415F, 0.48F, 1.0F, NWEDU), PartPose.offsetAndRotation(10.4106F, -17.9F, -6.2F, 1.1813F, 0.5439F, 1.3615F));
        trim_detail.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(195, 107).addBox(-6.5708F, -0.24F, -0.5F, 13.1415F, 0.48F, 1.0F, SWEDU), PartPose.offsetAndRotation(-10.4106F, -17.9F, -6.2F, 1.9603F, 0.5439F, 1.7801F));
        trim_detail.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(200, 105).addBox(-7.7836F, -0.24F, -0.5F, 15.5671F, 0.48F, 1.0F, SWEDU), PartPose.offsetAndRotation(10.2726F, -18.55F, 15.4F, -1.3019F, -0.8802F, 1.3615F));
        trim_detail.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(0, 106).addBox(-7.7835F, -0.24F, -0.5F, 15.5671F, 0.48F, 1.0F, NWEDU), PartPose.offsetAndRotation(-10.2726F, -18.55F, 15.4F, -1.8396F, -0.8802F, 1.7801F));
        trim_detail.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(195, 123).addBox(-10.302F, -0.22F, -0.22F, 20.6041F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.6854F, -13.3208F, 2.5F, 1.3615F, 1.5509F, 1.3615F));
        trim_detail.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(0, 124).addBox(-10.3021F, -0.22F, -0.22F, 20.6041F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.6854F, -13.3208F, 2.5F, 1.7801F, 1.5509F, 1.7801F));
        trim_detail.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(95, 124).addBox(-5.5561F, -0.18F, -0.18F, 11.1122F, 0.36F, 0.36F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.6489F, -17.9604F, -5.1F, 1.1588F, 0.5075F, 1.3615F));
        trim_detail.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(43, 124).addBox(-6.2F, -0.18F, -0.18F, 12.4F, 0.36F, 0.36F, SWEDU), PartPose.offsetAndRotation(10.6401F, -22.7104F, 3.8F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(238, 123).addBox(-2.4239F, -0.18F, -0.18F, 4.8478F, 0.36F, 0.36F, SDU), PartPose.offsetAndRotation(11.0436F, -20.8104F, 11.45F, -1.912F, 0.6413F, -1.7801F));
        trim_detail.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(238, 121).addBox(-2.7091F, -0.18F, -0.18F, 5.4182F, 0.36F, 0.36F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.01F, -16.2604F, 12.9F, -1.5708F, 0.0F, -1.7801F));
        trim_detail.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(118, 124).addBox(-5.5561F, -0.18F, -0.18F, 11.1122F, 0.36F, 0.36F, NWEDU), PartPose.offsetAndRotation(-11.6489F, -17.9604F, -5.1F, 1.9828F, 0.5075F, 1.7801F));
        trim_detail.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(69, 124).addBox(-6.2F, -0.18F, -0.18F, 12.4F, 0.36F, 0.36F, NEDU), PartPose.offsetAndRotation(-10.6401F, -22.7104F, 3.8F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(141, 124).addBox(-2.4239F, -0.18F, -0.18F, 4.8478F, 0.36F, 0.36F, NSWDU), PartPose.offsetAndRotation(-11.0436F, -20.8104F, 11.45F, -1.2296F, 0.6413F, -1.3615F));
        trim_detail.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(238, 122).addBox(-2.7091F, -0.18F, -0.18F, 5.4182F, 0.36F, 0.36F, NSWDU), PartPose.offsetAndRotation(-12.01F, -16.2604F, 12.9F, -1.5708F, 0.0F, -1.3615F));
        trim_detail.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(6.9F, -8.6F, -30.0F, 0.0F, 0.0F, 0.3142F));
        trim_detail.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(6.9F, -8.6F, -30.0F, 0.0F, 0.0F, 0.9425F));
        trim_detail.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NU), PartPose.offsetAndRotation(6.9F, -8.6F, -30.0F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(6.9F, -8.6F, -30.0F, 0.0F, 0.0F, 2.1991F));
        trim_detail.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(6.9F, -8.6F, -30.0F, 0.0F, 0.0F, 2.8274F));
        trim_detail.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(6.9F, -8.6F, -30.0F, 0.0F, 0.0F, -2.8274F));
        trim_detail.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(6.9F, -8.6F, -30.0F, 0.0F, 0.0F, -2.1991F));
        trim_detail.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(6.9F, -8.6F, -30.0F, 0.0F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(6.9F, -8.6F, -30.0F, 0.0F, 0.0F, -0.9425F));
        trim_detail.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(6.9F, -8.6F, -30.0F, 0.0F, 0.0F, -0.3142F));
        trim_detail.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(10.2F, -8.6F, -30.0F, 0.0F, 0.0F, 0.3142F));
        trim_detail.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(10.2F, -8.6F, -30.0F, 0.0F, 0.0F, 0.9425F));
        trim_detail.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(10.2F, -8.6F, -30.0F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(10.2F, -8.6F, -30.0F, 0.0F, 0.0F, 2.1991F));
        trim_detail.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(10.2F, -8.6F, -30.0F, 0.0F, 0.0F, 2.8274F));
        trim_detail.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(10.2F, -8.6F, -30.0F, 0.0F, 0.0F, -2.8274F));
        trim_detail.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(10.2F, -8.6F, -30.0F, 0.0F, 0.0F, -2.1991F));
        trim_detail.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NU), PartPose.offsetAndRotation(10.2F, -8.6F, -30.0F, 0.0F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(10.2F, -8.6F, -30.0F, 0.0F, 0.0F, -0.9425F));
        trim_detail.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(10.2F, -8.6F, -30.0F, 0.0F, 0.0F, -0.3142F));
        trim_detail.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(-6.9F, -8.6F, -30.0F, 0.0F, 0.0F, 0.3142F));
        trim_detail.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(-6.9F, -8.6F, -30.0F, 0.0F, 0.0F, 0.9425F));
        trim_detail.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(-6.9F, -8.6F, -30.0F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(-6.9F, -8.6F, -30.0F, 0.0F, 0.0F, 2.1991F));
        trim_detail.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(-6.9F, -8.6F, -30.0F, 0.0F, 0.0F, 2.8274F));
        trim_detail.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(-6.9F, -8.6F, -30.0F, 0.0F, 0.0F, -2.8274F));
        trim_detail.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(-6.9F, -8.6F, -30.0F, 0.0F, 0.0F, -2.1991F));
        trim_detail.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NU), PartPose.offsetAndRotation(-6.9F, -8.6F, -30.0F, 0.0F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(-6.9F, -8.6F, -30.0F, 0.0F, 0.0F, -0.9425F));
        trim_detail.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(-6.9F, -8.6F, -30.0F, 0.0F, 0.0F, -0.3142F));
        trim_detail.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(-10.2F, -8.6F, -30.0F, 0.0F, 0.0F, 0.3142F));
        trim_detail.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(-10.2F, -8.6F, -30.0F, 0.0F, 0.0F, 0.9425F));
        trim_detail.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NU), PartPose.offsetAndRotation(-10.2F, -8.6F, -30.0F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(-10.2F, -8.6F, -30.0F, 0.0F, 0.0F, 2.1991F));
        trim_detail.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(-10.2F, -8.6F, -30.0F, 0.0F, 0.0F, 2.8274F));
        trim_detail.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(-10.2F, -8.6F, -30.0F, 0.0F, 0.0F, -2.8274F));
        trim_detail.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(-10.2F, -8.6F, -30.0F, 0.0F, 0.0F, -2.1991F));
        trim_detail.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(-10.2F, -8.6F, -30.0F, 0.0F, 0.0F, -1.5708F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim = root.getChild("trim");
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(-10.2F, -8.6F, -30.0F, 0.0F, 0.0F, -0.9425F));
        trim_detail.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.5524F, -1.7F, -0.35F, 1.1047F, 0.4F, 0.7F, NDU), PartPose.offsetAndRotation(-10.2F, -8.6F, -30.0F, 0.0F, 0.0F, -0.3142F));
        trim_detail.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(138, 103).addBox(-0.6213F, -1.5F, -0.35F, 1.2426F, 1.5F, 0.7F, SD), PartPose.offsetAndRotation(0.0F, -10.4F, 31.5F, 0.0F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(138, 103).addBox(-0.6213F, -1.5F, -0.35F, 1.2426F, 1.5F, 0.7F, SD), PartPose.offsetAndRotation(0.0F, -10.4F, 31.5F, 0.0F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(138, 103).addBox(-0.6213F, -1.5F, -0.35F, 1.2426F, 1.5F, 0.7F, SD), PartPose.offsetAndRotation(0.0F, -10.4F, 31.5F, 0.0F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(138, 103).addBox(-0.6213F, -1.5F, -0.35F, 1.2426F, 1.5F, 0.7F, S), PartPose.offsetAndRotation(0.0F, -10.4F, 31.5F, 0.0F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(138, 103).addBox(-0.6213F, -1.5F, -0.35F, 1.2426F, 1.5F, 0.7F, S), PartPose.offsetAndRotation(0.0F, -10.4F, 31.5F, 0.0F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(138, 103).addBox(-0.6213F, -1.5F, -0.35F, 1.2426F, 1.5F, 0.7F, SD), PartPose.offsetAndRotation(0.0F, -10.4F, 31.5F, 0.0F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(138, 103).addBox(-0.6213F, -1.5F, -0.35F, 1.2426F, 1.5F, 0.7F, SD), PartPose.offsetAndRotation(0.0F, -10.4F, 31.5F, 0.0F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(138, 103).addBox(-0.6213F, -1.5F, -0.35F, 1.2426F, 1.5F, 0.7F, SD), PartPose.offsetAndRotation(0.0F, -10.4F, 31.5F, 0.0F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(142, 103).addBox(-0.3728F, -1.3F, -0.9F, 0.7456F, 2.6F, 0.25F, NSDU), PartPose.offsetAndRotation(9.0F, -3.4F, 32.0F, -1.5708F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(142, 103).addBox(-0.3728F, -1.3F, -0.9F, 0.7456F, 2.6F, 0.25F, NSDU), PartPose.offsetAndRotation(9.0F, -3.4F, 32.0F, -1.5708F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(142, 103).addBox(-0.3728F, -1.3F, -0.9F, 0.7456F, 2.6F, 0.25F, NSDU), PartPose.offsetAndRotation(9.0F, -3.4F, 32.0F, -1.5708F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(142, 103).addBox(-0.3728F, -1.3F, -0.9F, 0.7456F, 2.6F, 0.25F, NSDU), PartPose.offsetAndRotation(9.0F, -3.4F, 32.0F, -1.5708F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(142, 103).addBox(-0.3728F, -1.3F, -0.9F, 0.7456F, 2.6F, 0.25F, NSDU), PartPose.offsetAndRotation(9.0F, -3.4F, 32.0F, -1.5708F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(142, 103).addBox(-0.3728F, -1.3F, -0.9F, 0.7456F, 2.6F, 0.25F, NSDU), PartPose.offsetAndRotation(9.0F, -3.4F, 32.0F, -1.5708F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(142, 103).addBox(-0.3728F, -1.3F, -0.9F, 0.7456F, 2.6F, 0.25F, NSDU), PartPose.offsetAndRotation(9.0F, -3.4F, 32.0F, -1.5708F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(142, 103).addBox(-0.3728F, -1.3F, -0.9F, 0.7456F, 2.6F, 0.25F, NSDU), PartPose.offsetAndRotation(9.0F, -3.4F, 32.0F, -1.5708F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(156, 97).addBox(-9.553F, -0.6F, -0.6F, 19.106F, 1.2F, 1.2F, NSWDU), PartPose.offsetAndRotation(8.0F, -3.3F, 21.5F, 0.0991F, -1.4654F, -0.0997F));
        trim_detail.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(142, 103).addBox(-0.3728F, -1.3F, -0.9F, 0.7456F, 2.6F, 0.25F, NSDU), PartPose.offsetAndRotation(-9.0F, -3.4F, 32.0F, -1.5708F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(142, 103).addBox(-0.3728F, -1.3F, -0.9F, 0.7456F, 2.6F, 0.25F, NSDU), PartPose.offsetAndRotation(-9.0F, -3.4F, 32.0F, -1.5708F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(142, 103).addBox(-0.3728F, -1.3F, -0.9F, 0.7456F, 2.6F, 0.25F, NSDU), PartPose.offsetAndRotation(-9.0F, -3.4F, 32.0F, -1.5708F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(142, 103).addBox(-0.3728F, -1.3F, -0.9F, 0.7456F, 2.6F, 0.25F, NSDU), PartPose.offsetAndRotation(-9.0F, -3.4F, 32.0F, -1.5708F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(142, 103).addBox(-0.3728F, -1.3F, -0.9F, 0.7456F, 2.6F, 0.25F, NSDU), PartPose.offsetAndRotation(-9.0F, -3.4F, 32.0F, -1.5708F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(142, 103).addBox(-0.3728F, -1.3F, -0.9F, 0.7456F, 2.6F, 0.25F, NSDU), PartPose.offsetAndRotation(-9.0F, -3.4F, 32.0F, -1.5708F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(142, 103).addBox(-0.3728F, -1.3F, -0.9F, 0.7456F, 2.6F, 0.25F, NSDU), PartPose.offsetAndRotation(-9.0F, -3.4F, 32.0F, -1.5708F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(142, 103).addBox(-0.3728F, -1.3F, -0.9F, 0.7456F, 2.6F, 0.25F, NSDU), PartPose.offsetAndRotation(-9.0F, -3.4F, 32.0F, -1.5708F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(197, 99).addBox(-9.553F, -0.6F, -0.6F, 19.106F, 1.2F, 1.2F, NSWDU), PartPose.offsetAndRotation(-8.0F, -3.3F, 21.5F, 3.0425F, -1.4654F, -3.0419F));
        trim_detail.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(204, 111).addBox(-12.4F, -4.6F, 13.3F, 11.9F, 1.0F, 0.45F, NSWDU)
            .texOffs(229, 111).addBox(-0.5F, -4.6F, 13.3F, 11.9F, 1.0F, 0.45F, NSEDU)
            .texOffs(0, 112).addBox(-12.4F, -4.6F, -13.75F, 11.9F, 1.0F, 0.45F, NSWDU)
            .texOffs(25, 112).addBox(-0.5F, -4.6F, -13.75F, 11.9F, 1.0F, 0.45F, NSEDU)
            .texOffs(173, 124).addBox(4.1F, -10.65F, -13.8F, 2.6F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(180, 124).addBox(4.1F, -10.65F, 13.35F, 2.6F, 0.5F, 0.45F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(91, 119).addBox(-1.032F, -0.35F, -0.55F, 2.064F, 0.7F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.6F, -12.85F, -5.75F, 3.1295F, 0.0485F, 2.8966F));
        trim_detail.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(68, 120).addBox(-0.9F, -0.65F, -1.1F, 1.8F, 1.25F, 0.4F, NWEDU)
            .texOffs(73, 121).addBox(-0.95F, -0.65F, 0.7F, 1.9F, 1.3F, 0.12F, SWEDU), PartPose.offsetAndRotation(15.5F, -13.5F, -5.8F, 0.0F, -0.1571F, 0.0F));
        trim_detail.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(98, 119).addBox(-1.032F, -0.35F, -0.55F, 2.064F, 0.7F, 1.1F, NSEDU), PartPose.offsetAndRotation(-13.6F, -12.85F, -5.75F, 0.0121F, 0.0485F, 0.245F));
        trim_detail.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(78, 121).addBox(-0.9F, -0.65F, -1.1F, 1.8F, 1.25F, 0.4F, NWEDU)
            .texOffs(83, 121).addBox(-0.95F, -0.65F, 0.7F, 1.9F, 1.3F, 0.12F, SWEDU), PartPose.offsetAndRotation(-15.5F, -13.5F, -5.8F, 0.0F, 0.1571F, 0.0F));
        trim_detail.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(88, 121).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -11.4F, -4.6F, 0.4174F, -0.131F, 0.2864F));
        trim_detail.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(88, 121).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -11.4F, -4.6F, 0.2675F, -0.3489F, 0.8951F));
        trim_detail.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(88, 121).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -11.4F, -4.6F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(88, 121).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -11.4F, -4.6F, -0.2675F, -0.3489F, 2.2465F));
        trim_detail.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(88, 121).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -11.4F, -4.6F, -0.4174F, -0.131F, 2.8552F));
        trim_detail.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(88, 121).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -11.4F, -4.6F, -0.4174F, 0.131F, -2.8552F));
        trim_detail.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(88, 121).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -11.4F, -4.6F, -0.2675F, 0.3489F, -2.2465F));
        trim_detail.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(88, 121).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -11.4F, -4.6F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(88, 121).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -11.4F, -4.6F, 0.2675F, 0.3489F, -0.8951F));
        trim_detail.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(88, 121).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -11.4F, -4.6F, 0.4174F, 0.131F, -0.2864F));
        trim_detail.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(144, 103).addBox(5.65F, -14.0F, -4.72F, 0.7F, 2.2F, 0.24F, NSWE), PartPose.offsetAndRotation(-5.4F, -18.7819F, -2.9667F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(144, 103).addBox(5.65F, -14.0F, -4.72F, 0.7F, 2.2F, 0.24F, SWE), PartPose.offsetAndRotation(17.4F, -7.9062F, 2.1047F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(144, 103).addBox(5.65F, -14.0F, -4.72F, 0.7F, 2.2F, 0.24F, NSWE), PartPose.offsetAndRotation(12.0F, -23.676F, -5.2488F, -0.4363F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(93, 117).addBox(-8.6F, -11.9F, -6.5F, 3.7F, 1.0F, 1.0F, NSDU), PartPose.offsetAndRotation(0.0F, -3.0121F, 4.3869F, 1.5708F, -1.1345F, -1.5708F));
        trim_detail.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(209, 124).addBox(6.4F, -11.55F, -6.2F, 2.0F, 0.25F, 0.3F, NSEDU)
            .texOffs(214, 124).addBox(3.6F, -11.55F, -6.2F, 2.0F, 0.25F, 0.3F, SWDU), PartPose.offsetAndRotation(0.0F, -3.0121F, 4.3869F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(145, 121).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(7.6F, -5.0F, -7.85F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(148, 121).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(6.0F, -5.0F, -7.85F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(151, 121).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(4.4F, -5.0F, -7.85F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(146, 103).addBox(-0.2F, -0.8F, -0.2F, 0.4F, 1.6F, 0.4F, NSWE), PartPose.offsetAndRotation(0.0F, -7.8F, -2.0F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(93, 121).addBox(-0.55F, -0.5F, -0.5F, 1.1F, 1.0F, 1.0F, NSWED), PartPose.offsetAndRotation(0.0F, -8.9F, -2.1F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(244, 113).addBox(3.6F, -15.7F, 3.5F, 4.8F, 0.7F, 1.1F, NSWED)
            .texOffs(160, 121).addBox(6.9F, -17.0F, 3.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(162, 121).addBox(4.7F, -17.0F, 3.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(254, 0).addBox(9.1F, -15.5F, 4.7F, 0.8F, 7.5F, 0.15F, CubeDeformation.NONE)
            .texOffs(175, 115).addBox(-8.4F, -15.7F, 3.5F, 4.8F, 0.7F, 1.1F, NSWED)
            .texOffs(164, 121).addBox(-5.1F, -17.0F, 3.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(166, 121).addBox(-7.3F, -17.0F, 3.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(254, 8).addBox(-9.9F, -15.5F, 4.7F, 0.8F, 7.5F, 0.15F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -0.9081F, -1.0397F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(246, 55).addBox(-11.6F, -2.9F, -9.4F, 1.2F, 6.6F, 0.8F, NEDU)
            .texOffs(250, 55).addBox(10.4F, -2.9F, -9.4F, 1.2F, 6.6F, 0.8F, NWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(154, 121).addBox(-0.35F, -0.6F, -0.3F, 0.7F, 1.2F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.45F, -19.4F, -3.0F, 0.0F, 0.3491F, 0.1396F));
        trim_detail.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(157, 121).addBox(-0.35F, -0.6F, -0.3F, 0.7F, 1.2F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-0.45F, -19.0F, -3.0F, 0.0F, -0.3491F, 0.1396F));
        PartDefinition hood_trim = trim.addOrReplaceChild("hood_trim", CubeListBuilder.create(), PartPose.offset(0.0F, -12.6969F, -9.3999F));
        hood_trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(160, 115).addBox(-3.3F, -1.4031F, -15.4001F, 6.6F, 1.4F, 0.6F, NWEDU)
            .texOffs(139, 121).addBox(-10.4F, -0.2031F, -17.6001F, 0.6F, 0.6F, 0.6F, CubeDeformation.NONE)
            .texOffs(142, 121).addBox(9.8F, -0.2031F, -17.6001F, 0.6F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.ZERO);
        PartDefinition axle_front = trim.addOrReplaceChild("axle_front", CubeListBuilder.create()
            .texOffs(158, 70).addBox(-1.6F, -6.5F, -20.5F, 3.2F, 3.0F, 3.0F, NSWEU)
            .texOffs(156, 117).addBox(6.7F, -6.0F, -19.8F, 1.6F, 0.4F, 1.6F, NSWU)
            .texOffs(156, 117).addBox(-8.3F, -6.0F, -19.8F, 1.6F, 0.4F, 1.6F, NSEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_front.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(156, 117).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(7.5F, -6.7F, -19.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(156, 117).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(7.5F, -7.6F, -19.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(156, 117).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(7.5F, -8.5F, -19.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(156, 117).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.5F, -6.7F, -19.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(156, 117).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.5F, -7.6F, -19.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(156, 117).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.5F, -8.5F, -19.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(0, 100).addBox(-9.0F, -5.6F, -19.6F, 18.0F, 1.2F, 1.2F, NSWEU), PartPose.ZERO);
        PartDefinition axle_rear = trim.addOrReplaceChild("axle_rear", CubeListBuilder.create()
            .texOffs(171, 70).addBox(-1.6F, -7.5F, 17.5F, 3.2F, 3.0F, 3.0F, NSWEU)
            .texOffs(156, 117).addBox(6.7F, -7.0F, 18.2F, 1.6F, 0.4F, 1.6F, NSWU)
            .texOffs(156, 117).addBox(-8.3F, -7.0F, 18.2F, 1.6F, 0.4F, 1.6F, NSEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_rear.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(156, 117).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(7.5F, -7.7F, 19.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(156, 117).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(7.5F, -8.6F, 19.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(156, 117).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(7.5F, -9.5F, 19.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(156, 117).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.5F, -7.7F, 19.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(156, 117).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-7.5F, -8.6F, 19.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(156, 117).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-7.5F, -9.5F, 19.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(39, 100).addBox(-9.0F, -6.6F, 18.4F, 18.0F, 1.2F, 1.2F, CubeDeformation.NONE), PartPose.ZERO);
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(130, 103).addBox(0.8F, -0.66F, -0.66F, 0.48F, 1.32F, 1.32F, NSEDU)
            .texOffs(243, 124).addBox(0.95F, -1.1411F, 0.5183F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(243, 124).addBox(0.95F, 0.1871F, 0.9499F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(243, 124).addBox(0.95F, 1.008F, -0.18F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(243, 124).addBox(0.95F, 0.1871F, -1.3099F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(243, 124).addBox(0.95F, -1.1411F, -0.8783F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offset(12.0F, 19.0F, -19.0F));
        wheel_fl.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(87, 27).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(2.1F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(87, 37).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-2.1F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(110, 103).addBox(-0.8976F, -1.15F, -3.35F, 1.7953F, 2.3F, 0.4F, NSWU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(110, 103).addBox(-0.8976F, -1.15F, -3.35F, 1.7953F, 2.3F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(110, 103).addBox(-0.8976F, -1.15F, -3.35F, 1.7953F, 2.3F, 0.4F, NSWU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(110, 103).addBox(-0.8976F, -1.15F, -3.35F, 1.7953F, 2.3F, 0.4F, NSWU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(110, 103).addBox(-0.8976F, -1.15F, -3.35F, 1.7953F, 2.3F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(110, 103).addBox(-0.8976F, -1.15F, -3.35F, 1.7953F, 2.3F, 0.4F, NSWU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(110, 103).addBox(-0.8976F, -1.15F, -3.35F, 1.7953F, 2.3F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(110, 103).addBox(-0.8976F, -1.15F, -3.35F, 1.7953F, 2.3F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(110, 103).addBox(-0.8976F, -1.15F, -3.35F, 1.7953F, 2.3F, 0.4F, NSWU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(110, 103).addBox(-0.8976F, -1.15F, -3.35F, 1.7953F, 2.3F, 0.4F, NSWU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(110, 103).addBox(-0.8976F, -1.15F, -3.35F, 1.7953F, 2.3F, 0.4F, NSWU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(110, 103).addBox(-0.8976F, -1.15F, -3.35F, 1.7953F, 2.3F, 0.4F, NSWU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(241, 63).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(18, 64).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(0.65F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(32, 64).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(-0.1F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(136, 121).addBox(-0.38F, -0.462F, -0.462F, 0.4F, 0.924F, 0.924F, NSEDU), PartPose.offsetAndRotation(1.28F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-12.0F, 19.0F, -19.0F));
        wheel_fr.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(245, 80).addBox(-0.9946F, -1.8F, -5.0F, 1.9891F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(87, 27).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-2.1F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(87, 37).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(2.1F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(110, 103).addBox(-0.8976F, -1.15F, -3.35F, 1.7953F, 2.3F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(110, 103).addBox(-0.8976F, -1.15F, -3.35F, 1.7953F, 2.3F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(110, 103).addBox(-0.8976F, -1.15F, -3.35F, 1.7953F, 2.3F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(110, 103).addBox(-0.8976F, -1.15F, -3.35F, 1.7953F, 2.3F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(110, 103).addBox(-0.8976F, -1.15F, -3.35F, 1.7953F, 2.3F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(110, 103).addBox(-0.8976F, -1.15F, -3.35F, 1.7953F, 2.3F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(110, 103).addBox(-0.8976F, -1.15F, -3.35F, 1.7953F, 2.3F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(110, 103).addBox(-0.8976F, -1.15F, -3.35F, 1.7953F, 2.3F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(110, 103).addBox(-0.8976F, -1.15F, -3.35F, 1.7953F, 2.3F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(110, 103).addBox(-0.8976F, -1.15F, -3.35F, 1.7953F, 2.3F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(110, 103).addBox(-0.8976F, -1.15F, -3.35F, 1.7953F, 2.3F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(110, 103).addBox(-0.8976F, -1.15F, -3.35F, 1.7953F, 2.3F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(241, 63).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(18, 64).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-0.65F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(32, 64).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(0.1F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(130, 103).addBox(0.8F, -0.66F, -0.66F, 0.48F, 1.32F, 1.32F, NSEDU)
            .texOffs(243, 124).addBox(0.95F, -1.1411F, 0.5183F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(243, 124).addBox(0.95F, 0.1871F, 0.9499F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(243, 124).addBox(0.95F, 1.008F, -0.18F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(243, 124).addBox(0.95F, 0.1871F, -1.3099F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(243, 124).addBox(0.95F, -1.1411F, -0.8783F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(136, 121).addBox(-0.38F, -0.462F, -0.462F, 0.4F, 0.924F, 0.924F, NSEDU), PartPose.offsetAndRotation(-1.28F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(154, 93).addBox(1.0503F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(245, 124).addBox(1.2003F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(245, 124).addBox(1.2003F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(245, 124).addBox(1.2003F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(245, 124).addBox(1.2003F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(245, 124).addBox(1.2003F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offset(11.9F, 18.0F, 19.0F));
        wheel_rl.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(165, 25).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(189, 25).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(249, 102).addBox(-1.0744F, -1.2249F, -4.01F, 2.149F, 2.4497F, 0.4F, NSWU), PartPose.offsetAndRotation(1.3951F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(249, 102).addBox(-1.0744F, -1.2249F, -4.01F, 2.149F, 2.4497F, 0.4F, NSWU), PartPose.offsetAndRotation(1.3951F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(249, 102).addBox(-1.0744F, -1.2249F, -4.01F, 2.149F, 2.4497F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.3951F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(249, 102).addBox(-1.0744F, -1.2249F, -4.01F, 2.149F, 2.4497F, 0.4F, NSWU), PartPose.offsetAndRotation(1.3951F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(249, 102).addBox(-1.0744F, -1.2249F, -4.01F, 2.149F, 2.4497F, 0.4F, NSWU), PartPose.offsetAndRotation(1.3951F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(249, 102).addBox(-1.0744F, -1.2249F, -4.01F, 2.149F, 2.4497F, 0.4F, NSWU), PartPose.offsetAndRotation(1.3951F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(249, 102).addBox(-1.0744F, -1.2249F, -4.01F, 2.149F, 2.4497F, 0.4F, NSWU), PartPose.offsetAndRotation(1.3951F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(249, 102).addBox(-1.0744F, -1.2249F, -4.01F, 2.149F, 2.4497F, 0.4F, NSWU), PartPose.offsetAndRotation(1.3951F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(249, 102).addBox(-1.0744F, -1.2249F, -4.01F, 2.149F, 2.4497F, 0.4F, NSWU), PartPose.offsetAndRotation(1.3951F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(249, 102).addBox(-1.0744F, -1.2249F, -4.01F, 2.149F, 2.4497F, 0.4F, NSWU), PartPose.offsetAndRotation(1.3951F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(249, 102).addBox(-1.0744F, -1.2249F, -4.01F, 2.149F, 2.4497F, 0.4F, NSWU), PartPose.offsetAndRotation(1.3951F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(249, 102).addBox(-1.0744F, -1.2249F, -4.01F, 2.149F, 2.4497F, 0.4F, NSWU), PartPose.offsetAndRotation(1.3951F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(121, 56).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(1.2503F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(137, 56).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(0.9003F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(153, 56).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(0.1503F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(134, 103).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(1.5303F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-11.9F, 18.0F, 19.0F));
        wheel_rr.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r485", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r486", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r487", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r488", CubeListBuilder.create()
            .texOffs(192, 70).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r489", CubeListBuilder.create()
            .texOffs(165, 25).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r490", CubeListBuilder.create()
            .texOffs(189, 25).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r491", CubeListBuilder.create()
            .texOffs(249, 102).addBox(-1.0745F, -1.2249F, -4.01F, 2.149F, 2.4497F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.3951F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r492", CubeListBuilder.create()
            .texOffs(249, 102).addBox(-1.0745F, -1.2249F, -4.01F, 2.149F, 2.4497F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.3951F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r493", CubeListBuilder.create()
            .texOffs(249, 102).addBox(-1.0745F, -1.2249F, -4.01F, 2.149F, 2.4497F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.3951F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r494", CubeListBuilder.create()
            .texOffs(249, 102).addBox(-1.0745F, -1.2249F, -4.01F, 2.149F, 2.4497F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.3951F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r495", CubeListBuilder.create()
            .texOffs(249, 102).addBox(-1.0745F, -1.2249F, -4.01F, 2.149F, 2.4497F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.3951F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r496", CubeListBuilder.create()
            .texOffs(249, 102).addBox(-1.0745F, -1.2249F, -4.01F, 2.149F, 2.4497F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.3951F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r497", CubeListBuilder.create()
            .texOffs(249, 102).addBox(-1.0745F, -1.2249F, -4.01F, 2.149F, 2.4497F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.3951F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r498", CubeListBuilder.create()
            .texOffs(249, 102).addBox(-1.0745F, -1.2249F, -4.01F, 2.149F, 2.4497F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.3951F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r499", CubeListBuilder.create()
            .texOffs(249, 102).addBox(-1.0745F, -1.2249F, -4.01F, 2.149F, 2.4497F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.3951F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r500", CubeListBuilder.create()
            .texOffs(249, 102).addBox(-1.0745F, -1.2249F, -4.01F, 2.149F, 2.4497F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.3951F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r501", CubeListBuilder.create()
            .texOffs(249, 102).addBox(-1.0745F, -1.2249F, -4.01F, 2.149F, 2.4497F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.3951F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r502", CubeListBuilder.create()
            .texOffs(249, 102).addBox(-1.0745F, -1.2249F, -4.01F, 2.149F, 2.4497F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.3951F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r503", CubeListBuilder.create()
            .texOffs(121, 56).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-1.2503F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r504", CubeListBuilder.create()
            .texOffs(137, 56).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-0.9003F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r505", CubeListBuilder.create()
            .texOffs(153, 56).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-0.1503F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r506", CubeListBuilder.create()
            .texOffs(154, 93).addBox(1.0503F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(245, 124).addBox(1.2003F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(245, 124).addBox(1.2003F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(245, 124).addBox(1.2003F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(245, 124).addBox(1.2003F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(245, 124).addBox(1.2003F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r507", CubeListBuilder.create()
            .texOffs(134, 103).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(-1.5303F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void lights(PartDefinition root) {
        root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(68, 103).addBox(5.4F, -10.1F, -30.15F, 3.0F, 3.0F, 0.0F, N)
            .texOffs(74, 103).addBox(8.7F, -10.1F, -30.15F, 3.0F, 3.0F, 0.0F, N)
            .texOffs(80, 103).addBox(-8.4F, -10.1F, -30.15F, 3.0F, 3.0F, 0.0F, N)
            .texOffs(86, 103).addBox(-11.7F, -10.1F, -30.15F, 3.0F, 3.0F, 0.0F, N)
            .texOffs(159, 93).addBox(4.45F, -11.7F, 31.1F, 1.9F, 2.6F, 0.6F, SWEDU)
            .texOffs(164, 93).addBox(7.05F, -11.7F, 31.1F, 1.9F, 2.6F, 0.6F, SWEDU)
            .texOffs(169, 93).addBox(9.65F, -11.7F, 31.1F, 1.9F, 2.6F, 0.6F, SWEDU)
            .texOffs(174, 93).addBox(-6.35F, -11.7F, 31.1F, 1.9F, 2.6F, 0.6F, SWEDU)
            .texOffs(179, 93).addBox(-8.95F, -11.7F, 31.1F, 1.9F, 2.6F, 0.6F, SWEDU)
            .texOffs(184, 93).addBox(-11.55F, -11.7F, 31.1F, 1.9F, 2.6F, 0.6F, SWEDU)
            .texOffs(0, 103).addBox(3.4F, -13.7F, -6.45F, 5.2F, 2.4F, 0.4F, SWE)
            .texOffs(244, 89).addBox(-2.3F, -13.3F, -6.8F, 4.6F, 2.9F, 0.5F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(52, 103).addBox(-12.13F, -4.03F, -30.93F, 2.86F, 1.16F, 1.06F, CubeDeformation.NONE)
            .texOffs(83, 93).addBox(-11.68F, -11.83F, 30.97F, 2.16F, 2.86F, 0.88F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(60, 103).addBox(9.27F, -4.03F, -30.93F, 2.86F, 1.16F, 1.06F, CubeDeformation.NONE)
            .texOffs(76, 93).addBox(9.52F, -11.83F, 30.97F, 2.16F, 2.86F, 0.88F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }
}
