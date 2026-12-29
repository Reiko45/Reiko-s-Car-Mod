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
 * Heavy Pickup: the same model as {@code blockbench/heavy_pickup.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/heavy_pickup.png}, by {@code tools/models/build.py heavy_pickup}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class HeavyPickupModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> ED = EnumSet.of(Direction.EAST, Direction.DOWN);
    private static final Set<Direction> EDU = EnumSet.of(Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> ND = EnumSet.of(Direction.NORTH, Direction.DOWN);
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
    private static final Set<Direction> NWD = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWED = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWEU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> S = EnumSet.of(Direction.SOUTH);
    private static final Set<Direction> SD = EnumSet.of(Direction.SOUTH, Direction.DOWN);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SE = EnumSet.of(Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> SED = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SU = EnumSet.of(Direction.SOUTH, Direction.UP);
    private static final Set<Direction> SWD = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> SWE = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> SWED = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> SWU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> W = EnumSet.of(Direction.WEST);
    private static final Set<Direction> WE = EnumSet.of(Direction.WEST, Direction.EAST);
    private static final Set<Direction> WEDU = EnumSet.of(Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);

    private HeavyPickupModel() {
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        body(root);
        trim(root);
        trim2(root);
        wheelFl(root);
        wheelFr(root);
        wheelRl(root);
        wheelRr(root);
        lights(root);
        signalL(root);
        signalR(root);
        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 145).addBox(-15.8F, -14.4F, -34.0F, 31.6F, 4.2F, 0.0F, N)
            .texOffs(130, 138).addBox(-15.8F, -20.2F, -34.0F, 31.6F, 5.8F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(187, 207).addBox(-1.0756F, -0.8981F, 0.0F, 2.1821F, 1.7105F, 0.0F, N), PartPose.offsetAndRotation(-15.1625F, -9.4F, -33.1F, 0.0343F, 1.0634F, -0.4933F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(192, 207).addBox(-1.1065F, -0.8981F, 0.0F, 2.1821F, 1.7105F, 0.0F, N), PartPose.offsetAndRotation(15.1625F, -9.4F, -33.1F, 0.0343F, -1.0634F, 0.4933F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(0, 206).addBox(-2.2278F, -0.9505F, 0.0F, 4.3375F, 1.9516F, 0.0F, N), PartPose.offsetAndRotation(-15.7875F, -12.15F, -33.1F, 1.2476F, 0.0116F, 1.4636F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(9, 206).addBox(-2.1097F, -0.9505F, 0.0F, 4.3375F, 1.9516F, 0.0F, N), PartPose.offsetAndRotation(15.7875F, -12.15F, -33.1F, 1.2476F, -0.0116F, -1.4636F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(0, 204).addBox(-3.4359F, -0.9114F, 0.0F, 7.1079F, 1.8372F, 0.0F, N), PartPose.offsetAndRotation(-15.8875F, -17.425F, -33.1F, -1.4146F, 0.0022F, -1.5356F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(15, 204).addBox(-3.672F, -0.9114F, 0.0F, 7.1079F, 1.8372F, 0.0F, N), PartPose.offsetAndRotation(15.8875F, -17.425F, -33.1F, -1.4146F, -0.0022F, 1.5356F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(38, 124).addBox(-4.3282F, -3.6726F, 0.0F, 8.6412F, 7.5945F, 0.0F, N), PartPose.offsetAndRotation(-16.125F, -17.675F, -28.1F, 1.1622F, 1.5058F, 1.2105F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(56, 124).addBox(-4.313F, -3.6726F, 0.0F, 8.6412F, 7.5945F, 0.0F, N), PartPose.offsetAndRotation(16.125F, -17.675F, -28.1F, 1.1622F, -1.5058F, -1.2105F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(0, 124).addBox(-4.6316F, -3.8768F, 0.0F, 9.2582F, 7.9034F, 0.0F, N), PartPose.offsetAndRotation(-16.225F, -17.875F, -19.5F, 1.5482F, 1.5375F, 1.5933F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(19, 124).addBox(-4.6266F, -3.8768F, 0.0F, 9.2582F, 7.9034F, 0.0F, N), PartPose.offsetAndRotation(16.225F, -17.875F, -19.5F, 1.5482F, -1.5375F, -1.5933F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(137, 201).addBox(-4.4333F, -0.8635F, 0.0F, 8.8667F, 1.727F, 0.0F, N), PartPose.offsetAndRotation(-15.825F, -8.4F, -10.4667F, 0.3859F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(155, 201).addBox(-4.4333F, -0.8635F, 0.0F, 8.8667F, 1.727F, 0.0F, N), PartPose.offsetAndRotation(15.825F, -8.4F, -10.4667F, 0.3859F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(158, 154).addBox(-4.4333F, -2.4033F, 0.0F, 8.8667F, 4.8065F, 0.0F, N), PartPose.offsetAndRotation(-16.275F, -11.6F, -10.4667F, 0.052F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(176, 154).addBox(-4.4333F, -2.4033F, 0.0F, 8.8667F, 4.8065F, 0.0F, N), PartPose.offsetAndRotation(16.275F, -11.6F, -10.4667F, 0.052F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(74, 124).addBox(-4.4333F, -3.854F, 0.0F, 8.8667F, 7.708F, 0.0F, N), PartPose.offsetAndRotation(-16.225F, -17.85F, -10.4667F, -0.0454F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(92, 124).addBox(-4.4333F, -3.854F, 0.0F, 8.8667F, 7.708F, 0.0F, N), PartPose.offsetAndRotation(16.225F, -17.85F, -10.4667F, -0.0454F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(209, 201).addBox(-4.4333F, -0.8635F, 0.0F, 8.8667F, 1.727F, 0.0F, N), PartPose.offsetAndRotation(-15.825F, -8.4F, -1.6F, 0.3859F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(227, 201).addBox(-4.4333F, -0.8635F, 0.0F, 8.8667F, 1.727F, 0.0F, N), PartPose.offsetAndRotation(15.825F, -8.4F, -1.6F, 0.3859F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(194, 154).addBox(-4.4333F, -2.4033F, 0.0F, 8.8667F, 4.8065F, 0.0F, N), PartPose.offsetAndRotation(-16.275F, -11.6F, -1.6F, 0.052F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(212, 154).addBox(-4.4333F, -2.4033F, 0.0F, 8.8667F, 4.8065F, 0.0F, N), PartPose.offsetAndRotation(16.275F, -11.6F, -1.6F, 0.052F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(110, 124).addBox(-4.4333F, -3.854F, 0.0F, 8.8667F, 7.708F, 0.0F, N), PartPose.offsetAndRotation(-16.225F, -17.85F, -1.6F, -0.0454F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(128, 124).addBox(-4.4333F, -3.854F, 0.0F, 8.8667F, 7.708F, 0.0F, N), PartPose.offsetAndRotation(16.225F, -17.85F, -1.6F, -0.0454F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(36, 202).addBox(-4.4333F, -0.8635F, 0.0F, 8.8667F, 1.727F, 0.0F, N), PartPose.offsetAndRotation(-15.825F, -8.4F, 7.2667F, 0.3859F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(54, 202).addBox(-4.4333F, -0.8635F, 0.0F, 8.8667F, 1.727F, 0.0F, N), PartPose.offsetAndRotation(15.825F, -8.4F, 7.2667F, 0.3859F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(230, 154).addBox(-4.4333F, -2.4033F, 0.0F, 8.8667F, 4.8065F, 0.0F, N), PartPose.offsetAndRotation(-16.275F, -11.6F, 7.2667F, 0.052F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(0, 155).addBox(-4.4333F, -2.4033F, 0.0F, 8.8667F, 4.8065F, 0.0F, N), PartPose.offsetAndRotation(16.275F, -11.6F, 7.2667F, 0.052F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(146, 124).addBox(-4.4333F, -3.854F, 0.0F, 8.8667F, 7.708F, 0.0F, N), PartPose.offsetAndRotation(-16.225F, -17.85F, 7.2667F, -0.0454F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(164, 124).addBox(-4.4333F, -3.854F, 0.0F, 8.8667F, 7.708F, 0.0F, N), PartPose.offsetAndRotation(16.225F, -17.85F, 7.2667F, -0.0454F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(221, 199).addBox(-5.0856F, -0.8629F, 0.0F, 10.1712F, 1.7258F, 0.0F, N), PartPose.offsetAndRotation(-15.825F, -8.6F, 16.95F, 1.957F, 1.5312F, 1.5708F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(0, 200).addBox(-5.0856F, -0.8629F, 0.0F, 10.1712F, 1.7258F, 0.0F, N), PartPose.offsetAndRotation(15.825F, -8.6F, 16.95F, 1.957F, -1.5312F, -1.5708F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(44, 150).addBox(-5.1371F, -2.5011F, 0.0F, 10.282F, 4.8027F, 0.0F, N), PartPose.offsetAndRotation(-16.275F, -11.7F, 16.95F, 1.598F, 1.5313F, 1.5437F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(65, 150).addBox(-5.145F, -2.5011F, 0.0F, 10.282F, 4.8027F, 0.0F, N), PartPose.offsetAndRotation(16.275F, -11.7F, 16.95F, 1.598F, -1.5313F, -1.5437F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(65, 132).addBox(-5.05F, -3.2547F, 0.0F, 10.1F, 6.5094F, 0.0F, N), PartPose.offsetAndRotation(-16.225F, -17.25F, 16.95F, -0.0538F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(86, 132).addBox(-5.05F, -3.2547F, 0.0F, 10.1F, 6.5094F, 0.0F, N), PartPose.offsetAndRotation(16.225F, -17.25F, 16.95F, -0.0538F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(23, 198).addBox(-5.3339F, -0.863F, 0.0F, 10.6679F, 1.7259F, 0.0F, N), PartPose.offsetAndRotation(-15.825F, -9.0F, 27.3F, 1.9569F, 1.5331F, 1.5708F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(45, 198).addBox(-5.3339F, -0.863F, 0.0F, 10.6679F, 1.7259F, 0.0F, N), PartPose.offsetAndRotation(15.825F, -9.0F, 27.3F, 1.9569F, -1.5331F, -1.5708F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-5.3754F, -2.3017F, 0.0F, 10.7584F, 4.404F, 0.0F, N), PartPose.offsetAndRotation(-16.275F, -11.9F, 27.3F, 1.6006F, 1.5331F, 1.5411F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(22, 150).addBox(-5.383F, -2.3017F, 0.0F, 10.7584F, 4.404F, 0.0F, N), PartPose.offsetAndRotation(16.275F, -11.9F, 27.3F, 1.6006F, -1.5331F, -1.5411F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(218, 124).addBox(-5.3F, -3.2547F, 0.0F, 10.6F, 6.5094F, 0.0F, N), PartPose.offsetAndRotation(-16.225F, -17.25F, 27.3F, -0.0538F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(218, 131).addBox(-5.3F, -3.2547F, 0.0F, 10.6F, 6.5094F, 0.0F, N), PartPose.offsetAndRotation(16.225F, -17.25F, 27.3F, -0.0538F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(124, 159).addBox(-16.1F, -2.0F, 0.0F, 32.2F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -12.4F, 33.8F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(0, 132).addBox(-16.1F, -3.1F, 0.0F, 32.2F, 6.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -17.5F, 33.8F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(31, 34).addBox(-6.78F, -8.3515F, 0.0F, 13.95F, 14.2562F, 0.0F, N), PartPose.offsetAndRotation(14.4478F, -28.04F, -9.42F, -0.1482F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(59, 34).addBox(-7.17F, -8.3515F, 0.0F, 13.95F, 14.2562F, 0.0F, N), PartPose.offsetAndRotation(-14.4478F, -28.04F, -9.42F, -0.1482F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(87, 34).addBox(-8.11F, -8.3515F, 0.0F, 13.95F, 14.2562F, 0.0F, N), PartPose.offsetAndRotation(14.4478F, -28.04F, 5.86F, -0.1482F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(115, 34).addBox(-5.84F, -8.3515F, 0.0F, 13.95F, 14.2562F, 0.0F, N), PartPose.offsetAndRotation(-14.4478F, -28.04F, 5.86F, -0.1482F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(178, 182).addBox(-7.1632F, -1.4776F, 0.0F, 14.3265F, 2.9552F, 0.0F, N), PartPose.offsetAndRotation(13.6925F, -29.75F, -13.3F, 0.0F, 0.4168F, 1.5708F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(207, 182).addBox(-7.1633F, -1.4776F, 0.0F, 14.3265F, 2.9552F, 0.0F, N), PartPose.offsetAndRotation(-13.6925F, -29.75F, -13.3F, 0.0F, 0.4168F, 1.5708F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(145, 185).addBox(-6.573F, -1.4776F, 0.0F, 13.1461F, 2.9552F, 0.0F, N), PartPose.offsetAndRotation(13.6925F, -29.75F, 11.15F, -3.1416F, -0.0838F, 1.5708F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(172, 185).addBox(-6.5731F, -1.4776F, 0.0F, 13.1461F, 2.9552F, 0.0F, N), PartPose.offsetAndRotation(-13.6925F, -29.75F, 11.15F, -3.1416F, -0.0838F, 1.5708F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(108, 203).addBox(-4.45F, -0.922F, 0.0F, 8.9F, 1.8439F, 0.0F, N), PartPose.offsetAndRotation(-12.5F, -37.0F, -4.35F, -0.8622F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(126, 203).addBox(-4.45F, -0.922F, 0.0F, 8.9F, 1.8439F, 0.0F, N), PartPose.offsetAndRotation(12.5F, -37.0F, -4.35F, -0.8622F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-4.45F, -1.5133F, 0.0F, 8.9F, 3.0265F, 0.0F, N), PartPose.offsetAndRotation(-10.3F, -37.8F, -4.35F, -1.4382F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(58, 164).addBox(-4.45F, -1.5133F, 0.0F, 8.9F, 3.0265F, 0.0F, N), PartPose.offsetAndRotation(10.3F, -37.8F, -4.35F, -1.7033F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(147, 97).addBox(-8.8F, -4.45F, 0.0F, 17.6F, 8.9F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -38.0F, -4.35F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(144, 203).addBox(-4.45F, -0.922F, 0.0F, 8.9F, 1.8439F, 0.0F, N), PartPose.offsetAndRotation(-12.5F, -37.0F, 4.55F, -0.8622F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(162, 203).addBox(-4.45F, -0.922F, 0.0F, 8.9F, 1.8439F, 0.0F, N), PartPose.offsetAndRotation(12.5F, -37.0F, 4.55F, -0.8622F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(76, 164).addBox(-4.45F, -1.5133F, 0.0F, 8.9F, 3.0265F, 0.0F, N), PartPose.offsetAndRotation(-10.3F, -37.8F, 4.55F, -1.4382F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(94, 164).addBox(-4.45F, -1.5133F, 0.0F, 8.9F, 3.0265F, 0.0F, N), PartPose.offsetAndRotation(10.3F, -37.8F, 4.55F, -1.7033F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(183, 97).addBox(-8.8F, -4.45F, 0.0F, 17.6F, 8.9F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -38.0F, 4.55F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(170, 179).addBox(-13.2F, -1.1673F, 0.0F, 26.4F, 2.3345F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -37.15F, -9.6F, -0.7551F, 0.0F, 0.0F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(0, 180).addBox(-13.2F, -1.1673F, 0.0F, 26.4F, 2.3345F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -37.15F, 9.8F, 2.3865F, 0.0F, 3.1416F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(0, 194).addBox(-15.2F, -10.2F, -34.0F, 30.4F, 1.2F, 0.0F, N)
            .texOffs(144, 193).addBox(-15.7F, -21.4F, -34.0F, 31.4F, 1.2F, 0.0F, N)
            .texOffs(113, 209).addBox(-15.0F, -22.2F, -34.0F, 30.0F, 0.8F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(127, 207).addBox(-1.3037F, -0.6572F, 0.0F, 2.5818F, 1.3385F, 0.0F, N), PartPose.offsetAndRotation(-15.4375F, -21.275F, -33.1F, 0.8456F, 1.0695F, 1.4052F));
        body_detail.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(133, 207).addBox(-1.278F, -0.6572F, 0.0F, 2.5818F, 1.3385F, 0.0F, N), PartPose.offsetAndRotation(15.4375F, -21.275F, -33.1F, 0.8456F, -1.0695F, -1.4052F));
        body_detail.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(214, 203).addBox(-4.1405F, -0.726F, 0.0F, 8.2809F, 1.4521F, 0.0F, N), PartPose.offsetAndRotation(-15.625F, -22.0F, -28.1F, 0.7256F, 1.5052F, 1.1903F));
        body_detail.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(231, 203).addBox(-4.1405F, -0.726F, 0.0F, 8.2809F, 1.4521F, 0.0F, N), PartPose.offsetAndRotation(15.625F, -22.0F, -28.1F, 0.7256F, -1.5052F, -1.1903F));
        body_detail.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(63, 200).addBox(-4.5242F, -0.7264F, 0.0F, 9.0483F, 1.4528F, 0.0F, N), PartPose.offsetAndRotation(-15.725F, -22.4F, -19.5F, 1.1069F, 1.5375F, 1.5708F));
        body_detail.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(82, 200).addBox(-4.5242F, -0.7264F, 0.0F, 9.0483F, 1.4528F, 0.0F, N), PartPose.offsetAndRotation(15.725F, -22.4F, -19.5F, 1.1069F, -1.5375F, -1.5708F));
        body_detail.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(245, 209).addBox(-2.4033F, -0.05F, 0.0F, 4.8065F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(-16.275F, -11.6F, -14.95F, 1.5708F, 0.0F, 1.5188F));
        body_detail.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(230, 210).addBox(-2.4033F, -0.05F, 0.0F, 4.8065F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(16.275F, -11.6F, -14.95F, -1.5708F, 0.0F, 1.6228F));
        body_detail.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(229, 209).addBox(-4.0038F, -0.05F, 0.0F, 7.9078F, 0.1003F, 0.0F, N), PartPose.offsetAndRotation(-16.225F, -17.9F, -14.95F, 1.6156F, 0.0F, 1.6156F));
        body_detail.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(158, 210).addBox(-3.9039F, -0.05F, 0.0F, 7.9078F, 0.1003F, 0.0F, N), PartPose.offsetAndRotation(16.225F, -17.9F, -14.95F, 1.6156F, 0.0F, -1.6156F));
        body_detail.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(62, 211).addBox(-0.8162F, -0.0671F, 0.0F, 1.6323F, 0.1342F, 0.0F, N), PartPose.offsetAndRotation(-15.725F, -22.45F, -14.95F, 2.3005F, 0.0F, 2.0344F));
        body_detail.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(66, 211).addBox(-0.8162F, -0.0671F, 0.0F, 1.6323F, 0.1342F, 0.0F, N), PartPose.offsetAndRotation(15.725F, -22.45F, -14.95F, 2.3005F, 0.0F, -2.0344F));
        body_detail.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(173, 201).addBox(-4.4333F, -0.7267F, 0.0F, 8.8667F, 1.4534F, 0.0F, N), PartPose.offsetAndRotation(-15.725F, -22.35F, -10.4667F, -0.4636F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(191, 201).addBox(-4.4333F, -0.7267F, 0.0F, 8.8667F, 1.4534F, 0.0F, N), PartPose.offsetAndRotation(15.725F, -22.35F, -10.4667F, -0.4636F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(0, 202).addBox(-4.4333F, -0.7267F, 0.0F, 8.8667F, 1.4534F, 0.0F, N), PartPose.offsetAndRotation(-15.725F, -22.35F, -1.6F, -0.4636F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(18, 202).addBox(-4.4333F, -0.7267F, 0.0F, 8.8667F, 1.4534F, 0.0F, N), PartPose.offsetAndRotation(15.725F, -22.35F, -1.6F, -0.4636F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(72, 202).addBox(-4.4333F, -0.7267F, 0.0F, 8.8667F, 1.4534F, 0.0F, N), PartPose.offsetAndRotation(-15.725F, -22.35F, 7.2667F, -0.4636F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(90, 203).addBox(-4.4333F, -0.7267F, 0.0F, 8.8667F, 1.4534F, 0.0F, N), PartPose.offsetAndRotation(15.725F, -22.35F, 7.2667F, -0.4636F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(70, 211).addBox(-0.8635F, -0.1F, 0.0F, 1.727F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(-15.825F, -8.4F, 11.8F, 1.5708F, 0.0F, 1.1849F));
        body_detail.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(74, 211).addBox(-0.8635F, -0.1F, 0.0F, 1.727F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(15.825F, -8.4F, 11.8F, -1.5708F, 0.0F, 1.9567F));
        body_detail.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(240, 210).addBox(-2.4033F, -0.1F, 0.0F, 4.8065F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(-16.275F, -11.6F, 11.8F, 1.5708F, 0.0F, 1.5188F));
        body_detail.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(0, 211).addBox(-2.4033F, -0.1F, 0.0F, 4.8065F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(16.275F, -11.6F, 11.8F, -1.5708F, 0.0F, 1.6228F));
        body_detail.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(174, 210).addBox(-4.1536F, -0.1009F, 0.0F, 7.708F, 0.2058F, 0.0F, N), PartPose.offsetAndRotation(-16.225F, -17.55F, 11.8F, 1.7174F, -0.0006F, 1.62F));
        body_detail.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(190, 210).addBox(-3.5544F, -0.1009F, 0.0F, 7.708F, 0.2058F, 0.0F, N), PartPose.offsetAndRotation(16.225F, -17.55F, 11.8F, 1.7174F, 0.0006F, -1.62F));
        body_detail.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(250, 210).addBox(-1.2634F, -0.2864F, 0.0F, 2.5268F, 0.5727F, 0.0F, N), PartPose.offsetAndRotation(-15.725F, -21.75F, 11.8F, 2.7849F, 0.0F, 2.0344F));
        body_detail.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(38, 211).addBox(-1.2634F, -0.2864F, 0.0F, 2.5268F, 0.5727F, 0.0F, N), PartPose.offsetAndRotation(15.725F, -21.75F, 11.8F, 2.7849F, 0.0F, -2.0344F));
        body_detail.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(21, 200).addBox(-5.05F, -0.7267F, 0.0F, 10.1F, 1.4534F, 0.0F, N), PartPose.offsetAndRotation(-15.725F, -21.15F, 16.95F, -0.4636F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(42, 200).addBox(-5.05F, -0.7267F, 0.0F, 10.1F, 1.4534F, 0.0F, N), PartPose.offsetAndRotation(15.725F, -21.15F, 16.95F, -0.4636F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(67, 198).addBox(-5.3F, -0.7267F, 0.0F, 10.6F, 1.4534F, 0.0F, N), PartPose.offsetAndRotation(-15.725F, -21.15F, 27.3F, -0.4636F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(89, 198).addBox(-5.3F, -0.7267F, 0.0F, 10.6F, 1.4534F, 0.0F, N), PartPose.offsetAndRotation(15.725F, -21.15F, 27.3F, -0.4636F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(197, 207).addBox(-1.043F, -0.6612F, 0.0F, 2.0047F, 1.3007F, 0.0F, N), PartPose.offsetAndRotation(-15.6875F, -9.45F, 33.2F, -1.9339F, -0.0123F, -1.989F));
        body_detail.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(202, 207).addBox(-0.9617F, -0.6612F, 0.0F, 2.0047F, 1.3007F, 0.0F, N), PartPose.offsetAndRotation(15.6875F, -9.45F, 33.2F, -1.9339F, 0.0123F, 1.989F));
        body_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(18, 206).addBox(-2.1949F, -0.6244F, 0.0F, 4.3884F, 1.2428F, 0.0F, N), PartPose.offsetAndRotation(-16.1375F, -12.2F, 33.2F, -1.8134F, 0.0015F, -1.6273F));
        body_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(27, 206).addBox(-2.1935F, -0.6244F, 0.0F, 4.3884F, 1.2428F, 0.0F, N), PartPose.offsetAndRotation(16.1375F, -12.2F, 33.2F, -1.8134F, -0.0015F, 1.6273F));
        body_detail.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(60, 204).addBox(-3.2323F, -0.6092F, 0.0F, 6.6177F, 1.2302F, 0.0F, N), PartPose.offsetAndRotation(-16.1125F, -17.375F, 33.2F, 1.7473F, 0.0018F, 1.6144F));
        body_detail.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(74, 204).addBox(-3.3854F, -0.6092F, 0.0F, 6.6177F, 1.2302F, 0.0F, N), PartPose.offsetAndRotation(16.1125F, -17.375F, 33.2F, 1.7473F, -0.0018F, -1.6144F));
        body_detail.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(24, 208).addBox(-0.6987F, -0.6026F, 0.0F, 1.4532F, 1.2073F, 0.0F, N), PartPose.offsetAndRotation(-15.6625F, -21.15F, 33.2F, 1.6629F, -0.0015F, 2.0508F));
        body_detail.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(27, 208).addBox(-0.7546F, -0.6026F, 0.0F, 1.4532F, 1.2073F, 0.0F, N), PartPose.offsetAndRotation(15.6625F, -21.15F, 33.2F, 1.6629F, 0.0015F, -2.0508F));
        body_detail.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(144, 191).addBox(-15.9F, -0.7F, 0.0F, 31.8F, 1.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -9.7F, 33.8F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(49, 209).addBox(-15.9F, -0.5F, 0.0F, 31.8F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -21.1F, 33.8F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(151, 195).addBox(-7.2296F, -0.3F, -0.3F, 14.4594F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.0125F, -29.75F, -13.3F, -1.5708F, 0.4127F, 1.4226F));
        body_detail.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(213, 195).addBox(-7.2297F, -0.3F, -0.3F, 14.4594F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.0125F, -29.75F, -13.3F, -1.5708F, 0.4127F, 1.719F));
        body_detail.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(114, 197).addBox(-6.6453F, -0.3F, -0.3F, 13.2907F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.0125F, -29.75F, 11.15F, -1.5708F, -0.0829F, 1.4226F));
        body_detail.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(142, 197).addBox(-6.6454F, -0.3F, -0.3F, 13.2907F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.0125F, -29.75F, 11.15F, -1.5708F, -0.0829F, 1.719F));
        body_detail.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(207, 207).addBox(-1.1904F, -0.395F, 0.0F, 2.492F, 1.1852F, 0.0F, N), PartPose.offsetAndRotation(12.7333F, -36.7667F, -9.3333F, 1.5089F, -0.6972F, -2.3932F));
        body_detail.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(193, 205).addBox(-2.5892F, -0.7873F, 0.0F, 4.981F, 1.181F, 0.0F, N), PartPose.offsetAndRotation(11.2667F, -37.3F, -9.3333F, -0.9279F, 0.327F, 0.3687F));
        body_detail.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(212, 207).addBox(-1.3015F, -0.395F, 0.0F, 2.492F, 1.1852F, 0.0F, N), PartPose.offsetAndRotation(-12.7333F, -36.7667F, -9.3333F, 1.5089F, 0.6972F, 2.3932F));
        body_detail.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(203, 205).addBox(-2.3917F, -0.7873F, 0.0F, 4.981F, 1.181F, 0.0F, N), PartPose.offsetAndRotation(-11.2667F, -37.3F, -9.3333F, -0.9279F, -0.327F, -0.3687F));
        body_detail.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(217, 207).addBox(-1.3015F, -0.395F, 0.0F, 2.492F, 1.1852F, 0.0F, N), PartPose.offsetAndRotation(12.7333F, -36.7667F, 9.5333F, -1.6327F, -0.6972F, 0.7484F));
        body_detail.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(213, 205).addBox(-2.3918F, -0.7873F, 0.0F, 4.981F, 1.181F, 0.0F, N), PartPose.offsetAndRotation(11.2667F, -37.3F, 9.5333F, 2.2137F, 0.327F, -2.7729F));
        body_detail.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(222, 207).addBox(-1.1905F, -0.395F, 0.0F, 2.492F, 1.1852F, 0.0F, N), PartPose.offsetAndRotation(-12.7333F, -36.7667F, 9.5333F, -1.6327F, 0.6972F, -0.7484F));
        body_detail.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(223, 205).addBox(-2.5892F, -0.7873F, 0.0F, 4.981F, 1.181F, 0.0F, N), PartPose.offsetAndRotation(-11.2667F, -37.3F, 9.5333F, 2.2137F, -0.327F, 2.7729F));
        PartDefinition hood = body.addOrReplaceChild("hood", CubeListBuilder.create(), PartPose.offset(0.0F, -24.3752F, -14.999F));
        hood.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(223, 179).addBox(-7.6322F, -1.043F, 0.0F, 15.2266F, 2.1082F, 0.0F, N), PartPose.offsetAndRotation(-7.55F, 2.0502F, -18.101F, -1.0411F, -0.0013F, -0.057F));
        hood.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(147, 182).addBox(-7.5944F, -1.043F, 0.0F, 15.2266F, 2.1082F, 0.0F, N), PartPose.offsetAndRotation(7.55F, 2.0502F, -18.101F, -1.0411F, 0.0013F, 0.057F));
        hood.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(219, 97).addBox(-7.748F, -4.1112F, 0.0F, 15.439F, 8.2292F, 0.0F, N), PartPose.offsetAndRotation(-7.65F, 1.2252F, -13.101F, -1.4971F, -0.0004F, -0.0653F));
        hood.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(85, 106).addBox(-7.691F, -4.1112F, 0.0F, 15.439F, 8.2292F, 0.0F, N), PartPose.offsetAndRotation(7.65F, 1.2252F, -13.101F, -1.4971F, 0.0004F, 0.0653F));
        hood.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(102, 87).addBox(-7.7332F, -4.5034F, 0.0F, 15.4701F, 9.0087F, 0.0F, N), PartPose.offsetAndRotation(-7.7F, 0.7502F, -4.501F, -1.532F, -0.0001F, -0.0745F));
        hood.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(133, 87).addBox(-7.7369F, -4.5034F, 0.0F, 15.4701F, 9.0087F, 0.0F, N), PartPose.offsetAndRotation(7.7F, 0.7502F, -4.501F, -1.532F, 0.0001F, 0.0745F));
        hood.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(213, 115).addBox(-2.4F, -3.4F, -0.6F, 4.8F, 6.8F, 1.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.4F, 0.4752F, -8.001F, -1.5359F, 0.0F, 0.0F));
        hood.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(226, 115).addBox(-2.4F, -3.4F, -0.6F, 4.8F, 6.8F, 1.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.4F, 0.4752F, -8.001F, -1.5359F, 0.0F, 0.0F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(0, 20).addBox(0.0F, -23.2F, 11.2F, 14.6F, 14.2F, 0.5F, NSEDU)
            .texOffs(221, 32).addBox(-14.6F, -23.2F, 11.2F, 14.6F, 14.2F, 0.5F, NSWDU)
            .texOffs(0, 183).addBox(-6.6F, -9.7F, -30.5F, 13.2F, 1.5F, 1.0F, NSU)
            .texOffs(29, 185).addBox(-6.6F, -9.7F, -15.0F, 13.2F, 1.5F, 1.0F, NSDU)
            .texOffs(58, 185).addBox(-6.6F, -9.7F, 0.5F, 13.2F, 1.5F, 1.0F, NSU)
            .texOffs(87, 185).addBox(-6.6F, -9.7F, 16.0F, 13.2F, 1.5F, 1.0F, NSU)
            .texOffs(116, 185).addBox(-6.6F, -9.7F, 31.5F, 13.2F, 1.5F, 1.0F, NSU)
            .texOffs(10, 76).addBox(0.0F, -21.2F, -34.7F, 10.4F, 9.0F, 1.1F, NSEDU)
            .texOffs(33, 76).addBox(-10.4F, -21.2F, -34.7F, 10.4F, 9.0F, 1.1F, NSWDU)
            .texOffs(199, 185).addBox(0.0F, -15.4F, -34.95F, 9.6F, 2.5F, 0.45F, NEDU)
            .texOffs(220, 185).addBox(-9.6F, -15.4F, -34.95F, 9.6F, 2.5F, 0.45F, NWDU)
            .texOffs(0, 186).addBox(0.0F, -18.0F, -34.95F, 9.6F, 2.1F, 0.45F, NEDU)
            .texOffs(21, 188).addBox(-9.6F, -18.0F, -34.95F, 9.6F, 2.1F, 0.45F, NWDU)
            .texOffs(42, 188).addBox(0.0F, -20.6F, -34.95F, 9.6F, 2.1F, 0.45F, NEDU)
            .texOffs(63, 188).addBox(-9.6F, -20.6F, -34.95F, 9.6F, 2.1F, 0.45F, NWDU)
            .texOffs(112, 167).addBox(-3.2F, -18.4F, -35.4F, 6.4F, 2.9F, 0.8F, NWEDU)
            .texOffs(122, 76).addBox(10.6F, -21.2F, -34.5F, 4.8F, 9.2F, 0.9F, CubeDeformation.NONE)
            .texOffs(177, 188).addBox(10.9F, -14.0F, -34.7F, 4.2F, 1.7F, 0.5F, NWEDU)
            .texOffs(10, 87).addBox(-15.4F, -21.2F, -34.5F, 4.8F, 9.2F, 0.9F, CubeDeformation.NONE)
            .texOffs(197, 188).addBox(-15.1F, -14.0F, -34.7F, 4.2F, 1.7F, 0.5F, NWEDU)
            .texOffs(42, 139).addBox(0.0F, -11.6F, -36.2F, 13.8F, 3.8F, 1.4F, NSEDU)
            .texOffs(73, 139).addBox(-13.8F, -11.6F, -36.2F, 13.8F, 3.8F, 1.4F, NSWDU)
            .texOffs(64, 145).addBox(0.0F, -7.8F, -35.0F, 13.0F, 1.8F, 3.0F, NSEDU)
            .texOffs(96, 145).addBox(-13.0F, -7.8F, -35.0F, 13.0F, 1.8F, 3.0F, NSWDU)
            .texOffs(36, 155).addBox(-3.4F, -9.3F, -36.4F, 6.8F, 3.8F, 0.3F, NSWEU)
            .texOffs(198, 167).addBox(-3.0F, -8.9F, -36.6F, 6.0F, 3.0F, 0.4F, NWEDU)
            .texOffs(117, 139).addBox(11.3F, -16.0F, 13.2F, 3.6F, 2.6F, 2.4F, W)
            .texOffs(236, 143).addBox(11.3F, -16.0F, 28.4F, 3.6F, 2.6F, 2.4F, SWD)
            .texOffs(130, 144).addBox(-14.9F, -16.0F, 13.2F, 3.6F, 2.6F, 2.4F, ED)
            .texOffs(143, 144).addBox(-14.9F, -16.0F, 28.4F, 3.6F, 2.6F, 2.4F, SED)
            .texOffs(204, 106).addBox(5.0F, -21.7F, 12.5F, 9.9F, 8.3F, 0.6F, NSU)
            .texOffs(182, 106).addBox(-5.0F, -21.7F, 12.5F, 10.0F, 8.3F, 0.6F, NSU)
            .texOffs(225, 106).addBox(-14.9F, -21.7F, 12.5F, 9.9F, 8.3F, 0.6F, NSU)
            .texOffs(0, 107).addBox(5.0F, -21.6F, 32.8F, 9.7F, 8.4F, 0.5F, NE)
            .texOffs(21, 107).addBox(-5.0F, -21.6F, 32.8F, 10.0F, 8.4F, 0.5F, N)
            .texOffs(42, 107).addBox(-14.7F, -21.6F, 32.8F, 9.7F, 8.4F, 0.5F, NSW)
            .texOffs(22, 87).addBox(0.0F, -23.4F, 13.2F, 15.2F, 4.8F, 4.4F, NSE)
            .texOffs(62, 87).addBox(-15.2F, -23.4F, 13.2F, 15.2F, 4.8F, 4.4F, NSW)
            .texOffs(194, 138).addBox(0.0F, -24.2F, 13.0F, 15.6F, 0.8F, 4.9F, NSEDU)
            .texOffs(0, 139).addBox(-15.6F, -24.2F, 13.0F, 15.6F, 0.8F, 4.9F, NSWDU)
            .texOffs(69, 191).addBox(8.1F, -23.8F, 17.5F, 1.8F, 2.0F, 0.6F, SWED)
            .texOffs(74, 191).addBox(-9.9F, -23.8F, 17.5F, 1.8F, 2.0F, 0.6F, SWED)
            .texOffs(0, 88).addBox(-16.2F, -20.7F, 33.6F, 2.5F, 9.0F, 0.58F, CubeDeformation.NONE)
            .texOffs(22, 97).addBox(13.7F, -20.7F, 33.6F, 2.5F, 9.0F, 0.58F, CubeDeformation.NONE)
            .texOffs(174, 149).addBox(5.2F, -11.0F, 34.2F, 10.8F, 3.0F, 1.8F, CubeDeformation.NONE)
            .texOffs(200, 149).addBox(-16.0F, -11.0F, 34.2F, 10.8F, 3.0F, 1.8F, CubeDeformation.NONE)
            .texOffs(226, 149).addBox(-5.2F, -9.4F, 34.2F, 10.4F, 2.6F, 2.0F, CubeDeformation.NONE)
            .texOffs(127, 167).addBox(-3.4F, -12.6F, 34.9F, 6.8F, 3.4F, 0.3F, NSWED)
            .texOffs(211, 167).addBox(-3.0F, -12.2F, 35.0F, 6.0F, 2.6F, 0.4F, SWED)
            .texOffs(246, 106).addBox(17.4F, -29.8F, -12.8F, 3.0F, 6.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(250, 175).addBox(17.7F, -29.4F, -11.45F, 2.4F, 3.2F, 0.15F, SE)
            .texOffs(151, 207).addBox(17.7F, -25.8F, -11.45F, 2.4F, 1.6F, 0.15F, SE)
            .texOffs(246, 114).addBox(-20.4F, -29.8F, -12.8F, 3.0F, 6.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(60, 176).addBox(-20.1F, -29.4F, -11.45F, 2.4F, 3.2F, 0.15F, SE)
            .texOffs(157, 207).addBox(-20.1F, -25.8F, -11.45F, 2.4F, 1.6F, 0.15F, SE)
            .texOffs(143, 61).addBox(-13.8F, -23.4F, -15.2F, 27.6F, 12.4F, 0.6F, NSEU)
            .texOffs(130, 132).addBox(-13.8F, -25.0F, -16.4F, 27.6F, 1.2F, 4.4F, CubeDeformation.NONE)
            .texOffs(174, 144).addBox(-13.8F, -23.8F, -15.2F, 27.6F, 2.2F, 2.8F, NSWE)
            .texOffs(189, 159).addBox(-13.8F, -21.6F, -15.2F, 27.6F, 1.6F, 2.0F, NSWU)
            .texOffs(18, 155).addBox(4.0F, -26.0F, -14.4F, 6.0F, 1.6F, 2.7F, NSWED)
            .texOffs(85, 97).addBox(-12.3F, -13.6F, 0.3F, 24.6F, 2.2F, 5.9F, NSE), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(109, 19).addBox(-14.7333F, -9.1671F, 0.0F, 27.9F, 14.2562F, 0.0F, N), PartPose.offsetAndRotation(14.1231F, -27.1669F, -1.4667F, -0.1482F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(165, 32).addBox(-13.1667F, -9.1671F, 0.0F, 27.9F, 14.2562F, 0.0F, N), PartPose.offsetAndRotation(-14.1231F, -27.1669F, -1.4667F, -0.1482F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(168, 86).addBox(-4.72F, -5.5002F, 0.0F, 10.4F, 10.7174F, 0.0F, N), PartPose.offsetAndRotation(14.0231F, -29.5305F, -8.28F, -0.1482F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(189, 86).addBox(-5.68F, -5.5002F, 0.0F, 10.4F, 10.7174F, 0.0F, N), PartPose.offsetAndRotation(-14.0231F, -29.5305F, -8.28F, -0.1482F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(210, 86).addBox(-5.1F, -5.3587F, 0.0F, 10.2F, 10.7174F, 0.0F, N), PartPose.offsetAndRotation(14.0022F, -29.6705F, 4.1F, -0.1482F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(231, 86).addBox(-5.1F, -5.3587F, 0.0F, 10.2F, 10.7174F, 0.0F, N), PartPose.offsetAndRotation(-14.0022F, -29.6705F, 4.1F, -0.1482F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(51, 19).addBox(-14.3701F, -7.1633F, 0.0F, 28.7403F, 14.3265F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -29.7014F, -13.1903F, -0.4168F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(143, 47).addBox(-14.3701F, -6.573F, 0.0F, 28.7403F, 13.1461F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -29.74F, 11.0304F, 3.0578F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-12.7F, -9.8F, 0.0F, 25.4F, 19.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -36.05F, 0.1F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(0, 49).addBox(-13.9701F, -6.573F, 0.0F, 27.9403F, 13.1461F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -29.6998F, 10.5521F, 3.0578F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(246, 167).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSWDU), PartPose.offsetAndRotation(16.5F, -8.0F, -24.0F, 1.5708F, 0.0403F, -1.5708F));
        trim.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(11, 168).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(16.5F, -8.0F, -24.0F, 1.5708F, -0.2282F, -1.5708F));
        trim.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(21, 168).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(16.5F, -8.0F, -24.0F, 1.5708F, -0.4967F, -1.5708F));
        trim.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(31, 168).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(16.5F, -8.0F, -24.0F, 1.5708F, -0.7653F, -1.5708F));
        trim.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(41, 168).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(16.5F, -8.0F, -24.0F, 1.5708F, -1.0338F, -1.5708F));
        trim.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(51, 168).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(16.5F, -8.0F, -24.0F, 1.5708F, -1.3023F, -1.5708F));
        trim.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(61, 168).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(16.5F, -8.0F, -24.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(71, 168).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(16.5F, -8.0F, -24.0F, -1.5708F, -1.3023F, 1.5708F));
        trim.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(81, 168).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(16.5F, -8.0F, -24.0F, -1.5708F, -1.0338F, 1.5708F));
        trim.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(91, 168).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(16.5F, -8.0F, -24.0F, -1.5708F, -0.7653F, 1.5708F));
        trim.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(101, 168).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(16.5F, -8.0F, -24.0F, -1.5708F, -0.4967F, 1.5708F));
        trim.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(111, 171).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(16.5F, -8.0F, -24.0F, -1.5708F, -0.2282F, 1.5708F));
        trim.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(121, 171).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSEDU), PartPose.offsetAndRotation(16.5F, -8.0F, -24.0F, -1.5708F, 0.0403F, 1.5708F));
        trim.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(131, 171).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSWDU), PartPose.offsetAndRotation(-16.5F, -8.0F, -24.0F, 1.5708F, 0.0403F, -1.5708F));
        trim.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(141, 171).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(-16.5F, -8.0F, -24.0F, 1.5708F, -0.2282F, -1.5708F));
        trim.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(151, 171).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(-16.5F, -8.0F, -24.0F, 1.5708F, -0.4967F, -1.5708F));
        trim.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(161, 171).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(-16.5F, -8.0F, -24.0F, 1.5708F, -0.7653F, -1.5708F));
        trim.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(171, 171).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(-16.5F, -8.0F, -24.0F, 1.5708F, -1.0338F, -1.5708F));
        trim.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(181, 171).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(-16.5F, -8.0F, -24.0F, 1.5708F, -1.3023F, -1.5708F));
        trim.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(191, 171).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(-16.5F, -8.0F, -24.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(201, 171).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(-16.5F, -8.0F, -24.0F, -1.5708F, -1.3023F, 1.5708F));
        trim.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(211, 171).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(-16.5F, -8.0F, -24.0F, -1.5708F, -1.0338F, 1.5708F));
        trim.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(221, 171).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(-16.5F, -8.0F, -24.0F, -1.5708F, -0.7653F, 1.5708F));
        trim.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(231, 171).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(-16.5F, -8.0F, -24.0F, -1.5708F, -0.4967F, 1.5708F));
        trim.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(241, 171).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(-16.5F, -8.0F, -24.0F, -1.5708F, -0.2282F, 1.5708F));
        trim.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(0, 172).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSEDU), PartPose.offsetAndRotation(-16.5F, -8.0F, -24.0F, -1.5708F, 0.0403F, 1.5708F));
        trim.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSWD), PartPose.offsetAndRotation(13.6F, -8.0F, -24.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSD), PartPose.offsetAndRotation(13.6F, -8.0F, -24.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSD), PartPose.offsetAndRotation(13.6F, -8.0F, -24.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSD), PartPose.offsetAndRotation(13.6F, -8.0F, -24.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSD), PartPose.offsetAndRotation(13.6F, -8.0F, -24.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSD), PartPose.offsetAndRotation(13.6F, -8.0F, -24.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSD), PartPose.offsetAndRotation(13.6F, -8.0F, -24.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSED), PartPose.offsetAndRotation(13.6F, -8.0F, -24.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(51, 0).addBox(-9.5F, -9.5F, 0.0F, 19.0F, 19.0F, 0.0F, N), PartPose.offsetAndRotation(11.0F, -8.0F, -24.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSWU), PartPose.offsetAndRotation(-13.6F, -8.0F, -24.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSU), PartPose.offsetAndRotation(-13.6F, -8.0F, -24.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSU), PartPose.offsetAndRotation(-13.6F, -8.0F, -24.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSU), PartPose.offsetAndRotation(-13.6F, -8.0F, -24.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSU), PartPose.offsetAndRotation(-13.6F, -8.0F, -24.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSU), PartPose.offsetAndRotation(-13.6F, -8.0F, -24.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSU), PartPose.offsetAndRotation(-13.6F, -8.0F, -24.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSEU), PartPose.offsetAndRotation(-13.6F, -8.0F, -24.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(89, 0).addBox(-9.5F, -9.5F, 0.0F, 19.0F, 19.0F, 0.0F, N), PartPose.offsetAndRotation(-11.0F, -8.0F, -24.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(148, 74).addBox(8.2F, 18.0F, -9.6F, 1.6F, 12.0F, 0.4F, SWEDU)
            .texOffs(65, 97).addBox(8.2F, 19.4F, -10.1F, 1.6F, 9.2F, 0.4F, SWEDU)
            .texOffs(250, 130).addBox(8.2F, 20.8F, -10.6F, 1.6F, 6.4F, 0.4F, SWEDU)
            .texOffs(153, 74).addBox(-9.8F, 18.0F, -9.6F, 1.6F, 12.0F, 0.4F, CubeDeformation.NONE)
            .texOffs(70, 97).addBox(-9.8F, 19.4F, -10.1F, 1.6F, 9.2F, 0.4F, SWEDU)
            .texOffs(115, 132).addBox(-9.8F, 20.8F, -10.6F, 1.6F, 6.4F, 0.4F, EDU)
            .texOffs(158, 74).addBox(8.2F, -28.0F, -9.6F, 1.6F, 12.0F, 0.4F, SWEDU)
            .texOffs(75, 97).addBox(8.2F, -26.6F, -10.1F, 1.6F, 9.2F, 0.4F, SWEDU)
            .texOffs(120, 132).addBox(8.2F, -25.2F, -10.6F, 1.6F, 6.4F, 0.4F, SWEDU)
            .texOffs(163, 74).addBox(-9.8F, -28.0F, -9.6F, 1.6F, 12.0F, 0.4F, SWEDU)
            .texOffs(80, 97).addBox(-9.8F, -26.6F, -10.1F, 1.6F, 9.2F, 0.4F, WEDU)
            .texOffs(125, 132).addBox(-9.8F, -25.2F, -10.6F, 1.6F, 6.4F, 0.4F, WEDU)
            .texOffs(239, 188).addBox(8.1F, 7.2F, -38.2F, 2.2F, 2.2F, 0.8F, CubeDeformation.NONE)
            .texOffs(245, 188).addBox(3.5F, 7.2F, -38.2F, 2.2F, 2.2F, 0.8F, CubeDeformation.NONE)
            .texOffs(0, 189).addBox(-1.1F, 7.2F, -38.2F, 2.2F, 2.2F, 0.8F, CubeDeformation.NONE)
            .texOffs(6, 189).addBox(-5.7F, 7.2F, -38.2F, 2.2F, 2.2F, 0.8F, CubeDeformation.NONE)
            .texOffs(12, 189).addBox(-10.3F, 7.2F, -38.2F, 2.2F, 2.2F, 0.8F, CubeDeformation.NONE)
            .texOffs(115, 155).addBox(-1.6F, -9.4F, -38.9F, 3.2F, 3.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(168, 74).addBox(5.0F, -23.0F, -13.4F, 9.9F, 10.4F, 0.8F, NSEU)
            .texOffs(56, 76).addBox(5.0F, -33.2F, -13.4F, 9.9F, 10.2F, 0.8F, NSE)
            .texOffs(190, 74).addBox(-5.0F, -23.0F, -13.4F, 10.0F, 10.4F, 0.8F, NSU)
            .texOffs(78, 76).addBox(-5.0F, -33.2F, -13.4F, 10.0F, 10.2F, 0.8F, NS)
            .texOffs(212, 74).addBox(-14.9F, -23.0F, -13.4F, 9.9F, 10.4F, 0.8F, NSWU)
            .texOffs(100, 76).addBox(-14.9F, -33.2F, -13.4F, 9.9F, 10.2F, 0.8F, NSW)
            .texOffs(166, 144).addBox(-1.1F, -37.4F, -6.8F, 2.2F, 4.4F, 1.4F, CubeDeformation.NONE)
            .texOffs(246, 47).addBox(14.9F, 0.75F, -6.6F, 3.0F, 11.65F, 1.0F, NSWEU)
            .texOffs(246, 60).addBox(14.9F, -11.0F, -6.6F, 3.0F, 11.75F, 1.0F, NSWED)
            .texOffs(246, 73).addBox(-17.9F, 0.75F, -6.6F, 3.0F, 11.65F, 1.0F, NSWEU)
            .texOffs(140, 74).addBox(-17.9F, -11.0F, -6.6F, 3.0F, 11.75F, 1.0F, NSWED)
            .texOffs(201, 47).addBox(0.0F, 1.75F, -11.0F, 13.8F, 12.85F, 0.6F, NSEU)
            .texOffs(56, 49).addBox(0.0F, -11.0F, -11.0F, 13.8F, 12.75F, 0.6F, NSE)
            .texOffs(85, 49).addBox(-13.8F, 1.75F, -11.0F, 13.8F, 12.85F, 0.6F, NSWU)
            .texOffs(114, 49).addBox(-13.8F, -11.0F, -11.0F, 13.8F, 12.75F, 0.6F, NS)
            .texOffs(230, 47).addBox(-1.9F, 1.0F, -14.2F, 3.8F, 10.6F, 3.2F, NWED)
            .texOffs(240, 130).addBox(-1.7F, 1.0F, -15.5F, 3.4F, 5.5F, 1.3F, NWEDU)
            .texOffs(79, 191).addBox(-0.9F, 6.6F, -14.5F, 1.8F, 2.0F, 0.4F, NWEU)
            .texOffs(182, 124).addBox(3.6F, 6.3F, -13.4F, 6.8F, 5.2F, 2.0F, WEDU)
            .texOffs(200, 124).addBox(-10.4F, 6.3F, -13.4F, 6.8F, 5.2F, 2.0F, ED)
            .texOffs(63, 107).addBox(4.32F, -6.2F, -15.0F, 8.16F, 6.7F, 1.6F, NWEU)
            .texOffs(83, 115).addBox(-4.08F, -6.2F, -15.0F, 8.16F, 6.7F, 1.6F, NWEU)
            .texOffs(103, 115).addBox(-12.48F, -6.2F, -15.0F, 8.16F, 6.7F, 1.6F, NWEU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(10, 172).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSWDU), PartPose.offsetAndRotation(16.5F, -8.0F, 22.0F, 1.5708F, 0.0403F, -1.5708F));
        trim.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(20, 172).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(16.5F, -8.0F, 22.0F, 1.5708F, -0.2282F, -1.5708F));
        trim.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(30, 172).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(16.5F, -8.0F, 22.0F, 1.5708F, -0.4967F, -1.5708F));
        trim.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(40, 172).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(16.5F, -8.0F, 22.0F, 1.5708F, -0.7653F, -1.5708F));
        trim.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(50, 172).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NDU), PartPose.offsetAndRotation(16.5F, -8.0F, 22.0F, 1.5708F, -1.0338F, -1.5708F));
        trim.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(60, 172).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NDU), PartPose.offsetAndRotation(16.5F, -8.0F, 22.0F, 1.5708F, -1.3023F, -1.5708F));
        trim.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(70, 172).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NDU), PartPose.offsetAndRotation(16.5F, -8.0F, 22.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NDU), PartPose.offsetAndRotation(16.5F, -8.0F, 22.0F, -1.5708F, -1.3023F, 1.5708F));
        trim.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(90, 172).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NDU), PartPose.offsetAndRotation(16.5F, -8.0F, 22.0F, -1.5708F, -1.0338F, 1.5708F));
        trim.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(100, 172).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(16.5F, -8.0F, 22.0F, -1.5708F, -0.7653F, 1.5708F));
        trim.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(110, 175).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(16.5F, -8.0F, 22.0F, -1.5708F, -0.4967F, 1.5708F));
        trim.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(120, 175).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(16.5F, -8.0F, 22.0F, -1.5708F, -0.2282F, 1.5708F));
        trim.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(130, 175).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSEDU), PartPose.offsetAndRotation(16.5F, -8.0F, 22.0F, -1.5708F, 0.0403F, 1.5708F));
        trim.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(140, 175).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSWDU), PartPose.offsetAndRotation(-16.5F, -8.0F, 22.0F, 1.5708F, 0.0403F, -1.5708F));
        trim.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(150, 175).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(-16.5F, -8.0F, 22.0F, 1.5708F, -0.2282F, -1.5708F));
        trim.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(160, 175).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(-16.5F, -8.0F, 22.0F, 1.5708F, -0.4967F, -1.5708F));
        trim.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(170, 175).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(-16.5F, -8.0F, 22.0F, 1.5708F, -0.7653F, -1.5708F));
        trim.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(180, 175).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, SDU), PartPose.offsetAndRotation(-16.5F, -8.0F, 22.0F, 1.5708F, -1.0338F, -1.5708F));
        trim.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(190, 175).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, SDU), PartPose.offsetAndRotation(-16.5F, -8.0F, 22.0F, 1.5708F, -1.3023F, -1.5708F));
        trim.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(200, 175).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, SDU), PartPose.offsetAndRotation(-16.5F, -8.0F, 22.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(210, 175).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, SDU), PartPose.offsetAndRotation(-16.5F, -8.0F, 22.0F, -1.5708F, -1.3023F, 1.5708F));
        trim.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(220, 175).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, SDU), PartPose.offsetAndRotation(-16.5F, -8.0F, 22.0F, -1.5708F, -1.0338F, 1.5708F));
        trim.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(230, 175).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(-16.5F, -8.0F, 22.0F, -1.5708F, -0.7653F, 1.5708F));
        trim.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(240, 175).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(-16.5F, -8.0F, 22.0F, -1.5708F, -0.4967F, 1.5708F));
        trim.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(0, 176).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSDU), PartPose.offsetAndRotation(-16.5F, -8.0F, 22.0F, -1.5708F, -0.2282F, 1.5708F));
        trim.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(10, 176).addBox(-1.4182F, -10.5F, -0.9F, 2.8364F, 1.25F, 1.8F, NSEDU), PartPose.offsetAndRotation(-16.5F, -8.0F, 22.0F, -1.5708F, 0.0403F, 1.5708F));
        trim.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSWD), PartPose.offsetAndRotation(13.6F, -8.0F, 22.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSD), PartPose.offsetAndRotation(13.6F, -8.0F, 22.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, D), PartPose.offsetAndRotation(13.6F, -8.0F, 22.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, ND), PartPose.offsetAndRotation(13.6F, -8.0F, 22.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, ND), PartPose.offsetAndRotation(13.6F, -8.0F, 22.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, D), PartPose.offsetAndRotation(13.6F, -8.0F, 22.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSD), PartPose.offsetAndRotation(13.6F, -8.0F, 22.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSED), PartPose.offsetAndRotation(13.6F, -8.0F, 22.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(127, 0).addBox(-9.5F, -9.5F, 0.0F, 19.0F, 19.0F, 0.0F, N), PartPose.offsetAndRotation(11.0F, -8.0F, 22.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSWU), PartPose.offsetAndRotation(-13.6F, -8.0F, 22.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSU), PartPose.offsetAndRotation(-13.6F, -8.0F, 22.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSU), PartPose.offsetAndRotation(-13.6F, -8.0F, 22.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSU), PartPose.offsetAndRotation(-13.6F, -8.0F, 22.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSU), PartPose.offsetAndRotation(-13.6F, -8.0F, 22.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSU), PartPose.offsetAndRotation(-13.6F, -8.0F, 22.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSU), PartPose.offsetAndRotation(-13.6F, -8.0F, 22.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(156, 144).addBox(-2.1504F, -2.6F, -9.7F, 4.3009F, 5.2F, 0.2F, NSEU), PartPose.offsetAndRotation(-13.6F, -8.0F, 22.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(165, 0).addBox(-9.5F, -9.5F, 0.0F, 19.0F, 19.0F, 0.0F, N), PartPose.offsetAndRotation(-11.0F, -8.0F, 22.0F, 0.0F, 1.5708F, 0.0F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim = root.getChild("trim");
        trim.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(0, 160).addBox(-31.0F, -10.0F, -7.3F, 12.75F, 2.0F, 1.4F, NSWDU)
            .texOffs(29, 160).addBox(-18.25F, -10.0F, -7.3F, 12.75F, 2.0F, 1.4F, NSU)
            .texOffs(58, 160).addBox(-5.5F, -10.0F, -7.3F, 13.0F, 2.0F, 1.4F, NSU)
            .texOffs(87, 160).addBox(7.5F, -10.0F, -7.3F, 12.75F, 2.0F, 1.4F, NSDU)
            .texOffs(116, 163).addBox(20.25F, -10.0F, -7.3F, 12.75F, 2.0F, 1.4F, NSEU)
            .texOffs(145, 163).addBox(-31.0F, -10.0F, 5.9F, 12.75F, 2.0F, 1.4F, NSWU)
            .texOffs(174, 163).addBox(-18.25F, -10.0F, 5.9F, 12.75F, 2.0F, 1.4F, NSDU)
            .texOffs(203, 163).addBox(-5.5F, -10.0F, 5.9F, 13.0F, 2.0F, 1.4F, NSU)
            .texOffs(0, 164).addBox(7.5F, -10.0F, 5.9F, 12.75F, 2.0F, 1.4F, NSDU)
            .texOffs(29, 164).addBox(20.25F, -10.0F, 5.9F, 12.75F, 2.0F, 1.4F, NSEU)
            .texOffs(0, 98).addBox(12.6F, -21.6F, -15.3F, 10.4F, 8.2F, 0.4F, NSWU)
            .texOffs(116, 106).addBox(23.0F, -21.6F, -15.3F, 10.2F, 8.2F, 0.4F, NSEU)
            .texOffs(0, 116).addBox(14.4F, -17.6F, -14.9F, 15.2F, 4.2F, 3.6F, SED)
            .texOffs(138, 106).addBox(12.6F, -21.6F, 14.9F, 10.4F, 8.2F, 0.4F, NSWU)
            .texOffs(160, 106).addBox(23.0F, -21.6F, 14.9F, 10.2F, 8.2F, 0.4F, NSEU)
            .texOffs(38, 116).addBox(14.4F, -17.6F, 11.3F, 15.2F, 4.2F, 3.6F, NED)
            .texOffs(207, 188).addBox(32.8F, -7.35F, -13.35F, 3.0F, 1.5F, 1.5F, WE)
            .texOffs(216, 188).addBox(32.8F, -7.35F, 11.85F, 3.0F, 1.5F, 1.5F, WE)
            .texOffs(142, 167).addBox(-12.2F, -15.55F, -10.7F, 5.9F, 2.35F, 1.0F, NSED)
            .texOffs(156, 167).addBox(-12.2F, -15.55F, -4.3F, 5.9F, 2.35F, 1.0F, NSED)
            .texOffs(170, 167).addBox(-12.2F, -15.55F, 3.3F, 5.9F, 2.35F, 1.0F, NSED)
            .texOffs(184, 167).addBox(-12.2F, -15.55F, 9.7F, 5.9F, 2.35F, 1.0F, NSD)
            .texOffs(200, 61).addBox(-13.4F, -23.8F, 13.7F, 11.0F, 12.2F, 0.5F, NSEDU)
            .texOffs(223, 61).addBox(-13.4F, -23.8F, -14.2F, 11.0F, 12.2F, 0.5F, NSEDU)
            .texOffs(30, 191).addBox(-12.2F, -14.8F, 13.5F, 2.4F, 2.4F, 0.3F, NED)
            .texOffs(36, 191).addBox(-12.2F, -14.8F, -13.8F, 2.4F, 2.4F, 0.3F, SED)
            .texOffs(0, 63).addBox(-1.0F, -23.8F, 13.7F, 11.0F, 12.2F, 0.5F, CubeDeformation.NONE)
            .texOffs(23, 63).addBox(-1.0F, -23.8F, -14.2F, 11.0F, 12.2F, 0.5F, CubeDeformation.NONE)
            .texOffs(42, 191).addBox(0.2F, -14.8F, 13.5F, 2.4F, 2.4F, 0.3F, NWED)
            .texOffs(48, 191).addBox(0.2F, -14.8F, -13.8F, 2.4F, 2.4F, 0.3F, SWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(85, 155).addBox(-1.8F, -1.9F, -0.5F, 3.6F, 3.8F, 1.0F, NSEDU), PartPose.offsetAndRotation(15.2F, -9.7F, -34.9F, 0.0F, -0.2793F, 0.0F));
        trim.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(105, 155).addBox(-1.8F, -1.9F, -0.5F, 3.6F, 3.8F, 1.0F, NSWDU), PartPose.offsetAndRotation(-15.2F, -9.7F, -34.9F, 0.0F, 0.2793F, 0.0F));
        trim.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(114, 205).addBox(-2.8F, -0.9513F, 0.0F, 5.6F, 1.9027F, 0.0F, N), PartPose.offsetAndRotation(16.221F, -19.5564F, 29.4F, -0.0538F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(126, 205).addBox(-2.8F, -0.9513F, 0.0F, 5.6F, 1.9027F, 0.0F, N), PartPose.offsetAndRotation(-16.221F, -19.5564F, 29.4F, -0.0538F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(24, 191).addBox(6.0F, -23.6F, -12.95F, 2.0F, 1.6F, 0.75F, SWEU), PartPose.offsetAndRotation(0.0F, -7.4612F, 8.4552F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(177, 115).addBox(-3.6F, -3.35F, -0.7F, 7.2F, 6.7F, 1.4F, NWED), PartPose.offsetAndRotation(7.0F, -14.1F, -9.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(106, 63).addBox(3.5F, -25.5F, -6.7F, 7.0F, 11.1F, 1.4F, NSWED)
            .texOffs(41, 97).addBox(9.7F, -23.5F, -7.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(47, 97).addBox(3.3F, -23.5F, -7.5F, 1.0F, 7.9F, 2.0F, NSWED)
            .texOffs(51, 155).addBox(4.9F, -29.8F, -6.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE)
            .texOffs(123, 63).addBox(-10.5F, -25.5F, -6.7F, 7.0F, 11.1F, 1.4F, NSWED)
            .texOffs(53, 97).addBox(-4.3F, -23.5F, -7.5F, 1.0F, 7.9F, 2.0F, NSWED)
            .texOffs(59, 97).addBox(-10.7F, -23.5F, -7.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(63, 155).addBox(-9.1F, -29.8F, -6.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.9744F, -3.1294F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(195, 115).addBox(-3.6F, -3.35F, -0.7F, 7.2F, 6.7F, 1.4F, NWED), PartPose.offsetAndRotation(-7.0F, -14.1F, -9.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(46, 63).addBox(4.32F, -25.5F, 5.2F, 8.16F, 11.1F, 1.5F, NSWED)
            .texOffs(66, 63).addBox(-4.08F, -25.5F, 5.2F, 8.16F, 11.1F, 1.5F, NSWED)
            .texOffs(86, 63).addBox(-12.48F, -25.5F, 5.2F, 8.16F, 11.1F, 1.5F, NSWED)
            .texOffs(235, 167).addBox(5.1F, -28.1F, 5.3F, 3.8F, 2.6F, 1.2F, NSWED)
            .texOffs(0, 168).addBox(-8.9F, -28.1F, 5.3F, 3.8F, 2.6F, 1.2F, NSWED), PartPose.offsetAndRotation(0.0F, -1.5206F, -2.8672F, -0.2094F, 0.0F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(59, 191).addBox(5.7F, -7.4F, -36.6F, 1.0F, 0.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(252, 207).addBox(5.7F, -6.6F, -36.6F, 1.0F, 0.8F, 0.6F, NSWEU)
            .texOffs(64, 191).addBox(-6.7F, -7.4F, -36.6F, 1.0F, 0.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(20, 208).addBox(-6.7F, -6.6F, -36.6F, 1.0F, 0.8F, 0.6F, NSWEU)
            .texOffs(102, 210).addBox(0.0F, -10.5F, -36.35F, 13.4F, 0.5F, 0.25F, NEDU)
            .texOffs(130, 210).addBox(-13.4F, -10.5F, -36.35F, 13.4F, 0.5F, 0.25F, NWDU)
            .texOffs(170, 197).addBox(-5.8F, -9.4F, -36.4F, 11.6F, 1.2F, 0.3F, NWEDU)
            .texOffs(61, 194).addBox(-14.0F, -23.4F, -16.3F, 28.0F, 0.45F, 1.4F, NSDU)
            .texOffs(112, 191).addBox(14.35F, -20.6F, 29.2F, 0.5F, 1.0F, 1.2F, NSWD)
            .texOffs(120, 191).addBox(-14.85F, -20.6F, 29.2F, 0.5F, 1.0F, 1.2F, NSED)
            .texOffs(111, 199).addBox(5.0F, -22.1F, 12.3F, 9.9F, 0.8F, 1.0F, NEDU)
            .texOffs(133, 199).addBox(-5.0F, -22.1F, 12.3F, 10.0F, 0.8F, 1.0F, NDU)
            .texOffs(155, 199).addBox(-14.9F, -22.1F, 12.3F, 9.9F, 0.8F, 1.0F, NWDU)
            .texOffs(177, 199).addBox(5.0F, -22.1F, 32.7F, 9.7F, 0.7F, 1.15F, NSEDU)
            .texOffs(0, 198).addBox(-5.0F, -22.1F, 32.7F, 10.0F, 0.7F, 1.15F, NSDU)
            .texOffs(199, 199).addBox(-14.7F, -22.1F, 32.7F, 9.7F, 0.7F, 1.15F, NSWDU)
            .texOffs(233, 205).addBox(-2.2F, -19.8F, 33.7F, 4.4F, 1.4F, 0.5F, SWEDU)
            .texOffs(139, 207).addBox(11.8F, -10.0F, 35.9F, 2.4F, 1.0F, 0.3F, SWEDU)
            .texOffs(145, 207).addBox(-14.2F, -10.0F, 35.9F, 2.4F, 1.0F, 0.3F, SWEDU)
            .texOffs(173, 209).addBox(-13.8F, -23.4F, -12.5F, 27.6F, 0.4F, 0.22F, SD)
            .texOffs(163, 207).addBox(11.3F, -23.15F, -12.5F, 2.2F, 1.1F, 0.35F, SWD)
            .texOffs(169, 207).addBox(-13.5F, -23.15F, -12.5F, 2.2F, 1.1F, 0.35F, SWED)
            .texOffs(175, 207).addBox(-4.7F, -23.15F, -12.5F, 2.2F, 1.1F, 0.35F, SWED)
            .texOffs(182, 205).addBox(-9.6F, -21.5F, -13.3F, 5.2F, 1.2F, 0.3F, SWE)
            .texOffs(84, 191).addBox(-13.8F, -18.7F, -11.3F, 0.5F, 0.5F, 1.6F, SED)
            .texOffs(89, 191).addBox(13.3F, -18.7F, -11.3F, 0.5F, 0.5F, 1.6F, NSWD)
            .texOffs(94, 191).addBox(-13.8F, -18.7F, 1.1F, 0.5F, 0.5F, 1.6F, NSED)
            .texOffs(99, 191).addBox(13.3F, -18.7F, 1.1F, 0.5F, 0.5F, 1.6F, NSWD), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(30, 204).addBox(-3.3407F, -0.56F, -0.36F, 6.6815F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.6631F, -31.8068F, -11.2557F, 1.2286F, 0.4324F, 1.4226F));
        trim_detail.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(45, 204).addBox(-3.3407F, -0.56F, -0.36F, 6.6815F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.6631F, -31.8068F, -11.2557F, 1.9129F, 0.4324F, 1.719F));
        trim_detail.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(208, 191).addBox(-7.2297F, -0.42F, -0.3F, 14.4594F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.5991F, -29.6614F, -12.95F, -1.5708F, 0.4127F, 1.4226F));
        trim_detail.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(207, 193).addBox(-7.2297F, -0.42F, -0.3F, 14.4594F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.5991F, -29.6614F, -12.95F, -1.5708F, 0.4127F, 1.719F));
        trim_detail.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(58, 196).addBox(-6.6453F, -0.42F, -0.3F, 13.2907F, 0.84F, 0.6F, NSEDU), PartPose.offsetAndRotation(13.5991F, -29.6614F, 10.8F, -1.5708F, -0.0829F, 1.4226F));
        trim_detail.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(86, 196).addBox(-6.6454F, -0.42F, -0.3F, 13.2907F, 0.84F, 0.6F, NSEDU), PartPose.offsetAndRotation(-13.5991F, -29.6614F, 10.8F, -1.5708F, -0.0829F, 1.719F));
        trim_detail.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(194, 197).addBox(-5.5609F, -0.7F, 0.0F, 11.1218F, 1.4F, 0.0F, N), PartPose.offsetAndRotation(14.3187F, -29.7177F, -1.8F, -1.5708F, 0.0F, 1.4226F));
        trim_detail.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(217, 197).addBox(-5.5609F, -0.7F, 0.0F, 11.1218F, 1.4F, 0.0F, N), PartPose.offsetAndRotation(-14.3187F, -29.7177F, -1.8F, 1.5708F, 0.0F, 1.719F));
        trim_detail.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(120, 195).addBox(-7.2296F, -0.24F, -0.5F, 14.4594F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.9925F, -29.75F, -13.3F, -1.5708F, 0.4127F, 1.4226F));
        trim_detail.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(182, 195).addBox(-7.2297F, -0.24F, -0.5F, 14.4594F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.9925F, -29.75F, -13.3F, -1.5708F, 0.4127F, 1.719F));
        trim_detail.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(0, 196).addBox(-6.6453F, -0.24F, -0.5F, 13.2907F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.9925F, -29.75F, 11.15F, -1.5708F, -0.0829F, 1.4226F));
        trim_detail.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(29, 196).addBox(-6.6454F, -0.24F, -0.5F, 13.2907F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.9925F, -29.75F, 11.15F, -1.5708F, -0.0829F, 1.719F));
        trim_detail.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(0, 210).addBox(-12.5F, -0.22F, -0.22F, 25.0F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(15.1795F, -23.8148F, -1.9F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(51, 210).addBox(-12.5F, -0.22F, -0.22F, 25.0F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.1795F, -23.8148F, -1.9F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(84, 188).addBox(-3.8536F, -0.55F, -0.55F, 7.7071F, 1.1F, 1.1F, SEDU), PartPose.offsetAndRotation(9.8F, -11.3F, -21.6F, -1.5708F, 0.2625F, 1.4631F));
        trim_detail.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(102, 188).addBox(-3.8536F, -0.55F, -0.55F, 7.7071F, 1.1F, 1.1F, NEDU), PartPose.offsetAndRotation(-9.8F, -11.3F, -21.6F, -1.5708F, 0.2625F, 1.6785F));
        trim_detail.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(120, 188).addBox(-3.8536F, -0.55F, -0.55F, 7.7071F, 1.1F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(9.8F, -11.3F, 24.4F, -1.5708F, 0.2625F, 1.4631F));
        trim_detail.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(138, 188).addBox(-3.8536F, -0.55F, -0.55F, 7.7071F, 1.1F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(-9.8F, -11.3F, 24.4F, -1.5708F, 0.2625F, 1.6785F));
        trim_detail.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(79, 179).addBox(-22.0F, -0.55F, -0.55F, 44.0F, 1.1F, 1.1F, NSEDU), PartPose.offsetAndRotation(0.0F, -8.6F, 1.0F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(113, 207).addBox(-33.0F, -18.8F, -16.4F, 2.6F, 1.2F, 0.45F, CubeDeformation.NONE)
            .texOffs(120, 207).addBox(-33.0F, -18.8F, 16.0F, 2.6F, 1.2F, 0.45F, CubeDeformation.NONE)
            .texOffs(237, 207).addBox(-5.9F, -19.15F, -16.17F, 2.4F, 1.1F, 0.08F, NSWEU)
            .texOffs(10, 211).addBox(-6.1F, -19.05F, -16.7F, 3.0F, 0.5F, 0.45F, NWEDU)
            .texOffs(242, 207).addBox(-5.9F, -19.15F, 16.13F, 2.4F, 1.1F, 0.08F, CubeDeformation.NONE)
            .texOffs(17, 211).addBox(-6.1F, -19.05F, 16.25F, 3.0F, 0.5F, 0.45F, SWEDU)
            .texOffs(247, 207).addBox(6.5F, -19.15F, -16.17F, 2.4F, 1.1F, 0.08F, NSWEU)
            .texOffs(24, 211).addBox(6.3F, -19.05F, -16.7F, 3.0F, 0.5F, 0.45F, NWEDU)
            .texOffs(0, 208).addBox(6.5F, -19.15F, 16.13F, 2.4F, 1.1F, 0.08F, CubeDeformation.NONE)
            .texOffs(31, 211).addBox(6.3F, -19.05F, 16.25F, 3.0F, 0.5F, 0.45F, SWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(234, 74).addBox(14.7F, -22.75F, -22.15F, 1.4F, 10.35F, 0.75F, NSWEU)
            .texOffs(239, 74).addBox(14.7F, -33.3F, -22.15F, 1.4F, 10.55F, 0.75F, NSWED)
            .texOffs(0, 76).addBox(-16.1F, -22.75F, -22.15F, 1.4F, 10.35F, 0.75F, NSWEU)
            .texOffs(5, 76).addBox(-16.1F, -33.3F, -22.15F, 1.4F, 10.55F, 0.75F, NSWED)
            .texOffs(239, 115).addBox(-13.8F, 4.9F, -17.0F, 1.2F, 6.6F, 0.8F, NED)
            .texOffs(243, 122).addBox(12.6F, 4.9F, -17.0F, 1.2F, 6.6F, 0.8F, NWD)
            .texOffs(247, 122).addBox(-13.8F, -7.5F, -17.0F, 1.2F, 6.6F, 0.8F, NEDU)
            .texOffs(251, 122).addBox(12.6F, -7.5F, -17.0F, 1.2F, 6.6F, 0.8F, NWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(76, 176).addBox(-0.4142F, -1.8F, -1.0F, 0.8284F, 3.6F, 0.25F, NSDU), PartPose.offsetAndRotation(12.6F, -6.6F, 34.6F, -1.5708F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(76, 176).addBox(-0.4142F, -1.8F, -1.0F, 0.8284F, 3.6F, 0.25F, NSDU), PartPose.offsetAndRotation(12.6F, -6.6F, 34.6F, -1.5708F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(76, 176).addBox(-0.4142F, -1.8F, -1.0F, 0.8284F, 3.6F, 0.25F, NSDU), PartPose.offsetAndRotation(12.6F, -6.6F, 34.6F, -1.5708F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(76, 176).addBox(-0.4142F, -1.8F, -1.0F, 0.8284F, 3.6F, 0.25F, NSDU), PartPose.offsetAndRotation(12.6F, -6.6F, 34.6F, -1.5708F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(76, 176).addBox(-0.4142F, -1.8F, -1.0F, 0.8284F, 3.6F, 0.25F, NSDU), PartPose.offsetAndRotation(12.6F, -6.6F, 34.6F, -1.5708F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(76, 176).addBox(-0.4142F, -1.8F, -1.0F, 0.8284F, 3.6F, 0.25F, NSDU), PartPose.offsetAndRotation(12.6F, -6.6F, 34.6F, -1.5708F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(76, 176).addBox(-0.4142F, -1.8F, -1.0F, 0.8284F, 3.6F, 0.25F, NSDU), PartPose.offsetAndRotation(12.6F, -6.6F, 34.6F, -1.5708F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(76, 176).addBox(-0.4142F, -1.8F, -1.0F, 0.8284F, 3.6F, 0.25F, NSDU), PartPose.offsetAndRotation(12.6F, -6.6F, 34.6F, -1.5708F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(76, 176).addBox(-0.4142F, -1.8F, -1.0F, 0.8284F, 3.6F, 0.25F, NSDU), PartPose.offsetAndRotation(-12.6F, -6.6F, 34.6F, -1.5708F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(76, 176).addBox(-0.4142F, -1.8F, -1.0F, 0.8284F, 3.6F, 0.25F, NSDU), PartPose.offsetAndRotation(-12.6F, -6.6F, 34.6F, -1.5708F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(76, 176).addBox(-0.4142F, -1.8F, -1.0F, 0.8284F, 3.6F, 0.25F, NSDU), PartPose.offsetAndRotation(-12.6F, -6.6F, 34.6F, -1.5708F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(76, 176).addBox(-0.4142F, -1.8F, -1.0F, 0.8284F, 3.6F, 0.25F, NSDU), PartPose.offsetAndRotation(-12.6F, -6.6F, 34.6F, -1.5708F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(76, 176).addBox(-0.4142F, -1.8F, -1.0F, 0.8284F, 3.6F, 0.25F, NSDU), PartPose.offsetAndRotation(-12.6F, -6.6F, 34.6F, -1.5708F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(76, 176).addBox(-0.4142F, -1.8F, -1.0F, 0.8284F, 3.6F, 0.25F, NSDU), PartPose.offsetAndRotation(-12.6F, -6.6F, 34.6F, -1.5708F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(76, 176).addBox(-0.4142F, -1.8F, -1.0F, 0.8284F, 3.6F, 0.25F, NSDU), PartPose.offsetAndRotation(-12.6F, -6.6F, 34.6F, -1.5708F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(76, 176).addBox(-0.4142F, -1.8F, -1.0F, 0.8284F, 3.6F, 0.25F, NSDU), PartPose.offsetAndRotation(-12.6F, -6.6F, 34.6F, -1.5708F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(18, 191).addBox(-0.3728F, -0.9F, -0.9F, 0.7456F, 0.9F, 1.8F, NSD), PartPose.offsetAndRotation(0.0F, -7.6F, 36.8F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(18, 191).addBox(-0.3728F, -0.9F, -0.9F, 0.7456F, 0.9F, 1.8F, ND), PartPose.offsetAndRotation(0.0F, -7.6F, 36.8F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(18, 191).addBox(-0.3728F, -0.9F, -0.9F, 0.7456F, 0.9F, 1.8F, ND), PartPose.offsetAndRotation(0.0F, -7.6F, 36.8F, 1.5708F, 1.1781F, 3.1416F));
        trim_detail.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(18, 191).addBox(-0.3728F, -0.9F, -0.9F, 0.7456F, 0.9F, 1.8F, N), PartPose.offsetAndRotation(0.0F, -7.6F, 36.8F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(18, 191).addBox(-0.3728F, -0.9F, -0.9F, 0.7456F, 0.9F, 1.8F, N), PartPose.offsetAndRotation(0.0F, -7.6F, 36.8F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(18, 191).addBox(-0.3728F, -0.9F, -0.9F, 0.7456F, 0.9F, 1.8F, ND), PartPose.offsetAndRotation(0.0F, -7.6F, 36.8F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(18, 191).addBox(-0.3728F, -0.9F, -0.9F, 0.7456F, 0.9F, 1.8F, ND), PartPose.offsetAndRotation(0.0F, -7.6F, 36.8F, -1.5708F, -1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(18, 191).addBox(-0.3728F, -0.9F, -0.9F, 0.7456F, 0.9F, 1.8F, NSD), PartPose.offsetAndRotation(0.0F, -7.6F, 36.8F, -1.5708F, -0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(138, 205).addBox(-2.3324F, -0.4F, -0.4F, 4.6648F, 0.8F, 0.8F, NSWDU), PartPose.offsetAndRotation(14.0F, -7.4F, -9.0F, 0.0F, 0.0F, 0.5404F));
        trim_detail.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(149, 205).addBox(-2.3324F, -0.4F, -0.4F, 4.6648F, 0.8F, 0.8F, NSWDU), PartPose.offsetAndRotation(14.0F, -7.4F, 7.6F, 0.0F, 0.0F, 0.5404F));
        trim_detail.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(54, 206).addBox(-1.8111F, -0.3F, -0.3F, 3.6222F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(16.4F, -25.0F, -11.8F, -3.1416F, -0.1107F, 3.1416F));
        trim_detail.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(63, 206).addBox(-1.8111F, -0.3F, -0.3F, 3.6222F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(16.4F, -28.6F, -11.8F, -3.1416F, -0.1107F, 3.1416F));
        trim_detail.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(160, 205).addBox(-2.3324F, -0.4F, -0.4F, 4.6648F, 0.8F, 0.8F, NSWDU), PartPose.offsetAndRotation(-14.0F, -7.4F, -9.0F, -3.1416F, 0.0F, 2.6012F));
        trim_detail.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(171, 205).addBox(-2.3324F, -0.4F, -0.4F, 4.6648F, 0.8F, 0.8F, NSWDU), PartPose.offsetAndRotation(-14.0F, -7.4F, 7.6F, -3.1416F, 0.0F, 2.6012F));
        trim_detail.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(72, 206).addBox(-1.8111F, -0.3F, -0.3F, 3.6222F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(-16.4F, -25.0F, -11.8F, 0.0F, -0.1107F, 0.0F));
        trim_detail.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(81, 207).addBox(-1.8111F, -0.3F, -0.3F, 3.6222F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(-16.4F, -28.6F, -11.8F, 0.0F, -0.1107F, 0.0F));
        trim_detail.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(206, 210).addBox(-2.8F, -0.1678F, 0.0F, 5.6F, 0.3355F, 0.0F, N), PartPose.offsetAndRotation(16.0823F, -20.7036F, 29.4F, -0.4636F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(218, 210).addBox(-2.8F, -0.1678F, 0.0F, 5.6F, 0.3355F, 0.0F, N), PartPose.offsetAndRotation(-16.0823F, -20.7036F, 29.4F, -0.4636F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(181, 207).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(7.0F, -22.8F, -12.6F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(181, 207).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(7.0F, -22.8F, -12.6F, -0.2675F, -0.3489F, 2.2465F));
        trim_detail.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(181, 207).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, SU), PartPose.offsetAndRotation(7.0F, -22.8F, -12.6F, -0.4174F, -0.131F, 2.8552F));
        trim_detail.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(181, 207).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(7.0F, -22.8F, -12.6F, -0.4174F, 0.131F, -2.8552F));
        trim_detail.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(181, 207).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(7.0F, -22.8F, -12.6F, -0.2675F, 0.3489F, -2.2465F));
        trim_detail.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(181, 207).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(7.0F, -22.8F, -12.6F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(140, 191).addBox(6.65F, -25.7F, -12.72F, 0.7F, 2.5F, 0.24F, S), PartPose.offsetAndRotation(-15.8F, -34.4691F, -4.1388F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(140, 191).addBox(6.65F, -25.7F, -12.72F, 0.7F, 2.5F, 0.24F, S), PartPose.offsetAndRotation(29.8F, -21.7808F, 1.7778F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(140, 191).addBox(6.65F, -25.7F, -12.72F, 0.7F, 2.5F, 0.24F, SWE), PartPose.offsetAndRotation(14.0F, -48.7888F, -10.8162F, -0.4363F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(243, 205).addBox(-16.6F, -23.3F, -7.5F, 3.7F, 1.0F, 1.0F, SWU), PartPose.offsetAndRotation(0.0F, -7.4612F, 8.4552F, 1.5708F, -1.1345F, -1.5708F));
        trim_detail.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(30, 208).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWD), PartPose.offsetAndRotation(8.6F, -12.4F, -13.85F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(33, 208).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(7.0F, -12.4F, -13.85F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(36, 208).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(5.4F, -12.4F, -13.85F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(142, 191).addBox(-0.2F, -0.8F, -0.2F, 0.4F, 1.6F, 0.4F, SWE), PartPose.offsetAndRotation(0.0F, -15.2F, -7.6F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(5, 208).addBox(-0.55F, -0.5F, -0.5F, 1.1F, 1.0F, 1.0F, NSWED), PartPose.offsetAndRotation(0.0F, -16.3F, -7.7F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(88, 205).addBox(4.3F, -26.2F, -6.5F, 5.4F, 0.7F, 1.1F, NSWED)
            .texOffs(41, 208).addBox(7.9F, -27.5F, -6.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(43, 208).addBox(5.7F, -27.5F, -6.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(254, 0).addBox(10.4F, -26.0F, -5.3F, 0.8F, 9.0F, 0.15F, NSWED)
            .texOffs(101, 205).addBox(-9.7F, -26.2F, -6.5F, 5.4F, 0.7F, 1.1F, NSWED)
            .texOffs(45, 208).addBox(-6.1F, -27.5F, -6.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(47, 208).addBox(-8.3F, -27.5F, -6.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(254, 10).addBox(-11.2F, -26.0F, -5.3F, 0.8F, 9.0F, 0.15F, NSWED), PartPose.offsetAndRotation(0.0F, 0.9744F, -3.1294F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(90, 207).addBox(-2.0F, -0.65F, -0.2F, 4.0F, 1.3F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -34.4F, -11.0F, 0.1396F, 0.0F, 0.0F));
        PartDefinition hood_trim = trim.addOrReplaceChild("hood_trim", CubeListBuilder.create(), PartPose.offset(0.0F, -24.3752F, -14.999F));
        hood_trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(36, 206).addBox(3.4F, 0.0752F, -11.701F, 4.0F, 0.8F, 0.5F, NWEDU)
            .texOffs(45, 206).addBox(-7.4F, 0.0752F, -11.701F, 4.0F, 0.8F, 0.5F, NWEDU), PartPose.ZERO);
        PartDefinition axle_front = trim.addOrReplaceChild("axle_front", CubeListBuilder.create()
            .texOffs(240, 137).addBox(-1.6F, -9.5F, -25.5F, 3.2F, 3.0F, 3.0F, NSWEU)
            .texOffs(99, 207).addBox(8.7F, -9.0F, -24.8F, 1.6F, 0.4F, 1.6F, NSWU)
            .texOffs(99, 207).addBox(-10.3F, -9.0F, -24.8F, 1.6F, 0.4F, 1.6F, NSEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_front.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(99, 207).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NU), PartPose.offsetAndRotation(9.5F, -9.7F, -24.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(99, 207).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NE), PartPose.offsetAndRotation(9.5F, -10.6F, -24.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(99, 207).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(9.5F, -11.5F, -24.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(99, 207).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWU), PartPose.offsetAndRotation(-9.5F, -9.7F, -24.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(99, 207).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, SWU), PartPose.offsetAndRotation(-9.5F, -10.6F, -24.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(99, 207).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NWEDU), PartPose.offsetAndRotation(-9.5F, -11.5F, -24.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(53, 182).addBox(-11.0F, -8.6F, -24.6F, 22.0F, 1.2F, 1.2F, NSWEU), PartPose.ZERO);
        PartDefinition axle_rear = trim.addOrReplaceChild("axle_rear", CubeListBuilder.create()
            .texOffs(104, 139).addBox(-1.6F, -9.5F, 20.5F, 3.2F, 3.0F, 3.0F, NSWEU)
            .texOffs(99, 207).addBox(8.7F, -9.0F, 21.2F, 1.6F, 0.4F, 1.6F, NSWU)
            .texOffs(99, 207).addBox(-10.3F, -9.0F, 21.2F, 1.6F, 0.4F, 1.6F, NSEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_rear.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(99, 207).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NU), PartPose.offsetAndRotation(9.5F, -9.7F, 22.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(99, 207).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NEU), PartPose.offsetAndRotation(9.5F, -10.6F, 22.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(99, 207).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWU), PartPose.offsetAndRotation(9.5F, -11.5F, 22.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(99, 207).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWU), PartPose.offsetAndRotation(-9.5F, -9.7F, 22.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(99, 207).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, SWU), PartPose.offsetAndRotation(-9.5F, -10.6F, 22.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(99, 207).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NWEU), PartPose.offsetAndRotation(-9.5F, -11.5F, 22.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(100, 182).addBox(-11.0F, -8.6F, 21.4F, 22.0F, 1.2F, 1.2F, NSWEU), PartPose.ZERO);
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(39, 208).addBox(2.1857F, -1.778F, 0.3292F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, -0.9052F, 1.202F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, 0.3292F, 1.202F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, 1.202F, 0.3292F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, 1.202F, -0.9052F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, 0.3292F, -1.778F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, -0.9052F, -1.778F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, -1.778F, -0.9052F, 0.356F, 0.576F, 0.576F, NSEDU), PartPose.offset(14.5F, 16.0F, -24.0F));
        wheel_fl.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3142F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6283F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.9425F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.2566F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.885F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.1991F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.5133F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.8274F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.8274F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.5133F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.1991F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.885F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.2566F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.9425F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6283F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3142F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(203, 0).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(3.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(203, 16).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-3.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(123, 115).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(2.2357F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(141, 115).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(1.8857F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(159, 115).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(1.1357F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(54, 191).addBox(-24.896F, -8.896F, -17.0157F, 1.792F, 1.792F, 0.48F, NWEDU), PartPose.offsetAndRotation(-14.5F, 8.0F, 24.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(104, 191).addBox(-0.38F, -0.6272F, -0.6272F, 0.4F, 1.2544F, 1.2544F, NSEDU), PartPose.offsetAndRotation(2.5157F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-14.5F, 16.0F, -24.0F));
        wheel_fr.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_fr.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_fr.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_fr.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_fr.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_fr.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_fr.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_fr.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_fr.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_fr.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_fr.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_fr.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_fr.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_fr.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_fr.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_fr.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_fr.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(39, 208).addBox(2.1857F, -1.778F, 0.3292F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, -0.9052F, 1.202F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, 0.3292F, 1.202F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, 1.202F, 0.3292F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, 1.202F, -0.9052F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, 0.3292F, -1.778F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, -0.9052F, -1.778F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, -1.778F, -0.9052F, 0.356F, 0.576F, 0.576F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.8274F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.5133F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.1991F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.885F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.2566F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.9425F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6283F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3142F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3142F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6283F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.9425F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.2566F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.885F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.1991F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.5133F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.8274F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(203, 0).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-3.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(203, 16).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(3.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(123, 115).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2357F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(141, 115).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8857F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(159, 115).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-1.1357F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(54, 191).addBox(-0.896F, -0.896F, -2.5157F, 1.792F, 1.792F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(104, 191).addBox(-0.38F, -0.6272F, -0.6272F, 0.4F, 1.2544F, 1.2544F, NSEDU), PartPose.offsetAndRotation(-2.5157F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(39, 208).addBox(2.1857F, -1.778F, 0.3292F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, -0.9052F, 1.202F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, 0.3292F, 1.202F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, 1.202F, 0.3292F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, 1.202F, -0.9052F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, 0.3292F, -1.778F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, -0.9052F, -1.778F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, -1.778F, -0.9052F, 0.356F, 0.576F, 0.576F, NSEDU), PartPose.offset(14.5F, 16.0F, 22.0F));
        wheel_rl.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3142F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6283F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.9425F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.2566F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.885F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.1991F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.5133F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.8274F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.8274F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.5133F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.1991F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.885F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.2566F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.9425F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6283F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3142F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(203, 0).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(3.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(203, 16).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-3.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r485", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r486", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r487", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r488", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r489", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r490", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r491", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r492", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r493", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r494", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r495", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r496", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r497", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.9011F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1379F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r498", CubeListBuilder.create()
            .texOffs(123, 115).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(2.2357F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r499", CubeListBuilder.create()
            .texOffs(141, 115).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(1.8857F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r500", CubeListBuilder.create()
            .texOffs(159, 115).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(1.1357F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r501", CubeListBuilder.create()
            .texOffs(54, 191).addBox(21.104F, -8.896F, -17.0157F, 1.792F, 1.792F, 0.48F, NWEDU), PartPose.offsetAndRotation(-14.5F, 8.0F, -22.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r502", CubeListBuilder.create()
            .texOffs(104, 191).addBox(-0.38F, -0.6272F, -0.6272F, 0.4F, 1.2544F, 1.2544F, NSEDU), PartPose.offsetAndRotation(2.5157F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-14.5F, 16.0F, 22.0F));
        wheel_rr.addOrReplaceChild("r503", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r504", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r505", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r506", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r507", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r508", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r509", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r510", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r511", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r512", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r513", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r514", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r515", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r516", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r517", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r518", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r519", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r520", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r521", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r522", CubeListBuilder.create()
            .texOffs(107, 132).addBox(-1.2671F, -2.7F, -8.0F, 2.5342F, 5.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r523", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(39, 208).addBox(2.1857F, -1.778F, 0.3292F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, -0.9052F, 1.202F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, 0.3292F, 1.202F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, 1.202F, 0.3292F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, 1.202F, -0.9052F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, 0.3292F, -1.778F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, -0.9052F, -1.778F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(39, 208).addBox(2.1857F, -1.778F, -0.9052F, 0.356F, 0.576F, 0.576F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r524", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.8274F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r525", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.5133F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r526", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.1991F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r527", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.885F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r528", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r529", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.2566F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r530", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.9425F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r531", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6283F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r532", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3142F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r533", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r534", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3142F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r535", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6283F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r536", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.9425F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r537", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.2566F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r538", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r539", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.885F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r540", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.1991F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r541", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.5133F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r542", CubeListBuilder.create()
            .texOffs(106, 207).addBox(0.45F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(106, 207).addBox(-2.85F, -8.35F, -0.55F, 2.4F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.8274F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r543", CubeListBuilder.create()
            .texOffs(203, 0).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-3.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r544", CubeListBuilder.create()
            .texOffs(203, 16).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(3.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r545", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r546", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r547", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r548", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r549", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r550", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r551", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r552", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r553", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r554", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r555", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r556", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r557", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r558", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r559", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r560", CubeListBuilder.create()
            .texOffs(251, 188).addBox(-0.901F, -0.9821F, -4.53F, 1.8021F, 1.9643F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1379F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r561", CubeListBuilder.create()
            .texOffs(123, 115).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2357F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r562", CubeListBuilder.create()
            .texOffs(141, 115).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8857F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r563", CubeListBuilder.create()
            .texOffs(159, 115).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-1.1357F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r564", CubeListBuilder.create()
            .texOffs(54, 191).addBox(-0.896F, -0.896F, -2.5157F, 1.792F, 1.792F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r565", CubeListBuilder.create()
            .texOffs(104, 191).addBox(-0.38F, -0.6272F, -0.6272F, 0.4F, 1.2544F, 1.2544F, NSEDU), PartPose.offsetAndRotation(-2.5157F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(75, 155).addBox(10.9F, -20.9F, -34.75F, 4.2F, 3.9F, 0.55F, NWEDU)
            .texOffs(167, 188).addBox(10.9F, -16.7F, -34.72F, 4.2F, 2.4F, 0.52F, NWEDU)
            .texOffs(225, 188).addBox(8.0F, -10.6F, -36.45F, 2.8F, 1.9F, 0.35F, NWEDU)
            .texOffs(95, 155).addBox(-15.1F, -20.9F, -34.75F, 4.2F, 3.9F, 0.55F, NWEDU)
            .texOffs(187, 188).addBox(-15.1F, -16.7F, -34.72F, 4.2F, 2.4F, 0.52F, NWEDU)
            .texOffs(232, 188).addBox(-10.8F, -10.6F, -36.45F, 2.8F, 1.9F, 0.35F, NWEDU)
            .texOffs(20, 176).addBox(8.3F, -38.8F, -9.6F, 1.8F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(28, 176).addBox(3.7F, -38.8F, -9.6F, 1.8F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(36, 176).addBox(-0.9F, -38.8F, -9.6F, 1.8F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(44, 176).addBox(-5.5F, -38.8F, -9.6F, 1.8F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(52, 176).addBox(-10.1F, -38.8F, -9.6F, 1.8F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(29, 97).addBox(-15.9F, -20.4F, 33.6F, 1.9F, 8.4F, 0.7F, CubeDeformation.NONE)
            .texOffs(35, 97).addBox(14.0F, -20.4F, 33.6F, 1.9F, 8.4F, 0.7F, CubeDeformation.NONE)
            .texOffs(241, 182).addBox(4.4F, -25.7F, -12.05F, 5.2F, 2.4F, 0.4F, SWE)
            .texOffs(224, 167).addBox(-2.3F, -25.3F, -12.4F, 4.6F, 2.9F, 0.5F, NSWED), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(124, 191).addBox(-15.65F, -19.896F, 34.1F, 1.4F, 2.52F, 0.3F, SE)
            .texOffs(128, 191).addBox(14.25F, -19.896F, 34.1F, 1.4F, 2.52F, 0.3F, SE)
            .texOffs(132, 191).addBox(-15.65F, -14.352F, 34.1F, 1.4F, 1.932F, 0.3F, SE)
            .texOffs(136, 191).addBox(14.25F, -14.352F, 34.1F, 1.4F, 1.932F, 0.3F, SE)
            .texOffs(227, 207).addBox(17.9F, -26.8F, -12.95F, 2.0F, 0.8F, 0.25F, NWEDU)
            .texOffs(232, 207).addBox(-19.9F, -26.8F, -12.95F, 2.0F, 0.8F, 0.25F, NWEDU), PartPose.ZERO);
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(241, 185).addBox(10.77F, -14.13F, -34.83F, 4.46F, 1.96F, 0.76F, CubeDeformation.NONE)
            .texOffs(71, 176).addBox(14.12F, -20.026F, 33.97F, 1.66F, 2.78F, 0.56F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(156, 188).addBox(-15.23F, -14.13F, -34.83F, 4.46F, 1.96F, 0.76F, CubeDeformation.NONE)
            .texOffs(66, 176).addBox(-15.78F, -20.026F, 33.97F, 1.66F, 2.78F, 0.56F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }
}
