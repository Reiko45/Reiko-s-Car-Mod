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
 * City Bus: the same model as {@code blockbench/city_bus.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/city_bus.png}, by {@code tools/models/build.py city_bus}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class CityBusModel {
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
    private static final Set<Direction> NWU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> S = EnumSet.of(Direction.SOUTH);
    private static final Set<Direction> SD = EnumSet.of(Direction.SOUTH, Direction.DOWN);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SE = EnumSet.of(Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SEU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.UP);
    private static final Set<Direction> SU = EnumSet.of(Direction.SOUTH, Direction.UP);
    private static final Set<Direction> SW = EnumSet.of(Direction.SOUTH, Direction.WEST);
    private static final Set<Direction> SWD = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> SWDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWE = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> SWED = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> SWU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> U = EnumSet.of(Direction.UP);
    private static final Set<Direction> WED = EnumSet.of(Direction.WEST, Direction.EAST, Direction.DOWN);

    private CityBusModel() {
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        body(root);
        body2(root);
        trim(root);
        trim2(root);
        trim3(root);
        lights(root);
        signalL(root);
        signalR(root);
        wheelFl(root);
        wheelFr(root);
        wheelRl(root);
        wheelRr(root);
        return LayerDefinition.create(mesh, 512, 512);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(257, 261).addBox(-14.5F, -13.0F, -62.0F, 29.0F, 6.4F, 0.0F, N)
            .texOffs(452, 276).addBox(-14.5F, -18.8F, -62.0F, 29.0F, 5.8F, 0.0F, N)
            .texOffs(217, 313).addBox(-14.8F, -48.2F, -60.4F, 29.6F, 3.0F, 0.0F, N)
            .texOffs(337, 313).addBox(-14.7F, -50.4F, -60.4F, 29.4F, 2.2F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(96, 343).addBox(-3.2F, -0.781F, 0.0F, 6.4F, 1.562F, 0.0F, N), PartPose.offsetAndRotation(-15.0F, -9.8F, -61.4F, 0.8761F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(109, 343).addBox(-3.2F, -0.781F, 0.0F, 6.4F, 1.562F, 0.0F, N), PartPose.offsetAndRotation(15.0F, -9.8F, -61.4F, -0.8761F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(226, 343).addBox(-2.9F, -0.781F, 0.0F, 5.8F, 1.562F, 0.0F, N), PartPose.offsetAndRotation(-15.0F, -15.9F, -61.4F, 0.8761F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(238, 343).addBox(-2.9F, -0.781F, 0.0F, 5.8F, 1.562F, 0.0F, N), PartPose.offsetAndRotation(15.0F, -15.9F, -61.4F, -0.8761F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(10, 346).addBox(-1.2167F, -0.9809F, 0.0F, 2.4334F, 1.9618F, 0.0F, N), PartPose.offsetAndRotation(-15.35F, -5.7F, -59.7F, 0.409F, 1.3473F, 0.0F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(15, 346).addBox(-1.2167F, -0.9809F, 0.0F, 2.4334F, 1.9618F, 0.0F, N), PartPose.offsetAndRotation(15.35F, -5.7F, -59.7F, 0.409F, -1.3473F, 0.0F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(315, 322).addBox(-3.2F, -1.1281F, 0.0F, 6.4F, 2.2561F, 0.0F, N), PartPose.offsetAndRotation(-15.75F, -9.8F, -59.7F, 1.3473F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(328, 322).addBox(-3.2F, -1.1281F, 0.0F, 6.4F, 2.2561F, 0.0F, N), PartPose.offsetAndRotation(15.75F, -9.8F, -59.7F, -1.3473F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(367, 322).addBox(-2.9F, -1.1281F, 0.0F, 5.8F, 2.2561F, 0.0F, N), PartPose.offsetAndRotation(-15.75F, -15.9F, -59.7F, 1.3473F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(379, 322).addBox(-2.9F, -1.1281F, 0.0F, 5.8F, 2.2561F, 0.0F, N), PartPose.offsetAndRotation(15.75F, -15.9F, -59.7F, -1.3473F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(152, 339).addBox(-5.95F, -0.9849F, 0.0F, 11.9F, 1.9698F, 0.0F, N), PartPose.offsetAndRotation(-15.6F, -5.7F, -52.65F, 0.4182F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(176, 339).addBox(-5.95F, -0.9849F, 0.0F, 11.9F, 1.9698F, 0.0F, N), PartPose.offsetAndRotation(15.6F, -5.7F, -52.65F, 0.4182F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(52, 269).addBox(-5.95F, -3.2F, 0.0F, 11.9F, 6.4F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -9.8F, -52.65F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(76, 269).addBox(-5.95F, -3.2F, 0.0F, 11.9F, 6.4F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -9.8F, -52.65F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(286, 288).addBox(-5.95F, -2.9F, 0.0F, 11.9F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -15.9F, -52.65F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(310, 288).addBox(-5.95F, -2.9F, 0.0F, 11.9F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -15.9F, -52.65F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(334, 288).addBox(-5.95F, -2.9F, 0.0F, 11.9F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -15.9F, -40.75F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(358, 288).addBox(-5.95F, -2.9F, 0.0F, 11.9F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -15.9F, -40.75F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(344, 339).addBox(-5.95F, -0.9849F, 0.0F, 11.9F, 1.9698F, 0.0F, N), PartPose.offsetAndRotation(-15.6F, -5.7F, -28.85F, 0.4182F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(368, 339).addBox(-5.95F, -0.9849F, 0.0F, 11.9F, 1.9698F, 0.0F, N), PartPose.offsetAndRotation(15.6F, -5.7F, -28.85F, 0.4182F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(148, 269).addBox(-5.95F, -3.2F, 0.0F, 11.9F, 6.4F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -9.8F, -28.85F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(455, 269).addBox(-5.95F, -3.2F, 0.0F, 11.9F, 6.4F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -9.8F, -28.85F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(382, 288).addBox(-5.95F, -2.9F, 0.0F, 11.9F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -15.9F, -28.85F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(406, 288).addBox(-5.95F, -2.9F, 0.0F, 11.9F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -15.9F, -28.85F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(440, 339).addBox(-5.95F, -0.9849F, 0.0F, 11.9F, 1.9698F, 0.0F, N), PartPose.offsetAndRotation(-15.6F, -5.7F, -16.95F, 0.4182F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(464, 339).addBox(-5.95F, -0.9849F, 0.0F, 11.9F, 1.9698F, 0.0F, N), PartPose.offsetAndRotation(15.6F, -5.7F, -16.95F, 0.4182F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(479, 269).addBox(-5.95F, -3.2F, 0.0F, 11.9F, 6.4F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -9.8F, -16.95F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(172, 275).addBox(-5.95F, -3.2F, 0.0F, 11.9F, 6.4F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -9.8F, -16.95F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(430, 288).addBox(-5.95F, -2.9F, 0.0F, 11.9F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -15.9F, -16.95F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(454, 288).addBox(-5.95F, -2.9F, 0.0F, 11.9F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -15.9F, -16.95F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(24, 340).addBox(-5.95F, -0.9849F, 0.0F, 11.9F, 1.9698F, 0.0F, N), PartPose.offsetAndRotation(-15.6F, -5.7F, -5.05F, 0.4182F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(48, 340).addBox(-5.95F, -0.9849F, 0.0F, 11.9F, 1.9698F, 0.0F, N), PartPose.offsetAndRotation(15.6F, -5.7F, -5.05F, 0.4182F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(196, 275).addBox(-5.95F, -3.2F, 0.0F, 11.9F, 6.4F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -9.8F, -5.05F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(220, 275).addBox(-5.95F, -3.2F, 0.0F, 11.9F, 6.4F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -9.8F, -5.05F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(478, 288).addBox(-5.95F, -2.9F, 0.0F, 11.9F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -15.9F, -5.05F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(0, 289).addBox(-5.95F, -2.9F, 0.0F, 11.9F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -15.9F, -5.05F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(120, 341).addBox(-5.95F, -0.9849F, 0.0F, 11.9F, 1.9698F, 0.0F, N), PartPose.offsetAndRotation(-15.6F, -5.7F, 6.85F, 0.4182F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(144, 341).addBox(-5.95F, -0.9849F, 0.0F, 11.9F, 1.9698F, 0.0F, N), PartPose.offsetAndRotation(15.6F, -5.7F, 6.85F, 0.4182F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(244, 275).addBox(-5.95F, -3.2F, 0.0F, 11.9F, 6.4F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -9.8F, 6.85F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(268, 275).addBox(-5.95F, -3.2F, 0.0F, 11.9F, 6.4F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -9.8F, 6.85F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(24, 289).addBox(-5.95F, -2.9F, 0.0F, 11.9F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -15.9F, 6.85F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(48, 289).addBox(-5.95F, -2.9F, 0.0F, 11.9F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -15.9F, 6.85F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(216, 341).addBox(-5.95F, -0.9849F, 0.0F, 11.9F, 1.9698F, 0.0F, N), PartPose.offsetAndRotation(-15.6F, -5.7F, 18.75F, 0.4182F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(240, 341).addBox(-5.95F, -0.9849F, 0.0F, 11.9F, 1.9698F, 0.0F, N), PartPose.offsetAndRotation(15.6F, -5.7F, 18.75F, 0.4182F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(292, 275).addBox(-5.95F, -3.2F, 0.0F, 11.9F, 6.4F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -9.8F, 18.75F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(316, 275).addBox(-5.95F, -3.2F, 0.0F, 11.9F, 6.4F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -9.8F, 18.75F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(72, 294).addBox(-5.95F, -2.9F, 0.0F, 11.9F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -15.9F, 18.75F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(96, 294).addBox(-5.95F, -2.9F, 0.0F, 11.9F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -15.9F, 18.75F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(312, 341).addBox(-5.95F, -0.9849F, 0.0F, 11.9F, 1.9698F, 0.0F, N), PartPose.offsetAndRotation(-15.6F, -5.7F, 30.65F, 0.4182F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(336, 341).addBox(-5.95F, -0.9849F, 0.0F, 11.9F, 1.9698F, 0.0F, N), PartPose.offsetAndRotation(15.6F, -5.7F, 30.65F, 0.4182F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(364, 275).addBox(-5.95F, -3.2F, 0.0F, 11.9F, 6.4F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -9.8F, 30.65F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(120, 294).addBox(-5.95F, -2.9F, 0.0F, 11.9F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -15.9F, 30.65F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(144, 294).addBox(-5.95F, -2.9F, 0.0F, 11.9F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -15.9F, 30.65F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(408, 341).addBox(-5.95F, -0.9849F, 0.0F, 11.9F, 1.9698F, 0.0F, N), PartPose.offsetAndRotation(-15.6F, -5.7F, 42.55F, 0.4182F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(432, 341).addBox(-5.95F, -0.9849F, 0.0F, 11.9F, 1.9698F, 0.0F, N), PartPose.offsetAndRotation(15.6F, -5.7F, 42.55F, 0.4182F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(388, 275).addBox(-5.95F, -3.2F, 0.0F, 11.9F, 6.4F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -9.8F, 42.55F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(412, 275).addBox(-5.95F, -3.2F, 0.0F, 11.9F, 6.4F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -9.8F, 42.55F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(168, 294).addBox(-5.95F, -2.9F, 0.0F, 11.9F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -15.9F, 42.55F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(192, 294).addBox(-5.95F, -2.9F, 0.0F, 11.9F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -15.9F, 42.55F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(0, 342).addBox(-5.95F, -0.9849F, 0.0F, 11.9F, 1.9698F, 0.0F, N), PartPose.offsetAndRotation(-15.6F, -5.7F, 54.45F, 0.4182F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(24, 342).addBox(-5.95F, -0.9849F, 0.0F, 11.9F, 1.9698F, 0.0F, N), PartPose.offsetAndRotation(15.6F, -5.7F, 54.45F, 0.4182F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(0, 276).addBox(-5.95F, -3.2F, 0.0F, 11.9F, 6.4F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -9.8F, 54.45F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(24, 276).addBox(-5.95F, -3.2F, 0.0F, 11.9F, 6.4F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -9.8F, 54.45F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(216, 294).addBox(-5.95F, -2.9F, 0.0F, 11.9F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -15.9F, 54.45F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(240, 294).addBox(-5.95F, -2.9F, 0.0F, 11.9F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -15.9F, 54.45F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(30, 346).addBox(-1.1067F, -0.8457F, 0.0F, 2.2135F, 1.6913F, 0.0F, N), PartPose.offsetAndRotation(-15.3F, -5.7F, 61.2F, -1.9009F, 0.0F, -1.989F));
        body.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(35, 346).addBox(-1.1067F, -0.8457F, 0.0F, 2.2135F, 1.6913F, 0.0F, N), PartPose.offsetAndRotation(15.3F, -5.7F, 61.2F, -1.9009F, 0.0F, 1.989F));
        body.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(122, 343).addBox(-3.2F, -0.8544F, 0.0F, 6.4F, 1.7088F, 0.0F, N), PartPose.offsetAndRotation(-15.7F, -9.8F, 61.2F, 1.9296F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(135, 343).addBox(-3.2F, -0.8544F, 0.0F, 6.4F, 1.7088F, 0.0F, N), PartPose.offsetAndRotation(15.7F, -9.8F, 61.2F, -1.9296F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(250, 343).addBox(-2.9F, -0.8544F, 0.0F, 5.8F, 1.7088F, 0.0F, N), PartPose.offsetAndRotation(-15.7F, -15.9F, 61.2F, 1.9296F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(262, 343).addBox(-2.9F, -0.8544F, 0.0F, 5.8F, 1.7088F, 0.0F, N), PartPose.offsetAndRotation(15.7F, -15.9F, 61.2F, -1.9296F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(195, 261).addBox(-15.4F, -3.2F, 0.0F, 30.8F, 6.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -9.8F, 62.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(160, 282).addBox(-15.4F, -2.9F, 0.0F, 30.8F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -15.9F, 62.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(130, 153).addBox(-10.7613F, -5.8533F, 0.0F, 26.4032F, 13.7333F, 0.0F, N), PartPose.offsetAndRotation(15.7487F, -29.76F, -55.7467F, 1.5708F, 0.0F, -1.5863F));
        body.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(183, 153).addBox(-10.7613F, -7.88F, 0.0F, 26.4032F, 13.7333F, 0.0F, N), PartPose.offsetAndRotation(-15.7487F, -29.76F, -55.7467F, -1.5708F, 0.0F, -1.5553F));
        body.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(367, 154).addBox(-13.2016F, -6.8667F, 0.0F, 26.4032F, 13.7333F, 0.0F, N), PartPose.offsetAndRotation(15.7109F, -32.2F, -41.0F, 1.5708F, 0.0F, -1.5863F));
        body.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(420, 154).addBox(-13.2015F, -6.8667F, 0.0F, 26.4032F, 13.7333F, 0.0F, N), PartPose.offsetAndRotation(-15.7109F, -32.2F, -41.0F, -1.5708F, 0.0F, -1.5553F));
        body.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(130, 167).addBox(-13.2016F, -6.8667F, 0.0F, 26.4032F, 13.7333F, 0.0F, N), PartPose.offsetAndRotation(15.7109F, -32.2F, -27.2667F, 1.5708F, 0.0F, -1.5863F));
        body.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(183, 167).addBox(-13.2015F, -6.8667F, 0.0F, 26.4032F, 13.7333F, 0.0F, N), PartPose.offsetAndRotation(-15.7109F, -32.2F, -27.2667F, -1.5708F, 0.0F, -1.5553F));
        body.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(236, 167).addBox(-13.2016F, -6.8667F, 0.0F, 26.4032F, 13.7333F, 0.0F, N), PartPose.offsetAndRotation(15.7109F, -32.2F, -13.5333F, 1.5708F, 0.0F, -1.5863F));
        body.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(289, 167).addBox(-13.2015F, -6.8667F, 0.0F, 26.4032F, 13.7333F, 0.0F, N), PartPose.offsetAndRotation(-15.7109F, -32.2F, -13.5333F, -1.5708F, 0.0F, -1.5553F));
        body.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(0, 168).addBox(-13.2016F, -6.8667F, 0.0F, 26.4032F, 13.7333F, 0.0F, N), PartPose.offsetAndRotation(15.7109F, -32.2F, 0.2F, 1.5708F, 0.0F, -1.5863F));
        body.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(53, 168).addBox(-13.2015F, -6.8667F, 0.0F, 26.4032F, 13.7333F, 0.0F, N), PartPose.offsetAndRotation(-15.7109F, -32.2F, 0.2F, -1.5708F, 0.0F, -1.5553F));
        body.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(342, 168).addBox(-13.2016F, -6.8667F, 0.0F, 26.4032F, 13.7333F, 0.0F, N), PartPose.offsetAndRotation(15.7109F, -32.2F, 13.9333F, 1.5708F, 0.0F, -1.5863F));
        body.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(395, 168).addBox(-13.2015F, -6.8667F, 0.0F, 26.4032F, 13.7333F, 0.0F, N), PartPose.offsetAndRotation(-15.7109F, -32.2F, 13.9333F, -1.5708F, 0.0F, -1.5553F));
        body.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(448, 168).addBox(-13.2016F, -6.8667F, 0.0F, 26.4032F, 13.7333F, 0.0F, N), PartPose.offsetAndRotation(15.7109F, -32.2F, 27.6667F, 1.5708F, 0.0F, -1.5863F));
        body.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(106, 181).addBox(-13.2015F, -6.8667F, 0.0F, 26.4032F, 13.7333F, 0.0F, N), PartPose.offsetAndRotation(-15.7109F, -32.2F, 27.6667F, -1.5708F, 0.0F, -1.5553F));
        body.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(159, 181).addBox(-13.2016F, -6.8667F, 0.0F, 26.4032F, 13.7333F, 0.0F, N), PartPose.offsetAndRotation(15.7109F, -32.2F, 41.4F, 1.5708F, 0.0F, -1.5863F));
        body.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(212, 181).addBox(-13.2015F, -6.8667F, 0.0F, 26.4032F, 13.7333F, 0.0F, N), PartPose.offsetAndRotation(-15.7109F, -32.2F, 41.4F, -1.5708F, 0.0F, -1.5553F));
        body.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(265, 181).addBox(-15.6419F, -5.6933F, 0.0F, 26.4032F, 13.7333F, 0.0F, N), PartPose.offsetAndRotation(15.7487F, -29.76F, 56.3067F, -1.5708F, 0.0F, 1.5553F));
        body.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(0, 182).addBox(-15.6419F, -8.04F, 0.0F, 26.4032F, 13.7333F, 0.0F, N), PartPose.offsetAndRotation(-15.7487F, -29.76F, 56.3067F, 1.5708F, 0.0F, 1.5863F));
        body.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(40, 344).addBox(-1.7112F, -0.8967F, 0.0F, 3.8013F, 1.7982F, 0.0F, N), PartPose.offsetAndRotation(-15.15F, -46.9F, -59.6F, -1.1015F, -0.0012F, -1.542F));
        body.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(48, 344).addBox(-2.0901F, -0.8967F, 0.0F, 3.8013F, 1.7982F, 0.0F, N), PartPose.offsetAndRotation(15.15F, -46.9F, -59.6F, -1.1015F, 0.0012F, 1.542F));
        body.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(473, 345).addBox(-1.4087F, -0.9633F, 0.0F, 2.8174F, 1.9267F, 0.0F, N), PartPose.offsetAndRotation(-14.55F, -49.7F, -59.6F, -0.9799F, 0.0F, -1.1071F));
        body.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(479, 345).addBox(-1.4087F, -0.9633F, 0.0F, 2.8174F, 1.9267F, 0.0F, N), PartPose.offsetAndRotation(14.55F, -49.7F, -59.6F, -0.9799F, 0.0F, 1.1071F));
        body.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(88, 345).addBox(-1.5179F, -0.9466F, 0.0F, 3.0358F, 1.8931F, 0.0F, N), PartPose.offsetAndRotation(-12.8F, -51.2F, -59.6F, -1.0069F, 0.0F, -0.3217F));
        body.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(95, 345).addBox(-1.5179F, -0.9466F, 0.0F, 3.0358F, 1.8931F, 0.0F, N), PartPose.offsetAndRotation(12.8F, -51.2F, -59.6F, -1.0069F, 0.0F, 0.3217F));
        body.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(52, 338).addBox(-6.1899F, -0.8973F, 0.0F, 12.0067F, 1.8007F, 0.0F, N), PartPose.offsetAndRotation(-5.8F, -51.8F, -59.6F, -1.1005F, 0.0005F, -0.0342F));
        body.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(77, 339).addBox(-5.8168F, -0.8973F, 0.0F, 12.0067F, 1.8007F, 0.0F, N), PartPose.offsetAndRotation(5.8F, -51.8F, -59.6F, -1.1005F, -0.0005F, 0.0342F));
        body.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(304, 305).addBox(-7.425F, -1.9007F, 0.0F, 14.85F, 3.8013F, 0.0F, N), PartPose.offsetAndRotation(-15.55F, -47.1F, -51.375F, -0.0263F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(334, 305).addBox(-7.425F, -1.9007F, 0.0F, 14.85F, 3.8013F, 0.0F, N), PartPose.offsetAndRotation(15.55F, -47.1F, -51.375F, -0.0263F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(217, 316).addBox(-7.425F, -1.2298F, 0.0F, 14.85F, 2.4597F, 0.0F, N), PartPose.offsetAndRotation(-14.95F, -50.1F, -51.375F, -0.4636F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(247, 316).addBox(-7.425F, -1.2298F, 0.0F, 14.85F, 2.4597F, 0.0F, N), PartPose.offsetAndRotation(14.95F, -50.1F, -51.375F, -0.4636F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(277, 316).addBox(-7.425F, -1.2649F, 0.0F, 14.85F, 2.5298F, 0.0F, N), PartPose.offsetAndRotation(-13.2F, -51.6F, -51.375F, -1.249F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(307, 316).addBox(-7.425F, -1.2649F, 0.0F, 14.85F, 2.5298F, 0.0F, N), PartPose.offsetAndRotation(13.2F, -51.6F, -51.375F, -1.8925F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(315, 196).addBox(-7.425F, -6.0033F, 0.0F, 14.85F, 12.0067F, 0.0F, N), PartPose.offsetAndRotation(-6.0F, -52.2F, -51.375F, -1.5375F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(266, 208).addBox(-7.425F, -6.0033F, 0.0F, 14.85F, 12.0067F, 0.0F, N), PartPose.offsetAndRotation(6.0F, -52.2F, -51.375F, -1.6041F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(364, 305).addBox(-7.425F, -1.9007F, 0.0F, 14.85F, 3.8013F, 0.0F, N), PartPose.offsetAndRotation(-15.55F, -47.1F, -36.525F, -0.0263F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(394, 305).addBox(-7.425F, -1.9007F, 0.0F, 14.85F, 3.8013F, 0.0F, N), PartPose.offsetAndRotation(15.55F, -47.1F, -36.525F, -0.0263F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(337, 316).addBox(-7.425F, -1.2298F, 0.0F, 14.85F, 2.4597F, 0.0F, N), PartPose.offsetAndRotation(-14.95F, -50.1F, -36.525F, -0.4636F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(367, 316).addBox(-7.425F, -1.2298F, 0.0F, 14.85F, 2.4597F, 0.0F, N), PartPose.offsetAndRotation(14.95F, -50.1F, -36.525F, -0.4636F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(397, 316).addBox(-7.425F, -1.2649F, 0.0F, 14.85F, 2.5298F, 0.0F, N), PartPose.offsetAndRotation(-13.2F, -51.6F, -36.525F, -1.249F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(427, 316).addBox(-7.425F, -1.2649F, 0.0F, 14.85F, 2.5298F, 0.0F, N), PartPose.offsetAndRotation(13.2F, -51.6F, -36.525F, -1.8925F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(345, 208).addBox(-7.425F, -6.0033F, 0.0F, 14.85F, 12.0067F, 0.0F, N), PartPose.offsetAndRotation(-6.0F, -52.2F, -36.525F, -1.5375F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(375, 208).addBox(-7.425F, -6.0033F, 0.0F, 14.85F, 12.0067F, 0.0F, N), PartPose.offsetAndRotation(6.0F, -52.2F, -36.525F, -1.6041F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(424, 305).addBox(-7.425F, -1.9007F, 0.0F, 14.85F, 3.8013F, 0.0F, N), PartPose.offsetAndRotation(-15.55F, -47.1F, -21.675F, -0.0263F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(0, 309).addBox(-7.425F, -1.9007F, 0.0F, 14.85F, 3.8013F, 0.0F, N), PartPose.offsetAndRotation(15.55F, -47.1F, -21.675F, -0.0263F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(457, 316).addBox(-7.425F, -1.2298F, 0.0F, 14.85F, 2.4597F, 0.0F, N), PartPose.offsetAndRotation(-14.95F, -50.1F, -21.675F, -0.4636F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(0, 317).addBox(-7.425F, -1.2298F, 0.0F, 14.85F, 2.4597F, 0.0F, N), PartPose.offsetAndRotation(14.95F, -50.1F, -21.675F, -0.4636F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(30, 317).addBox(-7.425F, -1.2649F, 0.0F, 14.85F, 2.5298F, 0.0F, N), PartPose.offsetAndRotation(-13.2F, -51.6F, -21.675F, -1.249F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(60, 317).addBox(-7.425F, -1.2649F, 0.0F, 14.85F, 2.5298F, 0.0F, N), PartPose.offsetAndRotation(13.2F, -51.6F, -21.675F, -1.8925F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(405, 208).addBox(-7.425F, -6.0033F, 0.0F, 14.85F, 12.0067F, 0.0F, N), PartPose.offsetAndRotation(-6.0F, -52.2F, -21.675F, -1.5375F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(435, 208).addBox(-7.425F, -6.0033F, 0.0F, 14.85F, 12.0067F, 0.0F, N), PartPose.offsetAndRotation(6.0F, -52.2F, -21.675F, -1.6041F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(30, 309).addBox(-7.425F, -1.9007F, 0.0F, 14.85F, 3.8013F, 0.0F, N), PartPose.offsetAndRotation(-15.55F, -47.1F, -6.825F, -0.0263F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(60, 309).addBox(-7.425F, -1.9007F, 0.0F, 14.85F, 3.8013F, 0.0F, N), PartPose.offsetAndRotation(15.55F, -47.1F, -6.825F, -0.0263F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(90, 317).addBox(-7.425F, -1.2298F, 0.0F, 14.85F, 2.4597F, 0.0F, N), PartPose.offsetAndRotation(-14.95F, -50.1F, -6.825F, -0.4636F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(120, 317).addBox(-7.425F, -1.2298F, 0.0F, 14.85F, 2.4597F, 0.0F, N), PartPose.offsetAndRotation(14.95F, -50.1F, -6.825F, -0.4636F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(150, 317).addBox(-7.425F, -1.2649F, 0.0F, 14.85F, 2.5298F, 0.0F, N), PartPose.offsetAndRotation(-13.2F, -51.6F, -6.825F, -1.249F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(180, 317).addBox(-7.425F, -1.2649F, 0.0F, 14.85F, 2.5298F, 0.0F, N), PartPose.offsetAndRotation(13.2F, -51.6F, -6.825F, -1.8925F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(465, 208).addBox(-7.425F, -6.0033F, 0.0F, 14.85F, 12.0067F, 0.0F, N), PartPose.offsetAndRotation(-6.0F, -52.2F, -6.825F, -1.5375F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(296, 209).addBox(-7.425F, -6.0033F, 0.0F, 14.85F, 12.0067F, 0.0F, N), PartPose.offsetAndRotation(6.0F, -52.2F, -6.825F, -1.6041F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(90, 309).addBox(-7.425F, -1.9007F, 0.0F, 14.85F, 3.8013F, 0.0F, N), PartPose.offsetAndRotation(-15.55F, -47.1F, 8.025F, -0.0263F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(120, 309).addBox(-7.425F, -1.9007F, 0.0F, 14.85F, 3.8013F, 0.0F, N), PartPose.offsetAndRotation(15.55F, -47.1F, 8.025F, -0.0263F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(210, 319).addBox(-7.425F, -1.2298F, 0.0F, 14.85F, 2.4597F, 0.0F, N), PartPose.offsetAndRotation(-14.95F, -50.1F, 8.025F, -0.4636F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(240, 319).addBox(-7.425F, -1.2298F, 0.0F, 14.85F, 2.4597F, 0.0F, N), PartPose.offsetAndRotation(14.95F, -50.1F, 8.025F, -0.4636F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(270, 319).addBox(-7.425F, -1.2649F, 0.0F, 14.85F, 2.5298F, 0.0F, N), PartPose.offsetAndRotation(-13.2F, -51.6F, 8.025F, -1.249F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(300, 319).addBox(-7.425F, -1.2649F, 0.0F, 14.85F, 2.5298F, 0.0F, N), PartPose.offsetAndRotation(13.2F, -51.6F, 8.025F, -1.8925F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(0, 221).addBox(-7.425F, -6.0033F, 0.0F, 14.85F, 12.0067F, 0.0F, N), PartPose.offsetAndRotation(-6.0F, -52.2F, 8.025F, -1.5375F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(30, 221).addBox(-7.425F, -6.0033F, 0.0F, 14.85F, 12.0067F, 0.0F, N), PartPose.offsetAndRotation(6.0F, -52.2F, 8.025F, -1.6041F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(150, 309).addBox(-7.425F, -1.9007F, 0.0F, 14.85F, 3.8013F, 0.0F, N), PartPose.offsetAndRotation(-15.55F, -47.1F, 22.875F, -0.0263F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(180, 309).addBox(-7.425F, -1.9007F, 0.0F, 14.85F, 3.8013F, 0.0F, N), PartPose.offsetAndRotation(15.55F, -47.1F, 22.875F, -0.0263F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(330, 319).addBox(-7.425F, -1.2298F, 0.0F, 14.85F, 2.4597F, 0.0F, N), PartPose.offsetAndRotation(-14.95F, -50.1F, 22.875F, -0.4636F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(360, 319).addBox(-7.425F, -1.2298F, 0.0F, 14.85F, 2.4597F, 0.0F, N), PartPose.offsetAndRotation(14.95F, -50.1F, 22.875F, -0.4636F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(390, 319).addBox(-7.425F, -1.2649F, 0.0F, 14.85F, 2.5298F, 0.0F, N), PartPose.offsetAndRotation(-13.2F, -51.6F, 22.875F, -1.249F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(420, 319).addBox(-7.425F, -1.2649F, 0.0F, 14.85F, 2.5298F, 0.0F, N), PartPose.offsetAndRotation(13.2F, -51.6F, 22.875F, -1.8925F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(60, 221).addBox(-7.425F, -6.0033F, 0.0F, 14.85F, 12.0067F, 0.0F, N), PartPose.offsetAndRotation(-6.0F, -52.2F, 22.875F, -1.5375F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(90, 221).addBox(-7.425F, -6.0033F, 0.0F, 14.85F, 12.0067F, 0.0F, N), PartPose.offsetAndRotation(6.0F, -52.2F, 22.875F, -1.6041F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(210, 309).addBox(-7.425F, -1.9007F, 0.0F, 14.85F, 3.8013F, 0.0F, N), PartPose.offsetAndRotation(-15.55F, -47.1F, 37.725F, -0.0263F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(240, 309).addBox(-7.425F, -1.9007F, 0.0F, 14.85F, 3.8013F, 0.0F, N), PartPose.offsetAndRotation(15.55F, -47.1F, 37.725F, -0.0263F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(450, 319).addBox(-7.425F, -1.2298F, 0.0F, 14.85F, 2.4597F, 0.0F, N), PartPose.offsetAndRotation(-14.95F, -50.1F, 37.725F, -0.4636F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(480, 319).addBox(-7.425F, -1.2298F, 0.0F, 14.85F, 2.4597F, 0.0F, N), PartPose.offsetAndRotation(14.95F, -50.1F, 37.725F, -0.4636F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(0, 320).addBox(-7.425F, -1.2649F, 0.0F, 14.85F, 2.5298F, 0.0F, N), PartPose.offsetAndRotation(-13.2F, -51.6F, 37.725F, -1.249F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(30, 320).addBox(-7.425F, -1.2649F, 0.0F, 14.85F, 2.5298F, 0.0F, N), PartPose.offsetAndRotation(13.2F, -51.6F, 37.725F, -1.8925F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(120, 221).addBox(-7.425F, -6.0033F, 0.0F, 14.85F, 12.0067F, 0.0F, N), PartPose.offsetAndRotation(-6.0F, -52.2F, 37.725F, -1.5375F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(150, 221).addBox(-7.425F, -6.0033F, 0.0F, 14.85F, 12.0067F, 0.0F, N), PartPose.offsetAndRotation(6.0F, -52.2F, 37.725F, -1.6041F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(270, 309).addBox(-7.425F, -1.9007F, 0.0F, 14.85F, 3.8013F, 0.0F, N), PartPose.offsetAndRotation(-15.55F, -47.1F, 52.575F, -0.0263F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(300, 309).addBox(-7.425F, -1.9007F, 0.0F, 14.85F, 3.8013F, 0.0F, N), PartPose.offsetAndRotation(15.55F, -47.1F, 52.575F, -0.0263F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(60, 320).addBox(-7.425F, -1.2298F, 0.0F, 14.85F, 2.4597F, 0.0F, N), PartPose.offsetAndRotation(-14.95F, -50.1F, 52.575F, -0.4636F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(90, 320).addBox(-7.425F, -1.2298F, 0.0F, 14.85F, 2.4597F, 0.0F, N), PartPose.offsetAndRotation(14.95F, -50.1F, 52.575F, -0.4636F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(120, 320).addBox(-7.425F, -1.2649F, 0.0F, 14.85F, 2.5298F, 0.0F, N), PartPose.offsetAndRotation(-13.2F, -51.6F, 52.575F, -1.249F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(150, 320).addBox(-7.425F, -1.2649F, 0.0F, 14.85F, 2.5298F, 0.0F, N), PartPose.offsetAndRotation(13.2F, -51.6F, 52.575F, -1.8925F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(180, 221).addBox(-7.425F, -6.0033F, 0.0F, 14.85F, 12.0067F, 0.0F, N), PartPose.offsetAndRotation(-6.0F, -52.2F, 52.575F, -1.5375F, 1.5708F, 0.0F));
    }

    private static void body2(PartDefinition root) {
        PartDefinition body = root.getChild("body");
        body.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(210, 221).addBox(-7.425F, -6.0033F, 0.0F, 14.85F, 12.0067F, 0.0F, N), PartPose.offsetAndRotation(6.0F, -52.2F, 52.575F, -1.6041F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(56, 344).addBox(-2.0427F, -0.7631F, 0.0F, 3.8013F, 1.5293F, 0.0F, N), PartPose.offsetAndRotation(-15.25F, -46.95F, 60.7F, 1.9807F, -0.0008F, 1.599F));
        body.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(64, 344).addBox(-1.7586F, -0.7631F, 0.0F, 3.8013F, 1.5293F, 0.0F, N), PartPose.offsetAndRotation(15.25F, -46.95F, 60.7F, 1.9807F, 0.0008F, -1.599F));
        body.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(485, 345).addBox(-1.364F, -0.8075F, 0.0F, 2.728F, 1.6149F, 0.0F, N), PartPose.offsetAndRotation(-14.65F, -49.8F, 60.7F, 2.0926F, 0.0F, 2.0344F));
        body.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(491, 345).addBox(-1.364F, -0.8075F, 0.0F, 2.728F, 1.6149F, 0.0F, N), PartPose.offsetAndRotation(14.65F, -49.8F, 60.7F, 2.0926F, 0.0F, -2.0344F));
        body.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(497, 345).addBox(-1.4546F, -0.7962F, 0.0F, 2.9093F, 1.5925F, 0.0F, N), PartPose.offsetAndRotation(-12.9F, -51.3F, 60.7F, 2.0676F, 0.0F, 2.8198F));
        body.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(503, 345).addBox(-1.4546F, -0.7962F, 0.0F, 2.9093F, 1.5925F, 0.0F, N), PartPose.offsetAndRotation(12.9F, -51.3F, 60.7F, 2.0676F, 0.0F, -2.8198F));
        body.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(102, 339).addBox(-5.8634F, -0.7635F, 0.0F, 12.0067F, 1.531F, 0.0F, N), PartPose.offsetAndRotation(-5.85F, -51.9F, 60.7F, 1.9816F, 0.0003F, 3.1076F));
        body.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(127, 339).addBox(-6.1433F, -0.7635F, 0.0F, 12.0067F, 1.531F, 0.0F, N), PartPose.offsetAndRotation(5.85F, -51.9F, 60.7F, 1.9816F, -0.0003F, -3.1076F));
        body.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(148, 305).addBox(-15.0F, -1.6F, 0.0F, 30.0F, 3.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -46.8F, 61.4F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(277, 313).addBox(-14.9F, -1.1F, 0.0F, 29.8F, 2.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -49.5F, 61.4F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(248, 55).addBox(-15.9F, -12.7062F, 0.0F, 31.8F, 25.4126F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -32.6969F, 61.5F, 3.1101F, 0.0F, 3.1416F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(58, 330).addBox(-14.5F, -20.2F, -62.0F, 29.0F, 1.4F, 0.0F, N)
            .texOffs(133, 347).addBox(-13.6F, -51.2F, -60.4F, 27.2F, 0.8F, 0.0F, N)
            .texOffs(234, 347).addBox(-11.2F, -51.6F, -60.4F, 22.4F, 0.4F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(45, 346).addBox(-0.813F, -0.7011F, 0.0F, 1.6261F, 1.4021F, 0.0F, N), PartPose.offsetAndRotation(-14.95F, -19.5F, -61.4F, -0.0548F, 0.8761F, 0.0F));
        body_detail.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(49, 346).addBox(-0.813F, -0.7011F, 0.0F, 1.6261F, 1.4021F, 0.0F, N), PartPose.offsetAndRotation(14.95F, -19.5F, -61.4F, -0.0548F, -0.8761F, 0.0F));
        body_detail.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(20, 346).addBox(-1.1391F, -0.7017F, 0.0F, 2.2783F, 1.4034F, 0.0F, N), PartPose.offsetAndRotation(-15.7F, -19.5F, -59.7F, -0.0695F, 1.3473F, 0.0F));
        body_detail.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(25, 346).addBox(-1.1391F, -0.7017F, 0.0F, 2.2783F, 1.4034F, 0.0F, N), PartPose.offsetAndRotation(15.7F, -19.5F, -59.7F, -0.0695F, -1.3473F, 0.0F));
        body_detail.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(200, 339).addBox(-5.95F, -0.7018F, 0.0F, 11.9F, 1.4036F, 0.0F, N), PartPose.offsetAndRotation(-15.95F, -19.5F, -52.65F, -0.0713F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(224, 339).addBox(-5.95F, -0.7018F, 0.0F, 11.9F, 1.4036F, 0.0F, N), PartPose.offsetAndRotation(15.95F, -19.5F, -52.65F, -0.0713F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(296, 339).addBox(-5.95F, -0.7018F, 0.0F, 11.9F, 1.4036F, 0.0F, N), PartPose.offsetAndRotation(-15.95F, -19.5F, -40.75F, -0.0713F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(320, 339).addBox(-5.95F, -0.7018F, 0.0F, 11.9F, 1.4036F, 0.0F, N), PartPose.offsetAndRotation(15.95F, -19.5F, -40.75F, -0.0713F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(392, 339).addBox(-5.95F, -0.7018F, 0.0F, 11.9F, 1.4036F, 0.0F, N), PartPose.offsetAndRotation(-15.95F, -19.5F, -28.85F, -0.0713F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(416, 339).addBox(-5.95F, -0.7018F, 0.0F, 11.9F, 1.4036F, 0.0F, N), PartPose.offsetAndRotation(15.95F, -19.5F, -28.85F, -0.0713F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(488, 339).addBox(-5.95F, -0.7018F, 0.0F, 11.9F, 1.4036F, 0.0F, N), PartPose.offsetAndRotation(-15.95F, -19.5F, -16.95F, -0.0713F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(0, 340).addBox(-5.95F, -0.7018F, 0.0F, 11.9F, 1.4036F, 0.0F, N), PartPose.offsetAndRotation(15.95F, -19.5F, -16.95F, -0.0713F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(72, 341).addBox(-5.95F, -0.7018F, 0.0F, 11.9F, 1.4036F, 0.0F, N), PartPose.offsetAndRotation(-15.95F, -19.5F, -5.05F, -0.0713F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(96, 341).addBox(-5.95F, -0.7018F, 0.0F, 11.9F, 1.4036F, 0.0F, N), PartPose.offsetAndRotation(15.95F, -19.5F, -5.05F, -0.0713F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(168, 341).addBox(-5.95F, -0.7018F, 0.0F, 11.9F, 1.4036F, 0.0F, N), PartPose.offsetAndRotation(-15.95F, -19.5F, 6.85F, -0.0713F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(192, 341).addBox(-5.95F, -0.7018F, 0.0F, 11.9F, 1.4036F, 0.0F, N), PartPose.offsetAndRotation(15.95F, -19.5F, 6.85F, -0.0713F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(264, 341).addBox(-5.95F, -0.7018F, 0.0F, 11.9F, 1.4036F, 0.0F, N), PartPose.offsetAndRotation(-15.95F, -19.5F, 18.75F, -0.0713F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(288, 341).addBox(-5.95F, -0.7018F, 0.0F, 11.9F, 1.4036F, 0.0F, N), PartPose.offsetAndRotation(15.95F, -19.5F, 18.75F, -0.0713F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(360, 341).addBox(-5.95F, -0.7018F, 0.0F, 11.9F, 1.4036F, 0.0F, N), PartPose.offsetAndRotation(-15.95F, -19.5F, 30.65F, -0.0713F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(384, 341).addBox(-5.95F, -0.7018F, 0.0F, 11.9F, 1.4036F, 0.0F, N), PartPose.offsetAndRotation(15.95F, -19.5F, 30.65F, -0.0713F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(456, 341).addBox(-5.95F, -0.7018F, 0.0F, 11.9F, 1.4036F, 0.0F, N), PartPose.offsetAndRotation(-15.95F, -19.5F, 42.55F, -0.0713F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(480, 341).addBox(-5.95F, -0.7018F, 0.0F, 11.9F, 1.4036F, 0.0F, N), PartPose.offsetAndRotation(15.95F, -19.5F, 42.55F, -0.0713F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(48, 342).addBox(-5.95F, -0.7018F, 0.0F, 11.9F, 1.4036F, 0.0F, N), PartPose.offsetAndRotation(-15.95F, -19.5F, 54.45F, -0.0713F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(72, 343).addBox(-5.95F, -0.7018F, 0.0F, 11.9F, 1.4036F, 0.0F, N), PartPose.offsetAndRotation(15.95F, -19.5F, 54.45F, -0.0713F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(53, 346).addBox(-0.872F, -0.7016F, 0.0F, 1.7439F, 1.4031F, 0.0F, N), PartPose.offsetAndRotation(-15.65F, -19.5F, 61.2F, 3.0748F, 1.212F, -3.1416F));
        body_detail.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(57, 346).addBox(-0.872F, -0.7016F, 0.0F, 1.7439F, 1.4031F, 0.0F, N), PartPose.offsetAndRotation(15.65F, -19.5F, 61.2F, 3.0748F, -1.212F, 3.1416F));
        body_detail.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(398, 329).addBox(-15.4F, -0.7F, 0.0F, 30.8F, 1.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -19.5F, 62.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(381, 331).addBox(-12.7267F, -0.3F, -0.3F, 25.4534F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(15.5231F, -32.7F, -60.8F, -1.5708F, 0.0629F, 1.5553F));
        body_detail.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(0, 332).addBox(-12.7267F, -0.3F, -0.3F, 25.4534F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.5231F, -32.7F, -60.8F, -1.5708F, 0.0629F, 1.5863F));
        body_detail.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(367, 333).addBox(-12.7063F, -0.6969F, 0.0F, 25.4126F, 1.3938F, 0.0F, N), PartPose.offsetAndRotation(15.2031F, -32.7F, 61.6F, -3.1416F, -0.0315F, 1.5708F));
        body_detail.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(106, 333).addBox(-12.7078F, -0.3F, -0.3F, 25.4156F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(15.5231F, -32.7F, 61.6F, -1.5708F, -0.0315F, 1.5553F));
        body_detail.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(418, 333).addBox(-12.7063F, -0.6969F, 0.0F, 25.4126F, 1.3938F, 0.0F, N), PartPose.offsetAndRotation(-15.2031F, -32.7F, 61.6F, -3.1416F, -0.0315F, 1.5708F));
        body_detail.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(212, 333).addBox(-12.7078F, -0.3F, -0.3F, 25.4156F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.5231F, -32.7F, 61.6F, -1.5708F, -0.0315F, 1.5863F));
        body_detail.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(77, 347).addBox(-13.8F, -0.4F, 0.0F, 27.6F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -51.0F, 61.4F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(188, 347).addBox(-11.4F, -0.2667F, 0.0F, 22.8F, 0.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -51.5333F, 61.4F, 3.1416F, 0.0F, 3.1416F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(0, 246).addBox(0.0F, -51.2F, -61.6F, 13.4F, 5.8F, 2.0F, NSEDU)
            .texOffs(31, 246).addBox(-13.4F, -51.2F, -61.6F, 13.4F, 5.8F, 2.0F, NSWDU)
            .texOffs(274, 282).addBox(-10.0F, -18.6F, -62.5F, 20.0F, 5.0F, 0.7F, CubeDeformation.NONE)
            .texOffs(152, 313).addBox(-2.6F, -17.4F, -62.75F, 5.2F, 2.6F, 0.45F, NWEDU)
            .texOffs(264, 294).addBox(9.2F, -13.4F, -62.5F, 5.6F, 4.8F, 1.1F, CubeDeformation.NONE)
            .texOffs(500, 206).addBox(15.9F, -46.8F, -65.4F, 2.6F, 9.4F, 1.6F, CubeDeformation.NONE)
            .texOffs(447, 275).addBox(16.15F, -46.4F, -63.85F, 2.1F, 5.8F, 0.2F, SWEDU)
            .texOffs(140, 323).addBox(16.15F, -40.2F, -63.85F, 2.1F, 2.4F, 0.2F, SWEDU)
            .texOffs(278, 294).addBox(-14.8F, -13.4F, -62.5F, 5.6F, 4.8F, 1.1F, CubeDeformation.NONE)
            .texOffs(495, 217).addBox(-18.5F, -46.8F, -65.4F, 2.6F, 9.4F, 1.6F, CubeDeformation.NONE)
            .texOffs(81, 276).addBox(-18.25F, -46.4F, -63.85F, 2.1F, 5.8F, 0.2F, SWEDU)
            .texOffs(170, 323).addBox(-18.25F, -40.2F, -63.85F, 2.1F, 2.4F, 0.2F, SWEDU)
            .texOffs(362, 261).addBox(0.0F, -8.0F, -63.4F, 13.6F, 4.2F, 2.0F, NSEDU)
            .texOffs(394, 261).addBox(-13.6F, -8.0F, -63.4F, 13.6F, 4.2F, 2.0F, NSWDU)
            .texOffs(491, 309).addBox(-3.4F, -12.8F, -62.5F, 6.8F, 3.6F, 0.3F, NWEDU)
            .texOffs(126, 313).addBox(-3.0F, -12.4F, -62.7F, 6.0F, 2.8F, 0.4F, NWEDU)
            .texOffs(62, 246).addBox(0.0F, -16.0F, 61.8F, 11.0F, 6.4F, 0.9F, SU)
            .texOffs(86, 246).addBox(0.0F, -22.4F, 61.8F, 11.0F, 6.4F, 0.9F, SD)
            .texOffs(110, 246).addBox(-11.0F, -16.0F, 61.8F, 11.0F, 6.4F, 0.9F, SU)
            .texOffs(134, 246).addBox(-11.0F, -22.4F, 61.8F, 11.0F, 6.4F, 0.9F, SD)
            .texOffs(69, 313).addBox(-3.4F, -27.3F, 62.3F, 6.8F, 3.4F, 0.3F, CubeDeformation.NONE)
            .texOffs(139, 313).addBox(-3.0F, -26.9F, 62.4F, 6.0F, 2.6F, 0.4F, SWEDU)
            .texOffs(426, 261).addBox(0.0F, -8.2F, 61.6F, 13.6F, 4.4F, 1.8F, NSEDU)
            .texOffs(0, 262).addBox(-13.6F, -8.2F, 61.6F, 13.6F, 4.4F, 1.8F, NSWDU)
            .texOffs(379, 120).addBox(12.2F, -25.0F, 61.6F, 3.0F, 15.8F, 1.0F, CubeDeformation.NONE)
            .texOffs(480, 304).addBox(12.4F, -20.2F, 62.0F, 2.6F, 3.6F, 0.95F, SWEDU)
            .texOffs(387, 120).addBox(-15.2F, -25.0F, 61.6F, 3.0F, 15.8F, 1.0F, SWEDU)
            .texOffs(504, 304).addBox(-15.0F, -20.2F, 62.0F, 2.6F, 3.6F, 0.95F, SWEDU)
            .texOffs(208, 305).addBox(-11.0F, -8.0F, -41.0F, 22.0F, 2.0F, 2.0F, NSWEU)
            .texOffs(256, 305).addBox(-11.0F, -8.0F, 35.0F, 22.0F, 2.0F, 2.0F, NSWEU)
            .texOffs(472, 238).addBox(4.5F, -14.5F, -60.6F, 10.3F, 6.5F, 2.0F, NSU)
            .texOffs(322, 244).addBox(4.5F, -21.0F, -60.6F, 10.3F, 6.5F, 2.0F, NSED)
            .texOffs(347, 244).addBox(-6.0F, -14.5F, -60.6F, 10.5F, 6.5F, 2.0F, NSWU)
            .texOffs(372, 244).addBox(-6.0F, -21.0F, -60.6F, 10.5F, 6.5F, 2.0F, NSWD)
            .texOffs(31, 262).addBox(4.5F, -21.6F, -59.6F, 10.3F, 2.4F, 4.2F, NSEDU)
            .texOffs(61, 262).addBox(-6.0F, -21.6F, -59.6F, 10.5F, 2.4F, 4.2F, NSWDU)
            .texOffs(480, 294).addBox(6.6F, -23.0F, -57.6F, 6.8F, 1.6F, 2.6F, NSWED)
            .texOffs(376, 221).addBox(7.0F, -14.4F, -51.6F, 6.0F, 6.2F, 6.0F, SWD)
            .texOffs(356, 120).addBox(4.6F, -24.0F, -43.4F, 10.4F, 15.8F, 0.8F, NSWED)
            .texOffs(494, 63).addBox(-4.6F, -21.8F, -58.0F, 3.6F, 13.6F, 3.4F, NSWED)
            .texOffs(400, 234).addBox(7.3F, -15.3F, -31.8F, 2.0F, 7.1F, 2.4F, NSWED)
            .texOffs(409, 234).addBox(-9.3F, -15.3F, -31.8F, 2.0F, 7.1F, 2.4F, NSWED)
            .texOffs(418, 234).addBox(7.3F, -15.3F, -15.8F, 2.0F, 7.1F, 2.4F, NSWED)
            .texOffs(427, 234).addBox(-9.3F, -15.3F, -15.8F, 2.0F, 7.1F, 2.4F, NSWED)
            .texOffs(436, 234).addBox(7.3F, -15.3F, 0.2F, 2.0F, 7.1F, 2.4F, NSWED)
            .texOffs(445, 234).addBox(-9.3F, -15.3F, 0.2F, 2.0F, 7.1F, 2.4F, NSWED)
            .texOffs(454, 234).addBox(7.3F, -15.3F, 16.2F, 2.0F, 7.1F, 2.4F, NSWED)
            .texOffs(463, 234).addBox(-9.3F, -15.3F, 16.2F, 2.0F, 7.1F, 2.4F, NSWED)
            .texOffs(104, 120).addBox(0.0F, -15.4F, 41.0F, 15.0F, 7.2F, 9.75F, ND)
            .texOffs(276, 102).addBox(0.0F, -15.4F, 50.75F, 15.0F, 7.2F, 9.85F, S)
            .texOffs(154, 120).addBox(-15.0F, -15.4F, 41.0F, 15.0F, 7.2F, 9.75F, ND)
            .texOffs(326, 102).addBox(-15.0F, -15.4F, 50.75F, 15.0F, 7.2F, 9.85F, S)
            .texOffs(434, 55).addBox(0.0F, -27.0F, 48.0F, 15.0F, 11.6F, 12.6F, NSED)
            .texOffs(434, 80).addBox(-15.0F, -27.0F, 48.0F, 15.0F, 11.6F, 12.6F, NSWD), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(240, 28).addBox(-61.9334F, -17.2687F, 0.0F, 123.6F, 26.4032F, 0.0F, N), PartPose.offsetAndRotation(15.324F, -28.1264F, 0.3333F, -0.0155F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(0, 55).addBox(-61.6666F, -17.2687F, 0.0F, 123.6F, 26.4032F, 0.0F, N), PartPose.offsetAndRotation(-15.324F, -28.1264F, 0.3333F, -0.0155F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(188, 234).addBox(-11.7014F, -5.4F, 0.0F, 23.4028F, 10.8F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -32.8969F, -50.6F, -1.5708F, 0.0F, 1.5553F));
        trim.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(346, 182).addBox(-11.7014F, -6.2F, 0.0F, 23.4028F, 12.4F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -32.8969F, -37.8F, -1.5708F, 0.0F, 1.5553F));
        trim.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(393, 182).addBox(-11.7014F, -6.2F, 0.0F, 23.4028F, 12.4F, 0.0F, N), PartPose.offsetAndRotation(-15.5F, -32.8969F, -37.8F, 1.5708F, 0.0F, 1.5863F));
        trim.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(281, 137).addBox(-11.7014F, -7.2F, 0.0F, 23.4028F, 14.4F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -32.8969F, -23.2F, -1.5708F, 0.0F, 1.5553F));
        trim.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(328, 137).addBox(-11.7014F, -7.2F, 0.0F, 23.4028F, 14.4F, 0.0F, N), PartPose.offsetAndRotation(-15.5F, -32.8969F, -23.2F, 1.5708F, 0.0F, 1.5863F));
        trim.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(26, 138).addBox(-11.7014F, -7.2F, 0.0F, 23.4028F, 14.4F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -32.8969F, -7.6F, -1.5708F, 0.0F, 1.5553F));
        trim.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(375, 139).addBox(-11.7014F, -7.2F, 0.0F, 23.4028F, 14.4F, 0.0F, N), PartPose.offsetAndRotation(-15.5F, -32.8969F, -7.6F, 1.5708F, 0.0F, 1.5863F));
        trim.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(422, 139).addBox(-11.7014F, -7.2F, 0.0F, 23.4028F, 14.4F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -32.8969F, 8.0F, -1.5708F, 0.0F, 1.5553F));
        trim.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(281, 152).addBox(-11.7014F, -7.2F, 0.0F, 23.4028F, 14.4F, 0.0F, N), PartPose.offsetAndRotation(-15.5F, -32.8969F, 8.0F, 1.5708F, 0.0F, 1.5863F));
        trim.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(461, 255).addBox(-11.7014F, -3.3F, 0.0F, 23.4028F, 6.6F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -32.8969F, 19.7F, -1.5708F, 0.0F, 1.5553F));
        trim.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(315, 261).addBox(-11.7014F, -3.3F, 0.0F, 23.4028F, 6.6F, 0.0F, N), PartPose.offsetAndRotation(-15.5F, -32.8969F, 19.7F, 1.5708F, 0.0F, 1.5863F));
        trim.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(275, 244).addBox(-11.7014F, -4.3F, 0.0F, 23.4028F, 8.6F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -32.8969F, 28.1F, -1.5708F, 0.0F, 1.5553F));
        trim.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(0, 234).addBox(-11.7014F, -6.0F, 0.0F, 23.4028F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -32.8969F, 39.6F, -1.5708F, 0.0F, 1.5553F));
        trim.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(47, 234).addBox(-11.7014F, -6.0F, 0.0F, 23.4028F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-15.5F, -32.8969F, 39.6F, 1.5708F, 0.0F, 1.5863F));
        trim.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(94, 234).addBox(-11.7014F, -5.9F, 0.0F, 23.4028F, 11.8F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -32.8969F, 52.7F, -1.5708F, 0.0F, 1.5553F));
        trim.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(141, 234).addBox(-11.7014F, -5.9F, 0.0F, 23.4028F, 11.8F, 0.0F, N), PartPose.offsetAndRotation(-15.5F, -32.8969F, 52.7F, 1.5708F, 0.0F, 1.5863F));
        trim.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(396, 313).addBox(-11.7569F, -1.049F, 0.0F, 23.4925F, 2.5976F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -32.8969F, -58.25F, 1.5708F, -0.0427F, -1.5863F));
        trim.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(443, 313).addBox(-11.7356F, -1.049F, 0.0F, 23.4925F, 2.5976F, 0.0F, N), PartPose.offsetAndRotation(-15.5F, -32.8969F, -58.25F, 1.5708F, 0.0427F, 1.5863F));
        trim.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(312, 55).addBox(-15.1F, -12.7251F, 0.0F, 30.2F, 25.4503F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -32.6925F, -60.6802F, -0.0629F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(373, 55).addBox(-15.1F, -12.7063F, 0.0F, 30.2F, 25.4126F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -32.6962F, 61.4801F, 3.1101F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-59.9F, -15.3F, 0.0F, 119.8F, 30.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -49.4F, 0.5F, 1.5708F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(0, 300).addBox(-59.9F, -2.1F, 0.0F, 119.8F, 4.2F, 0.0F, N), PartPose.offsetAndRotation(15.2F, -47.5F, 0.5F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(330, 309).addBox(-41.6F, -48.8F, -15.12F, 11.2F, 3.2F, 0.24F, SWEU)
            .texOffs(353, 309).addBox(-23.6F, -48.8F, -15.12F, 11.2F, 3.2F, 0.24F, SWEU)
            .texOffs(376, 309).addBox(-5.6F, -48.8F, -15.12F, 11.2F, 3.2F, 0.24F, SWEU)
            .texOffs(399, 309).addBox(12.4F, -48.8F, -15.12F, 11.2F, 3.2F, 0.24F, SWEU)
            .texOffs(422, 309).addBox(30.4F, -48.8F, -15.12F, 11.2F, 3.2F, 0.24F, SWEU)
            .texOffs(445, 309).addBox(-41.6F, -48.8F, 14.88F, 11.2F, 3.2F, 0.24F, NWEU)
            .texOffs(468, 309).addBox(-23.6F, -48.8F, 14.88F, 11.2F, 3.2F, 0.24F, NWEU)
            .texOffs(0, 313).addBox(-5.6F, -48.8F, 14.88F, 11.2F, 3.2F, 0.24F, NWEU)
            .texOffs(23, 313).addBox(12.4F, -48.8F, 14.88F, 11.2F, 3.2F, 0.24F, NWEU)
            .texOffs(46, 313).addBox(30.4F, -48.8F, 14.88F, 11.2F, 3.2F, 0.24F, NWEU)
            .texOffs(204, 322).addBox(-11.0F, -54.4F, -11.6F, 11.0F, 2.0F, 0.3F, NWDU)
            .texOffs(227, 322).addBox(0.0F, -54.4F, -11.6F, 11.0F, 2.0F, 0.3F, NEDU)
            .texOffs(250, 322).addBox(-11.0F, -54.4F, 11.3F, 11.0F, 2.0F, 0.3F, SWDU)
            .texOffs(273, 322).addBox(0.0F, -54.4F, 11.3F, 11.0F, 2.0F, 0.3F, SEDU)
            .texOffs(440, 182).addBox(-48.6F, -16.4F, -15.4F, 17.2F, 8.2F, 4.8F, CubeDeformation.NONE)
            .texOffs(346, 195).addBox(27.4F, -16.4F, -15.4F, 17.2F, 8.2F, 4.8F, CubeDeformation.NONE)
            .texOffs(390, 195).addBox(-48.6F, -16.4F, 10.6F, 17.2F, 8.2F, 4.8F, CubeDeformation.NONE)
            .texOffs(434, 195).addBox(32.8F, -16.4F, 10.6F, 11.8F, 8.2F, 4.8F, CubeDeformation.NONE)
            .texOffs(98, 313).addBox(-53.2F, -18.55F, -13.7F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(112, 313).addBox(-53.2F, -18.55F, -7.3F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(34, 323).addBox(-35.0F, -43.4F, -2.7F, 2.0F, 2.2F, 0.6F, NSWEU)
            .texOffs(40, 323).addBox(-25.6F, -43.4F, -2.7F, 2.0F, 2.2F, 0.6F, NSWEU)
            .texOffs(46, 323).addBox(-16.2F, -43.4F, -2.7F, 2.0F, 2.2F, 0.6F, NSWEU)
            .texOffs(52, 323).addBox(-6.8F, -43.4F, -2.7F, 2.0F, 2.2F, 0.6F, NSWEU)
            .texOffs(58, 323).addBox(2.6F, -43.4F, -2.7F, 2.0F, 2.2F, 0.6F, NSWEU)
            .texOffs(64, 323).addBox(12.0F, -43.4F, -2.7F, 2.0F, 2.2F, 0.6F, NSWEU)
            .texOffs(70, 323).addBox(21.4F, -43.4F, -2.7F, 2.0F, 2.2F, 0.6F, NSWU)
            .texOffs(76, 323).addBox(30.8F, -43.4F, -2.7F, 2.0F, 2.2F, 0.6F, NSWEU)
            .texOffs(82, 323).addBox(-35.0F, -43.4F, 2.1F, 2.0F, 2.2F, 0.6F, NSWEU)
            .texOffs(88, 323).addBox(-25.6F, -43.4F, 2.1F, 2.0F, 2.2F, 0.6F, NSWEU)
            .texOffs(94, 323).addBox(-16.2F, -43.4F, 2.1F, 2.0F, 2.2F, 0.6F, NSWEU)
            .texOffs(100, 323).addBox(-6.8F, -43.4F, 2.1F, 2.0F, 2.2F, 0.6F, NSWEU)
            .texOffs(106, 323).addBox(2.6F, -43.4F, 2.1F, 2.0F, 2.2F, 0.6F, NSWEU)
            .texOffs(112, 323).addBox(12.0F, -43.4F, 2.1F, 2.0F, 2.2F, 0.6F, NSWEU)
            .texOffs(118, 323).addBox(21.4F, -43.4F, 2.1F, 2.0F, 2.2F, 0.6F, NSWU)
            .texOffs(124, 323).addBox(30.8F, -43.4F, 2.1F, 2.0F, 2.2F, 0.6F, NSWEU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(240, 300).addBox(-59.9F, -2.1F, 0.0F, 119.8F, 4.2F, 0.0F, N), PartPose.offsetAndRotation(-15.2F, -47.5F, 0.5F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(316, 282).addBox(-6.5F, -2.9F, 0.0F, 13.0F, 5.8001F, 0.0F, N), PartPose.offsetAndRotation(16.1F, -15.8997F, -52.1F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(342, 282).addBox(-6.5F, -2.9F, 0.0F, 13.0F, 5.8001F, 0.0F, N), PartPose.offsetAndRotation(-16.1F, -15.8997F, -52.1F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(368, 282).addBox(-6.5F, -2.9F, 0.0F, 13.0F, 5.8001F, 0.0F, N), PartPose.offsetAndRotation(16.1F, -15.8997F, -39.1F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(394, 282).addBox(-6.5F, -2.9F, 0.0F, 13.0F, 5.8001F, 0.0F, N), PartPose.offsetAndRotation(-16.1F, -15.8997F, -39.1F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(420, 282).addBox(-6.5F, -2.9F, 0.0F, 13.0F, 5.8001F, 0.0F, N), PartPose.offsetAndRotation(16.1F, -15.8997F, -26.1F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(446, 282).addBox(-6.5F, -2.9F, 0.0F, 13.0F, 5.8001F, 0.0F, N), PartPose.offsetAndRotation(-16.1F, -15.8997F, -26.1F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(472, 282).addBox(-6.5F, -2.9F, 0.0F, 13.0F, 5.8001F, 0.0F, N), PartPose.offsetAndRotation(16.1F, -15.8997F, -13.1F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(0, 283).addBox(-6.5F, -2.9F, 0.0F, 13.0F, 5.8001F, 0.0F, N), PartPose.offsetAndRotation(-16.1F, -15.8997F, -13.1F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(26, 283).addBox(-6.5F, -2.9F, 0.0F, 13.0F, 5.8001F, 0.0F, N), PartPose.offsetAndRotation(16.1F, -15.8997F, -0.1F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(52, 283).addBox(-6.5F, -2.9F, 0.0F, 13.0F, 5.8001F, 0.0F, N), PartPose.offsetAndRotation(-16.1F, -15.8997F, -0.1F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(78, 288).addBox(-6.5F, -2.9F, 0.0F, 13.0F, 5.8001F, 0.0F, N), PartPose.offsetAndRotation(16.1F, -15.8997F, 12.9F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(104, 288).addBox(-6.5F, -2.9F, 0.0F, 13.0F, 5.8001F, 0.0F, N), PartPose.offsetAndRotation(-16.1F, -15.8997F, 12.9F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(130, 288).addBox(-6.5F, -2.9F, 0.0F, 13.0F, 5.8001F, 0.0F, N), PartPose.offsetAndRotation(16.1F, -15.8997F, 25.9F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(156, 288).addBox(-6.5F, -2.9F, 0.0F, 13.0F, 5.8001F, 0.0F, N), PartPose.offsetAndRotation(-16.1F, -15.8997F, 25.9F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(338, 337).addBox(-6.5F, -0.7661F, 0.0F, 13.0F, 1.5321F, 0.0F, N), PartPose.offsetAndRotation(15.7803F, -5.8594F, 38.9F, 0.4182F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(364, 337).addBox(-6.5F, -0.7661F, 0.0F, 13.0F, 1.5321F, 0.0F, N), PartPose.offsetAndRotation(-15.7803F, -5.8594F, 38.9F, 0.4182F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(403, 268).addBox(-6.5F, -3.1998F, 0.0F, 13.0F, 6.3995F, 0.0F, N), PartPose.offsetAndRotation(16.1F, -9.7998F, 38.9F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(429, 268).addBox(-6.5F, -3.1998F, 0.0F, 13.0F, 6.3995F, 0.0F, N), PartPose.offsetAndRotation(-16.1F, -9.7998F, 38.9F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(182, 288).addBox(-6.5F, -2.9F, 0.0F, 13.0F, 5.8001F, 0.0F, N), PartPose.offsetAndRotation(16.1F, -15.8997F, 38.9F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(208, 288).addBox(-6.5F, -2.9F, 0.0F, 13.0F, 5.8001F, 0.0F, N), PartPose.offsetAndRotation(-16.1F, -15.8997F, 38.9F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(442, 337).addBox(-6.5F, -0.7661F, 0.0F, 13.0F, 1.5321F, 0.0F, N), PartPose.offsetAndRotation(15.7803F, -5.8594F, 51.9F, 0.4182F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(468, 337).addBox(-6.5F, -0.7661F, 0.0F, 13.0F, 1.5321F, 0.0F, N), PartPose.offsetAndRotation(-15.7803F, -5.8594F, 51.9F, 0.4182F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(0, 269).addBox(-6.5F, -3.1998F, 0.0F, 13.0F, 6.3995F, 0.0F, N), PartPose.offsetAndRotation(16.1F, -9.7998F, 51.9F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(26, 269).addBox(-6.5F, -3.1998F, 0.0F, 13.0F, 6.3995F, 0.0F, N), PartPose.offsetAndRotation(-16.1F, -9.7998F, 51.9F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(234, 288).addBox(-6.5F, -2.9F, 0.0F, 13.0F, 5.8001F, 0.0F, N), PartPose.offsetAndRotation(16.1F, -15.8997F, 51.9F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(260, 288).addBox(-6.5F, -2.9F, 0.0F, 13.0F, 5.8001F, 0.0F, N), PartPose.offsetAndRotation(-16.1F, -15.8997F, 51.9F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(61, 346).addBox(-1.0F, -0.7661F, 0.0F, 2.0F, 1.5321F, 0.0F, N), PartPose.offsetAndRotation(15.7803F, -5.8594F, 59.4F, 0.4182F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(65, 346).addBox(-1.0F, -0.7661F, 0.0F, 2.0F, 1.5321F, 0.0F, N), PartPose.offsetAndRotation(-15.7803F, -5.8594F, 59.4F, 0.4182F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(148, 343).addBox(-3.1998F, -1.0F, 0.0F, 6.3995F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(16.1F, -9.7998F, 59.4F, -1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(161, 343).addBox(-3.1998F, -1.0F, 0.0F, 6.3995F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-16.1F, -9.7998F, 59.4F, 1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(274, 343).addBox(-2.9001F, -1.0F, 0.0F, 5.8001F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(16.1F, -15.8997F, 59.4F, -1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(286, 343).addBox(-2.9001F, -1.0F, 0.0F, 5.8001F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-16.1F, -15.8997F, 59.4F, 1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(436, 275).addBox(-1.4F, -2.1F, -1.3F, 2.8F, 4.2F, 2.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.8F, -5.9F, -61.3F, 0.0F, -0.4189F, 0.0F));
        trim.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(48, 276).addBox(-1.4F, -2.1F, -1.3F, 2.8F, 4.2F, 2.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.8F, -5.9F, -61.3F, 0.0F, 0.4189F, 0.0F));
        trim.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(86, 276).addBox(-18.5F, -2.55F, 0.0F, 37.0F, 5.1F, 0.0F, N), PartPose.offsetAndRotation(-15.65F, -25.9F, -53.25F, 1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(86, 282).addBox(-18.5F, -2.55F, 0.0F, 37.0F, 5.1F, 0.0F, N), PartPose.offsetAndRotation(-15.65F, -25.9F, -47.95F, 1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(500, 182).addBox(-15.9F, 45.2F, -6.4F, 4.9F, 10.8F, 1.0F, CubeDeformation.NONE)
            .texOffs(275, 234).addBox(-15.9F, -32.4F, -6.4F, 4.9F, 8.6F, 1.0F, CubeDeformation.NONE)
            .texOffs(236, 120).addBox(0.0F, 0.0F, -55.0F, 11.4F, 13.0F, 3.2F, NEU)
            .texOffs(266, 120).addBox(0.0F, -13.0F, -55.0F, 11.4F, 13.0F, 3.2F, NED)
            .texOffs(296, 120).addBox(-11.4F, 0.0F, -55.0F, 11.4F, 13.0F, 3.2F, NWU)
            .texOffs(326, 120).addBox(-11.4F, -13.0F, -55.0F, 11.4F, 13.0F, 3.2F, NWD)
            .texOffs(400, 221).addBox(0.0F, 0.0F, -55.6F, 10.4F, 12.0F, 0.6F, NEU)
            .texOffs(422, 221).addBox(0.0F, -12.0F, -55.6F, 10.4F, 12.0F, 0.6F, NED)
            .texOffs(444, 221).addBox(-10.4F, 0.0F, -55.6F, 10.4F, 12.0F, 0.6F, NWU)
            .texOffs(466, 221).addBox(-10.4F, -12.0F, -55.6F, 10.4F, 12.0F, 0.6F, NWD)
            .texOffs(240, 221).addBox(0.0F, -46.0F, -54.0F, 10.0F, 10.0F, 2.2F, NEU)
            .texOffs(265, 221).addBox(0.0F, -56.0F, -54.0F, 10.0F, 10.0F, 2.2F, NED)
            .texOffs(326, 221).addBox(-10.0F, -46.0F, -54.0F, 10.0F, 10.0F, 2.2F, NWU)
            .texOffs(351, 221).addBox(-10.0F, -56.0F, -54.0F, 10.0F, 10.0F, 2.2F, NWD)
            .texOffs(290, 232).addBox(0.0F, -46.0F, -54.5F, 8.8F, 9.0F, 0.5F, NEU)
            .texOffs(309, 234).addBox(0.0F, -55.0F, -54.5F, 8.8F, 9.0F, 0.5F, NED)
            .texOffs(328, 234).addBox(-8.8F, -46.0F, -54.5F, 8.8F, 9.0F, 0.5F, NWU)
            .texOffs(347, 234).addBox(-8.8F, -55.0F, -54.5F, 8.8F, 9.0F, 0.5F, NWD)
            .texOffs(290, 222).addBox(-5.4F, 33.6F, -52.9F, 10.8F, 8.8F, 0.9F, NWEDU)
            .texOffs(252, 245).addBox(-4.6F, 34.4F, -53.3F, 9.2F, 7.2F, 0.5F, NWEDU)
            .texOffs(488, 228).addBox(-5.4F, -28.4F, -52.9F, 10.8F, 8.8F, 0.9F, NWEDU)
            .texOffs(158, 246).addBox(-4.6F, -27.6F, -53.3F, 9.2F, 7.2F, 0.5F, NWEDU)
            .texOffs(248, 81).addBox(0.0F, 11.5F, -5.6F, 14.6F, 19.1F, 1.0F, SEU)
            .texOffs(376, 81).addBox(0.0F, -7.5F, -5.6F, 14.6F, 19.0F, 1.0F, SE)
            .texOffs(280, 81).addBox(0.0F, -26.6F, -5.6F, 14.6F, 19.1F, 1.0F, NSED)
            .texOffs(312, 81).addBox(-14.6F, 11.5F, -5.6F, 14.6F, 19.1F, 1.0F, SWU)
            .texOffs(0, 82).addBox(-14.6F, -7.5F, -5.6F, 14.6F, 19.0F, 1.0F, SW)
            .texOffs(344, 81).addBox(-14.6F, -26.6F, -5.6F, 14.6F, 19.1F, 1.0F, SWD)
            .texOffs(480, 105).addBox(0.0F, -61.0F, -5.6F, 14.6F, 15.6F, 1.0F, SEDU)
            .texOffs(204, 120).addBox(-14.6F, -61.0F, -5.6F, 14.6F, 15.6F, 1.0F, SWDU)
            .texOffs(468, 195).addBox(0.0F, 49.4F, -5.6F, 14.6F, 11.2F, 1.0F, SEDU)
            .texOffs(234, 208).addBox(-14.6F, 49.4F, -5.6F, 14.6F, 11.2F, 1.0F, NSWDU)
            .texOffs(32, 82).addBox(0.0F, 42.75F, -8.2F, 15.2F, 17.25F, 0.8F, NSE)
            .texOffs(64, 82).addBox(0.0F, 25.5F, -8.2F, 15.2F, 17.25F, 0.8F, NSE)
            .texOffs(96, 82).addBox(0.0F, 8.25F, -8.2F, 15.2F, 17.25F, 0.8F, NS)
            .texOffs(128, 82).addBox(0.0F, -9.25F, -8.2F, 15.2F, 17.5F, 0.8F, NS)
            .texOffs(160, 82).addBox(0.0F, -26.5F, -8.2F, 15.2F, 17.25F, 0.8F, NS)
            .texOffs(192, 82).addBox(0.0F, -43.75F, -8.2F, 15.2F, 17.25F, 0.8F, NSE)
            .texOffs(32, 101).addBox(0.0F, -61.0F, -8.2F, 15.2F, 17.25F, 0.8F, SE)
            .texOffs(64, 101).addBox(-15.2F, 42.75F, -8.2F, 15.2F, 17.25F, 0.8F, NSWU)
            .texOffs(96, 101).addBox(-15.2F, 25.5F, -8.2F, 15.2F, 17.25F, 0.8F, NSW)
            .texOffs(128, 101).addBox(-15.2F, 8.25F, -8.2F, 15.2F, 17.25F, 0.8F, NS)
            .texOffs(160, 101).addBox(-15.2F, -9.25F, -8.2F, 15.2F, 17.5F, 0.8F, NS)
            .texOffs(192, 101).addBox(-15.2F, -26.5F, -8.2F, 15.2F, 17.25F, 0.8F, NSW)
            .texOffs(376, 101).addBox(-15.2F, -43.75F, -8.2F, 15.2F, 17.25F, 0.8F, NSW)
            .texOffs(0, 102).addBox(-15.2F, -61.0F, -8.2F, 15.2F, 17.25F, 0.8F, SW)
            .texOffs(466, 247).addBox(6.6F, 47.3F, -16.4F, 6.8F, 5.2F, 2.0F, WED)
            .texOffs(164, 313).addBox(-4.2F, 55.0F, -23.0F, 2.8F, 2.6F, 1.2F, NWEDU)
            .texOffs(448, 253).addBox(2.7F, 27.8F, -16.0F, 5.4F, 6.6F, 0.8F, CubeDeformation.NONE)
            .texOffs(484, 247).addBox(2.9F, 28.4F, -18.0F, 5.0F, 5.8F, 2.0F, NWEDU)
            .texOffs(0, 254).addBox(8.5F, 27.8F, -16.0F, 5.4F, 6.6F, 0.8F, CubeDeformation.NONE)
            .texOffs(498, 247).addBox(8.7F, 28.4F, -18.0F, 5.0F, 5.8F, 2.0F, NWEU)
            .texOffs(13, 254).addBox(-8.1F, 27.8F, -16.0F, 5.4F, 6.6F, 0.8F, NWEDU)
            .texOffs(252, 253).addBox(-7.9F, 28.4F, -18.0F, 5.0F, 5.8F, 2.0F, NWEU)
            .texOffs(26, 254).addBox(-13.9F, 27.8F, -16.0F, 5.4F, 6.6F, 0.8F, NWEDU)
            .texOffs(266, 253).addBox(-13.7F, 28.4F, -18.0F, 5.0F, 5.8F, 2.0F, NWEU)
            .texOffs(39, 254).addBox(2.7F, 11.8F, -16.0F, 5.4F, 6.6F, 0.8F, NWEDU)
            .texOffs(280, 253).addBox(2.9F, 12.4F, -18.0F, 5.0F, 5.8F, 2.0F, NWEDU)
            .texOffs(52, 254).addBox(8.5F, 11.8F, -16.0F, 5.4F, 6.6F, 0.8F, NWEDU)
            .texOffs(294, 253).addBox(8.7F, 12.4F, -18.0F, 5.0F, 5.8F, 2.0F, NWEU)
            .texOffs(65, 254).addBox(-8.1F, 11.8F, -16.0F, 5.4F, 6.6F, 0.8F, NWEDU)
            .texOffs(308, 253).addBox(-7.9F, 12.4F, -18.0F, 5.0F, 5.8F, 2.0F, NWEU)
            .texOffs(78, 254).addBox(-13.9F, 11.8F, -16.0F, 5.4F, 6.6F, 0.8F, NWEDU)
            .texOffs(322, 253).addBox(-13.7F, 12.4F, -18.0F, 5.0F, 5.8F, 2.0F, NWEU)
            .texOffs(91, 254).addBox(2.7F, -4.2F, -16.0F, 5.4F, 6.6F, 0.8F, NWEDU)
            .texOffs(336, 253).addBox(2.9F, -3.6F, -18.0F, 5.0F, 5.8F, 2.0F, NWEDU)
            .texOffs(104, 254).addBox(8.5F, -4.2F, -16.0F, 5.4F, 6.6F, 0.8F, NWEDU)
            .texOffs(350, 253).addBox(8.7F, -3.6F, -18.0F, 5.0F, 5.8F, 2.0F, NWEU)
            .texOffs(117, 254).addBox(-8.1F, -4.2F, -16.0F, 5.4F, 6.6F, 0.8F, NWEDU)
            .texOffs(364, 253).addBox(-7.9F, -3.6F, -18.0F, 5.0F, 5.8F, 2.0F, NWEU)
            .texOffs(130, 254).addBox(-13.9F, -4.2F, -16.0F, 5.4F, 6.6F, 0.8F, NWEDU)
            .texOffs(378, 253).addBox(-13.7F, -3.6F, -18.0F, 5.0F, 5.8F, 2.0F, NWEU)
            .texOffs(143, 254).addBox(2.7F, -20.2F, -16.0F, 5.4F, 6.6F, 0.8F, CubeDeformation.NONE)
            .texOffs(392, 253).addBox(2.9F, -19.6F, -18.0F, 5.0F, 5.8F, 2.0F, NWEDU)
            .texOffs(156, 254).addBox(8.5F, -20.2F, -16.0F, 5.4F, 6.6F, 0.8F, CubeDeformation.NONE)
            .texOffs(406, 253).addBox(8.7F, -19.6F, -18.0F, 5.0F, 5.8F, 2.0F, NWEU)
            .texOffs(169, 254).addBox(-8.1F, -20.2F, -16.0F, 5.4F, 6.6F, 0.8F, CubeDeformation.NONE)
            .texOffs(420, 253).addBox(-7.9F, -19.6F, -18.0F, 5.0F, 5.8F, 2.0F, NWEU)
            .texOffs(182, 254).addBox(-13.9F, -20.2F, -16.0F, 5.4F, 6.6F, 0.8F, CubeDeformation.NONE)
            .texOffs(434, 253).addBox(-13.7F, -19.6F, -18.0F, 5.0F, 5.8F, 2.0F, NWEDU)
            .texOffs(450, 244).addBox(8.6F, -45.8F, -18.0F, 5.2F, 6.0F, 2.6F, NWEU)
            .texOffs(188, 245).addBox(3.0F, -45.8F, -18.0F, 5.2F, 6.0F, 2.6F, NWEU)
            .texOffs(204, 245).addBox(-2.6F, -45.8F, -18.0F, 5.2F, 6.0F, 2.6F, NWEU)
            .texOffs(220, 245).addBox(-8.2F, -45.8F, -18.0F, 5.2F, 6.0F, 2.6F, NWEU)
            .texOffs(236, 245).addBox(-13.8F, -45.8F, -18.0F, 5.2F, 6.0F, 2.6F, NWEU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(0, 305).addBox(-18.5F, -2.0F, 0.0F, 37.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-15.65F, -25.9F, 26.0F, 1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(74, 305).addBox(-18.5F, -2.0F, 0.0F, 37.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-15.65F, -25.9F, 30.2F, 1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(224, 102).addBox(-13.0F, -8.5053F, 0.0F, 26.0F, 17.0106F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -35.5F, 61.7F, 3.1063F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(59, 276).addBox(-1.4F, -2.2F, -1.2F, 2.8F, 4.4F, 2.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.6F, -6.0F, 61.6F, 0.0F, 0.4189F, 0.0F));
        trim.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(70, 276).addBox(-1.4F, -2.2F, -1.2F, 2.8F, 4.4F, 2.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.6F, -6.0F, 61.6F, 0.0F, -0.4189F, 0.0F));
        trim.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(366, 234).addBox(-4.2F, -4.6F, 0.0F, 8.4F, 9.2F, 0.0F, N), PartPose.offsetAndRotation(5.4F, -55.7F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(383, 234).addBox(-4.2F, -4.6F, 0.0F, 8.4F, 9.2F, 0.0F, N), PartPose.offsetAndRotation(-5.4F, -55.7F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NSWDU), PartPose.offsetAndRotation(12.8F, -7.0F, -40.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NS), PartPose.offsetAndRotation(12.8F, -7.0F, -40.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NSD), PartPose.offsetAndRotation(12.8F, -7.0F, -40.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NSD), PartPose.offsetAndRotation(12.8F, -7.0F, -40.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NSD), PartPose.offsetAndRotation(12.8F, -7.0F, -40.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NSD), PartPose.offsetAndRotation(12.8F, -7.0F, -40.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NSD), PartPose.offsetAndRotation(12.8F, -7.0F, -40.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NSEDU), PartPose.offsetAndRotation(12.8F, -7.0F, -40.0F, -3.1416F, -0.0436F, 1.5708F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim = root.getChild("trim");
        trim.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(408, 105).addBox(-8.8F, -8.8F, 0.0F, 17.6F, 17.6F, 0.0F, N), PartPose.offsetAndRotation(9.8F, -7.0F, -40.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NSWU), PartPose.offsetAndRotation(-12.8F, -7.0F, -40.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NU), PartPose.offsetAndRotation(-12.8F, -7.0F, -40.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NU), PartPose.offsetAndRotation(-12.8F, -7.0F, -40.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NU), PartPose.offsetAndRotation(-12.8F, -7.0F, -40.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NU), PartPose.offsetAndRotation(-12.8F, -7.0F, -40.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NU), PartPose.offsetAndRotation(-12.8F, -7.0F, -40.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NU), PartPose.offsetAndRotation(-12.8F, -7.0F, -40.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NSEDU), PartPose.offsetAndRotation(-12.8F, -7.0F, -40.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(444, 105).addBox(-8.8F, -8.8F, 0.0F, 17.6F, 17.6F, 0.0F, N), PartPose.offsetAndRotation(-9.8F, -7.0F, -40.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NSWDU), PartPose.offsetAndRotation(12.8F, -7.0F, 36.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NSD), PartPose.offsetAndRotation(12.8F, -7.0F, 36.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NSD), PartPose.offsetAndRotation(12.8F, -7.0F, 36.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NSD), PartPose.offsetAndRotation(12.8F, -7.0F, 36.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NSD), PartPose.offsetAndRotation(12.8F, -7.0F, 36.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NSD), PartPose.offsetAndRotation(12.8F, -7.0F, 36.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NS), PartPose.offsetAndRotation(12.8F, -7.0F, 36.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NSEDU), PartPose.offsetAndRotation(12.8F, -7.0F, 36.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(32, 120).addBox(-8.8F, -8.8F, 0.0F, 17.6F, 17.6F, 0.0F, N), PartPose.offsetAndRotation(9.8F, -7.0F, 36.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NSWU), PartPose.offsetAndRotation(-12.8F, -7.0F, 36.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NSU), PartPose.offsetAndRotation(-12.8F, -7.0F, 36.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NSU), PartPose.offsetAndRotation(-12.8F, -7.0F, 36.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NSU), PartPose.offsetAndRotation(-12.8F, -7.0F, 36.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NU), PartPose.offsetAndRotation(-12.8F, -7.0F, 36.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, U), PartPose.offsetAndRotation(-12.8F, -7.0F, 36.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(503, 269).addBox(-1.9953F, -3.0F, -9.0F, 3.9905F, 6.0F, 0.2F, NSEDU), PartPose.offsetAndRotation(-12.8F, -7.0F, 36.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(68, 120).addBox(-8.8F, -8.8F, 0.0F, 17.6F, 17.6F, 0.0F, N), PartPose.offsetAndRotation(-9.8F, -7.0F, 36.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(81, 195).addBox(-58.5F, -6.5F, 0.0F, 117.0F, 13.0F, 0.0F, N), PartPose.offsetAndRotation(15.3F, -14.5F, 1.5F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(0, 208).addBox(-58.5F, -6.5F, 0.0F, 117.0F, 13.0F, 0.0F, N), PartPose.offsetAndRotation(-15.3F, -14.5F, 1.5F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(28, 323).addBox(9.0F, -21.4F, -51.95F, 2.0F, 1.6F, 0.75F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -45.1622F, -1.7641F, 0.8378F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(415, 244).addBox(-3.6F, -3.35F, -0.7F, 7.2F, 6.7F, 1.4F, NWEDU), PartPose.offsetAndRotation(10.0F, -17.1F, -50.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(73, 138).addBox(6.5F, -30.0F, -47.7F, 7.0F, 12.6F, 1.4F, NSWED)
            .texOffs(500, 194).addBox(12.7F, -28.0F, -48.5F, 1.0F, 9.4F, 2.0F, NSWED)
            .texOffs(506, 194).addBox(6.3F, -28.0F, -48.5F, 1.0F, 9.4F, 2.0F, CubeDeformation.NONE)
            .texOffs(499, 294).addBox(7.9F, -34.3F, -47.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 9.4332F, -4.6491F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(235, 234).addBox(-10.0F, -5.2F, 0.0F, 20.0F, 10.4F, 0.0F, N), PartPose.offsetAndRotation(9.8F, -34.0F, -43.0F, -3.1416F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(90, 138).addBox(2.9F, -30.4F, -29.0F, 5.0F, 13.0F, 1.2F, NWED)
            .texOffs(409, 123).addBox(2.7F, -31.0F, -27.9F, 5.4F, 15.0F, 0.7F, NSWED)
            .texOffs(474, 138).addBox(8.7F, -30.4F, -29.0F, 5.0F, 13.0F, 1.2F, NWED)
            .texOffs(422, 123).addBox(8.5F, -31.0F, -27.9F, 5.4F, 15.0F, 0.7F, NSWED)
            .texOffs(487, 138).addBox(-7.9F, -30.4F, -29.0F, 5.0F, 13.0F, 1.2F, NWED)
            .texOffs(435, 123).addBox(-8.1F, -31.0F, -27.9F, 5.4F, 15.0F, 0.7F, NSWED)
            .texOffs(328, 152).addBox(-13.7F, -30.4F, -29.0F, 5.0F, 13.0F, 1.2F, NWED)
            .texOffs(448, 123).addBox(-13.9F, -31.0F, -27.9F, 5.4F, 15.0F, 0.7F, NSWED), PartPose.offsetAndRotation(0.0F, -5.1551F, 2.5236F, 0.1745F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(341, 152).addBox(2.9F, -30.4F, -13.0F, 5.0F, 13.0F, 1.2F, NWED)
            .texOffs(461, 123).addBox(2.7F, -31.0F, -11.9F, 5.4F, 15.0F, 0.7F, NSWED)
            .texOffs(354, 152).addBox(8.7F, -30.4F, -13.0F, 5.0F, 13.0F, 1.2F, NWED)
            .texOffs(0, 137).addBox(8.5F, -31.0F, -11.9F, 5.4F, 15.0F, 0.7F, NSWED)
            .texOffs(0, 153).addBox(-7.9F, -30.4F, -13.0F, 5.0F, 13.0F, 1.2F, NWED)
            .texOffs(13, 137).addBox(-8.1F, -31.0F, -11.9F, 5.4F, 15.0F, 0.7F, NSWED)
            .texOffs(13, 153).addBox(-13.7F, -30.4F, -13.0F, 5.0F, 13.0F, 1.2F, NWED)
            .texOffs(104, 137).addBox(-13.9F, -31.0F, -11.9F, 5.4F, 15.0F, 0.7F, NSWED), PartPose.offsetAndRotation(0.0F, -2.3768F, 2.7667F, 0.1745F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(26, 153).addBox(2.9F, -30.4F, 3.0F, 5.0F, 13.0F, 1.2F, NWED)
            .texOffs(117, 137).addBox(2.7F, -31.0F, 4.1F, 5.4F, 15.0F, 0.7F, NSWED)
            .texOffs(39, 153).addBox(8.7F, -30.4F, 3.0F, 5.0F, 13.0F, 1.2F, NWED)
            .texOffs(130, 137).addBox(8.5F, -31.0F, 4.1F, 5.4F, 15.0F, 0.7F, NSWED)
            .texOffs(52, 153).addBox(-7.9F, -30.4F, 3.0F, 5.0F, 13.0F, 1.2F, NWED)
            .texOffs(143, 137).addBox(-8.1F, -31.0F, 4.1F, 5.4F, 15.0F, 0.7F, NSWED)
            .texOffs(65, 153).addBox(-13.7F, -30.4F, 3.0F, 5.0F, 13.0F, 1.2F, NWED)
            .texOffs(156, 137).addBox(-13.9F, -31.0F, 4.1F, 5.4F, 15.0F, 0.7F, NSWED), PartPose.offsetAndRotation(0.0F, 0.4016F, 3.0097F, 0.1745F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(78, 153).addBox(2.9F, -30.4F, 19.0F, 5.0F, 13.0F, 1.2F, NWED)
            .texOffs(169, 137).addBox(2.7F, -31.0F, 20.1F, 5.4F, 15.0F, 0.7F, CubeDeformation.NONE)
            .texOffs(91, 153).addBox(8.7F, -30.4F, 19.0F, 5.0F, 13.0F, 1.2F, NWED)
            .texOffs(182, 137).addBox(8.5F, -31.0F, 20.1F, 5.4F, 15.0F, 0.7F, NSWED)
            .texOffs(104, 153).addBox(-7.9F, -30.4F, 19.0F, 5.0F, 13.0F, 1.2F, NWED)
            .texOffs(195, 137).addBox(-8.1F, -31.0F, 20.1F, 5.4F, 15.0F, 0.7F, CubeDeformation.NONE)
            .texOffs(117, 153).addBox(-13.7F, -30.4F, 19.0F, 5.0F, 13.0F, 1.2F, NWED)
            .texOffs(208, 137).addBox(-13.9F, -31.0F, 20.1F, 5.4F, 15.0F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 3.18F, 3.2528F, 0.1745F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(0, 121).addBox(8.6F, -31.0F, 45.2F, 5.2F, 13.6F, 1.6F, NWED)
            .texOffs(221, 137).addBox(8.5F, -31.4F, 46.6F, 5.4F, 15.4F, 0.6F, NSWED)
            .texOffs(14, 121).addBox(3.0F, -31.0F, 45.2F, 5.2F, 13.6F, 1.6F, NWED)
            .texOffs(233, 137).addBox(2.9F, -31.4F, 46.6F, 5.4F, 15.4F, 0.6F, NSWED)
            .texOffs(480, 122).addBox(-2.6F, -31.0F, 45.2F, 5.2F, 13.6F, 1.6F, NWED)
            .texOffs(245, 137).addBox(-2.7F, -31.4F, 46.6F, 5.4F, 15.4F, 0.6F, SWED)
            .texOffs(494, 122).addBox(-8.2F, -31.0F, 45.2F, 5.2F, 13.6F, 1.6F, NWED)
            .texOffs(257, 137).addBox(-8.3F, -31.4F, 46.6F, 5.4F, 15.4F, 0.6F, SWED)
            .texOffs(395, 123).addBox(-13.8F, -31.0F, 45.2F, 5.2F, 13.6F, 1.6F, NWED)
            .texOffs(269, 137).addBox(-13.9F, -31.4F, 46.6F, 5.4F, 15.4F, 0.6F, NSWED), PartPose.offsetAndRotation(0.0F, 7.7295F, 3.6509F, 0.1745F, 0.0F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(174, 343).addBox(-9.4F, -16.4F, -62.7F, 6.0F, 0.6F, 0.4F, NWEDU)
            .texOffs(187, 343).addBox(3.4F, -16.4F, -62.7F, 6.0F, 0.6F, 0.4F, NWEDU)
            .texOffs(391, 322).addBox(9.6F, -13.0F, -62.75F, 4.8F, 1.2F, 0.95F, NWEDU)
            .texOffs(403, 322).addBox(-14.4F, -13.0F, -62.75F, 4.8F, 1.2F, 0.95F, NWEDU)
            .texOffs(490, 0).addBox(-16.15F, -25.75F, -55.8F, 0.8F, 19.55F, 0.8F, NSWEU)
            .texOffs(494, 0).addBox(-16.15F, -45.2F, -55.8F, 0.8F, 19.45F, 0.8F, NSWED)
            .texOffs(498, 0).addBox(-16.15F, -25.75F, -51.5F, 0.8F, 19.55F, 0.8F, NSWE)
            .texOffs(502, 0).addBox(-16.15F, -45.2F, -51.5F, 0.8F, 19.45F, 0.8F, NSWE)
            .texOffs(506, 0).addBox(-16.15F, -25.75F, -50.5F, 0.8F, 19.55F, 0.8F, NSWE)
            .texOffs(490, 21).addBox(-16.15F, -45.2F, -50.5F, 0.8F, 19.45F, 0.8F, NSWE)
            .texOffs(494, 21).addBox(-16.15F, -25.75F, -46.2F, 0.8F, 19.55F, 0.8F, NSWEU)
            .texOffs(498, 21).addBox(-16.15F, -45.2F, -46.2F, 0.8F, 19.45F, 0.8F, NSWED)
            .texOffs(502, 21).addBox(-16.15F, -25.75F, 24.0F, 0.8F, 19.55F, 0.8F, NSWEU)
            .texOffs(506, 21).addBox(-16.15F, -45.2F, 24.0F, 0.8F, 19.45F, 0.8F, NSWED)
            .texOffs(490, 42).addBox(-16.15F, -25.75F, 27.2F, 0.8F, 19.55F, 0.8F, NSWE)
            .texOffs(494, 42).addBox(-16.15F, -45.2F, 27.2F, 0.8F, 19.45F, 0.8F, NSWE)
            .texOffs(498, 42).addBox(-16.15F, -25.75F, 28.2F, 0.8F, 19.55F, 0.8F, NSWE)
            .texOffs(502, 42).addBox(-16.15F, -45.2F, 28.2F, 0.8F, 19.45F, 0.8F, NSWE)
            .texOffs(506, 42).addBox(-16.15F, -25.75F, 31.4F, 0.8F, 19.55F, 0.8F, NSWEU)
            .texOffs(490, 63).addBox(-16.15F, -45.2F, 31.4F, 0.8F, 19.45F, 0.8F, NSWED)
            .texOffs(508, 122).addBox(-11.6F, -22.8F, 61.8F, 0.8F, 13.6F, 1.1F, SWEDU)
            .texOffs(508, 137).addBox(10.8F, -22.8F, 61.8F, 0.8F, 13.6F, 1.1F, SWEDU)
            .texOffs(200, 343).addBox(-3.0F, -24.4F, 62.0F, 6.0F, 1.4F, 0.5F, SWEDU)
            .texOffs(98, 335).addBox(-11.0F, -6.4F, 63.3F, 22.0F, 1.2F, 0.3F, SWEDU)
            .texOffs(204, 325).addBox(1.8F, -29.2F, -25.3F, 1.2F, 2.2F, 0.7F, CubeDeformation.NONE)
            .texOffs(208, 325).addBox(-3.0F, -29.2F, -25.3F, 1.2F, 2.2F, 0.7F, CubeDeformation.NONE)
            .texOffs(212, 325).addBox(1.8F, -29.2F, -9.3F, 1.2F, 2.2F, 0.7F, CubeDeformation.NONE)
            .texOffs(216, 325).addBox(-3.0F, -29.2F, -9.3F, 1.2F, 2.2F, 0.7F, CubeDeformation.NONE)
            .texOffs(220, 325).addBox(1.8F, -29.2F, 6.7F, 1.2F, 2.2F, 0.7F, CubeDeformation.NONE)
            .texOffs(224, 325).addBox(-3.0F, -29.2F, 6.7F, 1.2F, 2.2F, 0.7F, CubeDeformation.NONE)
            .texOffs(228, 325).addBox(1.8F, -29.2F, 22.7F, 1.2F, 2.2F, 0.7F, CubeDeformation.NONE)
            .texOffs(232, 325).addBox(-3.0F, -29.2F, 22.7F, 1.2F, 2.2F, 0.7F, CubeDeformation.NONE)
            .texOffs(508, 309).addBox(2.2F, -46.4F, -34.3F, 0.4F, 3.0F, 0.6F, NSWE)
            .texOffs(189, 313).addBox(2.2F, -46.4F, -15.5F, 0.4F, 3.0F, 0.6F, NSWE)
            .texOffs(191, 313).addBox(2.2F, -46.4F, -6.1F, 0.4F, 3.0F, 0.6F, NSWE)
            .texOffs(193, 313).addBox(2.2F, -46.4F, 3.3F, 0.4F, 3.0F, 0.6F, NSWE)
            .texOffs(195, 313).addBox(2.2F, -46.4F, 12.7F, 0.4F, 3.0F, 0.6F, NSWE)
            .texOffs(197, 313).addBox(2.2F, -46.4F, 22.1F, 0.4F, 3.0F, 0.6F, NSWE)
            .texOffs(199, 313).addBox(2.2F, -46.4F, 31.5F, 0.4F, 3.0F, 0.6F, NSWE)
            .texOffs(201, 313).addBox(-2.6F, -46.4F, -34.3F, 0.4F, 3.0F, 0.6F, NSWE)
            .texOffs(205, 313).addBox(-2.6F, -46.4F, -15.5F, 0.4F, 3.0F, 0.6F, NSWE)
            .texOffs(207, 313).addBox(-2.6F, -46.4F, -6.1F, 0.4F, 3.0F, 0.6F, NSWE)
            .texOffs(209, 313).addBox(-2.6F, -46.4F, 3.3F, 0.4F, 3.0F, 0.6F, NSWE)
            .texOffs(211, 313).addBox(-2.6F, -46.4F, 12.7F, 0.4F, 3.0F, 0.6F, NSWE)
            .texOffs(213, 313).addBox(-2.6F, -46.4F, 22.1F, 0.4F, 3.0F, 0.6F, NSWE)
            .texOffs(215, 313).addBox(-2.6F, -46.4F, 31.5F, 0.4F, 3.0F, 0.6F, NSWE), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(0, 334).addBox(-11.7121F, -0.56F, -0.36F, 23.4242F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(15.4803F, -32.8804F, -58.9203F, -1.5708F, 0.0427F, 1.5553F));
        trim_detail.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(49, 334).addBox(-11.7121F, -0.56F, -0.36F, 23.4242F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.4803F, -32.8804F, -58.9203F, -1.5708F, 0.0427F, 1.5863F));
        trim_detail.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(116, 331).addBox(-12.7267F, -0.42F, -0.3F, 25.4534F, 0.84F, 0.6F, SWEDU), PartPose.offsetAndRotation(15.1032F, -32.6907F, -60.45F, -1.5708F, 0.0629F, 1.5553F));
        trim_detail.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(169, 331).addBox(-12.7267F, -0.42F, -0.3F, 25.4534F, 0.84F, 0.6F, NWEDU), PartPose.offsetAndRotation(-15.1032F, -32.6907F, -60.45F, -1.5708F, 0.0629F, 1.5863F));
        trim_detail.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(222, 331).addBox(-12.7079F, -0.42F, -0.3F, 25.4156F, 0.84F, 0.6F, SWEDU), PartPose.offsetAndRotation(15.1032F, -32.6907F, 61.25F, -1.5708F, -0.0315F, 1.5553F));
        trim_detail.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(275, 331).addBox(-12.7078F, -0.42F, -0.3F, 25.4156F, 0.84F, 0.6F, NWEDU), PartPose.offsetAndRotation(-15.1032F, -32.6907F, 61.25F, -1.5708F, -0.0315F, 1.5863F));
        trim_detail.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(459, 347).addBox(-6.2F, -0.22F, -0.22F, 12.4F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(15.6116F, -38.6F, -37.8F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(485, 347).addBox(-6.2F, -0.22F, -0.22F, 12.4F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.6116F, -38.6F, -37.8F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(279, 347).addBox(-7.2F, -0.22F, -0.22F, 14.4F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(15.6116F, -38.6F, -23.2F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(309, 347).addBox(-7.2F, -0.22F, -0.22F, 14.4F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.6116F, -38.6F, -23.2F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(339, 347).addBox(-7.2F, -0.22F, -0.22F, 14.4F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(15.6116F, -38.6F, -7.6F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(369, 347).addBox(-7.2F, -0.22F, -0.22F, 14.4F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.6116F, -38.6F, -7.6F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(399, 347).addBox(-7.2F, -0.22F, -0.22F, 14.4F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(15.6116F, -38.6F, 8.0F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(429, 347).addBox(-7.2F, -0.22F, -0.22F, 14.4F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.6116F, -38.6F, 8.0F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(50, 348).addBox(-3.3F, -0.22F, -0.22F, 6.6F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(15.6116F, -38.6F, 19.7F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(211, 348).addBox(-3.3F, -0.22F, -0.22F, 6.6F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.6116F, -38.6F, 19.7F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(0, 348).addBox(-6.0F, -0.22F, -0.22F, 12.0F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(15.6116F, -38.6F, 39.6F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(25, 348).addBox(-6.0F, -0.22F, -0.22F, 12.0F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.6116F, -38.6F, 39.6F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(77, 348).addBox(-5.9F, -0.22F, -0.22F, 11.8F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(15.6116F, -38.6F, 52.7F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(102, 348).addBox(-5.9F, -0.22F, -0.22F, 11.8F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.6116F, -38.6F, 52.7F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(328, 331).addBox(-12.7267F, -0.24F, -0.5F, 25.4534F, 0.48F, 1.0F, NSEDU), PartPose.offsetAndRotation(14.5031F, -32.7F, -60.8F, -1.5708F, 0.0629F, 1.5553F));
        trim_detail.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(434, 331).addBox(-12.7267F, -0.24F, -0.5F, 25.4534F, 0.48F, 1.0F, NSEDU), PartPose.offsetAndRotation(-14.5031F, -32.7F, -60.8F, -1.5708F, 0.0629F, 1.5863F));
        trim_detail.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(53, 332).addBox(-12.7078F, -0.24F, -0.5F, 25.4156F, 0.48F, 1.0F, NSDU), PartPose.offsetAndRotation(14.5031F, -32.7F, 61.6F, -1.5708F, -0.0315F, 1.5553F));
        trim_detail.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(159, 333).addBox(-12.7078F, -0.24F, -0.5F, 25.4156F, 0.48F, 1.0F, NSWDU), PartPose.offsetAndRotation(-14.5031F, -32.7F, 61.6F, -1.5708F, -0.0315F, 1.5863F));
        trim_detail.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(226, 348).addBox(-40.6F, -47.0F, -15.0F, 6.2F, 0.6F, 0.2F, SE)
            .texOffs(239, 348).addBox(-22.6F, -47.0F, -15.0F, 6.2F, 0.6F, 0.2F, SE)
            .texOffs(252, 348).addBox(-4.6F, -47.0F, -15.0F, 6.2F, 0.6F, 0.2F, SE)
            .texOffs(265, 348).addBox(13.4F, -47.0F, -15.0F, 6.2F, 0.6F, 0.2F, SE)
            .texOffs(278, 348).addBox(31.4F, -47.0F, -15.0F, 6.2F, 0.6F, 0.2F, SE)
            .texOffs(291, 348).addBox(-40.6F, -47.0F, 14.8F, 6.2F, 0.6F, 0.2F, NWU)
            .texOffs(304, 348).addBox(-22.6F, -47.0F, 14.8F, 6.2F, 0.6F, 0.2F, NWU)
            .texOffs(317, 348).addBox(-4.6F, -47.0F, 14.8F, 6.2F, 0.6F, 0.2F, NWU)
            .texOffs(330, 348).addBox(13.4F, -47.0F, 14.8F, 6.2F, 0.6F, 0.2F, NWU)
            .texOffs(343, 348).addBox(31.4F, -47.0F, 14.8F, 6.2F, 0.6F, 0.2F, NWU)
            .texOffs(415, 322).addBox(-55.8F, -7.6F, 15.35F, 5.1F, 1.4F, 0.8F, NSWED)
            .texOffs(298, 343).addBox(-55.8F, -25.6F, 15.35F, 5.1F, 1.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(427, 322).addBox(-55.8F, -45.2F, 15.35F, 5.1F, 1.4F, 0.8F, CubeDeformation.NONE)
            .texOffs(439, 322).addBox(-50.5F, -7.6F, 15.35F, 5.1F, 1.4F, 0.8F, NSWED)
            .texOffs(310, 343).addBox(-50.5F, -25.6F, 15.35F, 5.1F, 1.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(451, 322).addBox(-50.5F, -45.2F, 15.35F, 5.1F, 1.4F, 0.8F, CubeDeformation.NONE)
            .texOffs(180, 320).addBox(-56.0F, -46.4F, 15.2F, 10.8F, 1.4F, 0.8F, CubeDeformation.NONE)
            .texOffs(463, 322).addBox(24.0F, -7.6F, 15.35F, 4.0F, 1.4F, 0.8F, NSWED)
            .texOffs(20, 344).addBox(24.0F, -25.6F, 15.35F, 4.0F, 1.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(473, 322).addBox(24.0F, -45.2F, 15.35F, 4.0F, 1.4F, 0.8F, CubeDeformation.NONE)
            .texOffs(483, 322).addBox(28.2F, -7.6F, 15.35F, 4.0F, 1.4F, 0.8F, NSWED)
            .texOffs(30, 344).addBox(28.2F, -25.6F, 15.35F, 4.0F, 1.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(493, 322).addBox(28.2F, -45.2F, 15.35F, 4.0F, 1.4F, 0.8F, CubeDeformation.NONE)
            .texOffs(296, 322).addBox(23.8F, -46.4F, 15.2F, 8.6F, 1.4F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(0, 338).addBox(-6.5F, -0.6017F, 0.0F, 13.0F, 1.2033F, 0.0F, N), PartPose.offsetAndRotation(16.0569F, -19.407F, 51.9F, -0.0713F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(26, 338).addBox(-6.5F, -0.6017F, 0.0F, 13.0F, 1.2033F, 0.0F, N), PartPose.offsetAndRotation(-16.0569F, -19.407F, 51.9F, -0.0713F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(69, 347).addBox(-1.0F, -0.6017F, 0.0F, 2.0F, 1.2033F, 0.0F, N), PartPose.offsetAndRotation(16.0569F, -19.407F, 59.4F, -0.0713F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(73, 347).addBox(-1.0F, -0.6017F, 0.0F, 2.0F, 1.2033F, 0.0F, N), PartPose.offsetAndRotation(-16.0569F, -19.407F, 59.4F, -0.0713F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(0, 344).addBox(-1.9261F, -0.4F, -0.4F, 3.8523F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.5F, -48.7F, -62.7F, -3.0438F, -1.0814F, 3.0309F));
        trim_detail.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(72, 345).addBox(-1.3748F, -0.4F, -0.4F, 2.7495F, 0.8F, 0.8F, NSEDU), PartPose.offsetAndRotation(16.2F, -47.7F, -64.6F, 2.9442F, -0.146F, -2.1996F));
        trim_detail.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(10, 344).addBox(-1.9261F, -0.4F, -0.4F, 3.8523F, 0.8F, 0.8F, NSWDU), PartPose.offsetAndRotation(-14.5F, -48.7F, -62.7F, -0.0978F, -1.0814F, 0.1107F));
        trim_detail.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(80, 345).addBox(-1.3748F, -0.4F, -0.4F, 2.7495F, 0.8F, 0.8F, NSEDU), PartPose.offsetAndRotation(-16.2F, -47.7F, -64.6F, 0.1974F, -0.146F, -0.942F));
        trim_detail.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(127, 348).addBox(-4.8F, -0.25F, -0.25F, 9.6F, 0.5F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.95F, -19.8F, -53.25F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(148, 348).addBox(-4.8F, -0.25F, -0.25F, 9.6F, 0.5F, 0.5F, NSWDU), PartPose.offsetAndRotation(-14.95F, -19.8F, -47.95F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(509, 206).addBox(-16.1F, 45.6F, -6.6F, 0.7F, 10.0F, 0.6F, SWDU)
            .texOffs(497, 238).addBox(-16.1F, -32.0F, -6.6F, 0.7F, 7.8F, 0.6F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(169, 348).addBox(-4.8F, -0.25F, -0.25F, 9.6F, 0.5F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.95F, -19.8F, 26.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(190, 348).addBox(-4.8F, -0.25F, -0.25F, 9.6F, 0.5F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.95F, -19.8F, 30.2F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(130, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NSWDU), PartPose.offsetAndRotation(15.95F, -7.0F, -40.0F, 1.5708F, -0.1309F, -1.5708F));
        trim_detail.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(137, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NDU), PartPose.offsetAndRotation(15.95F, -7.0F, -40.0F, 1.5708F, -0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(144, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NDU), PartPose.offsetAndRotation(15.95F, -7.0F, -40.0F, 1.5708F, -0.6545F, -1.5708F));
        trim_detail.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(151, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NDU), PartPose.offsetAndRotation(15.95F, -7.0F, -40.0F, 1.5708F, -0.9163F, -1.5708F));
        trim_detail.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(158, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NDU), PartPose.offsetAndRotation(15.95F, -7.0F, -40.0F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(165, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NDU), PartPose.offsetAndRotation(15.95F, -7.0F, -40.0F, 1.5708F, -1.4399F, -1.5708F));
        trim_detail.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(172, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NDU), PartPose.offsetAndRotation(15.95F, -7.0F, -40.0F, -1.5708F, -1.4399F, 1.5708F));
        trim_detail.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(179, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NDU), PartPose.offsetAndRotation(15.95F, -7.0F, -40.0F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(186, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NDU), PartPose.offsetAndRotation(15.95F, -7.0F, -40.0F, -1.5708F, -0.9163F, 1.5708F));
        trim_detail.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(193, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NDU), PartPose.offsetAndRotation(15.95F, -7.0F, -40.0F, -1.5708F, -0.6545F, 1.5708F));
        trim_detail.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(200, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NDU), PartPose.offsetAndRotation(15.95F, -7.0F, -40.0F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(207, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NSEDU), PartPose.offsetAndRotation(15.95F, -7.0F, -40.0F, -1.5708F, -0.1309F, 1.5708F));
        trim_detail.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(214, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NSWDU), PartPose.offsetAndRotation(-15.95F, -7.0F, -40.0F, 1.5708F, -0.1309F, -1.5708F));
        trim_detail.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(221, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NSDU), PartPose.offsetAndRotation(-15.95F, -7.0F, -40.0F, 1.5708F, -0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(228, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, SDU), PartPose.offsetAndRotation(-15.95F, -7.0F, -40.0F, 1.5708F, -0.6545F, -1.5708F));
        trim_detail.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(235, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, SDU), PartPose.offsetAndRotation(-15.95F, -7.0F, -40.0F, 1.5708F, -0.9163F, -1.5708F));
        trim_detail.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(242, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, SDU), PartPose.offsetAndRotation(-15.95F, -7.0F, -40.0F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(249, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, SDU), PartPose.offsetAndRotation(-15.95F, -7.0F, -40.0F, 1.5708F, -1.4399F, -1.5708F));
        trim_detail.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(256, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, SDU), PartPose.offsetAndRotation(-15.95F, -7.0F, -40.0F, -1.5708F, -1.4399F, 1.5708F));
        trim_detail.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(263, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, SDU), PartPose.offsetAndRotation(-15.95F, -7.0F, -40.0F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(270, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, SDU), PartPose.offsetAndRotation(-15.95F, -7.0F, -40.0F, -1.5708F, -0.9163F, 1.5708F));
        trim_detail.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(277, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, SDU), PartPose.offsetAndRotation(-15.95F, -7.0F, -40.0F, -1.5708F, -0.6545F, 1.5708F));
        trim_detail.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(284, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, SDU), PartPose.offsetAndRotation(-15.95F, -7.0F, -40.0F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(291, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NSEDU), PartPose.offsetAndRotation(-15.95F, -7.0F, -40.0F, -1.5708F, -0.1309F, 1.5708F));
        trim_detail.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(298, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NSWDU), PartPose.offsetAndRotation(15.95F, -7.0F, 36.0F, 1.5708F, -0.1309F, -1.5708F));
        trim_detail.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(305, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NDU), PartPose.offsetAndRotation(15.95F, -7.0F, 36.0F, 1.5708F, -0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(312, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NDU), PartPose.offsetAndRotation(15.95F, -7.0F, 36.0F, 1.5708F, -0.6545F, -1.5708F));
        trim_detail.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(319, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NDU), PartPose.offsetAndRotation(15.95F, -7.0F, 36.0F, 1.5708F, -0.9163F, -1.5708F));
        trim_detail.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(326, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NDU), PartPose.offsetAndRotation(15.95F, -7.0F, 36.0F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(333, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NDU), PartPose.offsetAndRotation(15.95F, -7.0F, 36.0F, 1.5708F, -1.4399F, -1.5708F));
        trim_detail.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(340, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NDU), PartPose.offsetAndRotation(15.95F, -7.0F, 36.0F, -1.5708F, -1.4399F, 1.5708F));
        trim_detail.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(347, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NDU), PartPose.offsetAndRotation(15.95F, -7.0F, 36.0F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(354, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NDU), PartPose.offsetAndRotation(15.95F, -7.0F, 36.0F, -1.5708F, -0.9163F, 1.5708F));
    }

    private static void trim3(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(361, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NDU), PartPose.offsetAndRotation(15.95F, -7.0F, 36.0F, -1.5708F, -0.6545F, 1.5708F));
        trim_detail.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(368, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NDU), PartPose.offsetAndRotation(15.95F, -7.0F, 36.0F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(375, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NSEDU), PartPose.offsetAndRotation(15.95F, -7.0F, 36.0F, -1.5708F, -0.1309F, 1.5708F));
        trim_detail.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(382, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NSWDU), PartPose.offsetAndRotation(-15.95F, -7.0F, 36.0F, 1.5708F, -0.1309F, -1.5708F));
        trim_detail.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(389, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NSDU), PartPose.offsetAndRotation(-15.95F, -7.0F, 36.0F, 1.5708F, -0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(396, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NSDU), PartPose.offsetAndRotation(-15.95F, -7.0F, 36.0F, 1.5708F, -0.6545F, -1.5708F));
        trim_detail.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(403, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NSDU), PartPose.offsetAndRotation(-15.95F, -7.0F, 36.0F, 1.5708F, -0.9163F, -1.5708F));
        trim_detail.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(410, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NSDU), PartPose.offsetAndRotation(-15.95F, -7.0F, 36.0F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(417, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, SDU), PartPose.offsetAndRotation(-15.95F, -7.0F, 36.0F, 1.5708F, -1.4399F, -1.5708F));
        trim_detail.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(424, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, SDU), PartPose.offsetAndRotation(-15.95F, -7.0F, 36.0F, -1.5708F, -1.4399F, 1.5708F));
        trim_detail.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(431, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, SDU), PartPose.offsetAndRotation(-15.95F, -7.0F, 36.0F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(438, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, SDU), PartPose.offsetAndRotation(-15.95F, -7.0F, 36.0F, -1.5708F, -0.9163F, 1.5708F));
        trim_detail.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(445, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, SDU), PartPose.offsetAndRotation(-15.95F, -7.0F, 36.0F, -1.5708F, -0.6545F, 1.5708F));
        trim_detail.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(452, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, SDU), PartPose.offsetAndRotation(-15.95F, -7.0F, 36.0F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(459, 345).addBox(-1.2244F, -9.3F, -0.35F, 2.4487F, 0.75F, 0.7F, NSEDU), PartPose.offsetAndRotation(-15.95F, -7.0F, 36.0F, -1.5708F, -0.1309F, 1.5708F));
        trim_detail.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(466, 345).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(10.0F, -20.6F, -51.6F, 0.8127F, -0.2317F, 0.2141F));
        trim_detail.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(466, 345).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(10.0F, -20.6F, -51.6F, 0.5783F, -0.645F, 0.7443F));
        trim_detail.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(466, 345).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(10.0F, -20.6F, -51.6F, 0.0F, -0.8378F, 1.5708F));
        trim_detail.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(466, 345).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(10.0F, -20.6F, -51.6F, -0.5783F, -0.645F, 2.3973F));
        trim_detail.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(466, 345).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, SU), PartPose.offsetAndRotation(10.0F, -20.6F, -51.6F, -0.8127F, -0.2317F, 2.9275F));
        trim_detail.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(466, 345).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(10.0F, -20.6F, -51.6F, -0.8127F, 0.2317F, -2.9275F));
        trim_detail.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(466, 345).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(10.0F, -20.6F, -51.6F, -0.5783F, 0.645F, -2.3973F));
        trim_detail.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(466, 345).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(10.0F, -20.6F, -51.6F, 0.0F, 0.8378F, -1.5708F));
        trim_detail.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(466, 345).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(10.0F, -20.6F, -51.6F, 0.5783F, 0.645F, -0.7443F));
        trim_detail.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(466, 345).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(10.0F, -20.6F, -51.6F, 0.8127F, 0.2317F, -0.2141F));
        trim_detail.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(506, 309).addBox(9.65F, -24.3F, -51.72F, 0.7F, 3.3F, 0.24F, NSWE), PartPose.offsetAndRotation(-10.6F, -65.6376F, -24.5043F, 0.0F, -0.8378F, 1.5708F));
        trim_detail.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(506, 309).addBox(9.65F, -24.3F, -51.72F, 0.7F, 3.3F, 0.24F, NSWE), PartPose.offsetAndRotation(30.6F, -52.255F, -9.6414F, 0.0F, 0.8378F, -1.5708F));
        trim_detail.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(506, 309).addBox(9.65F, -24.3F, -51.72F, 0.7F, 3.3F, 0.24F, NSWE), PartPose.offsetAndRotation(20.0F, -72.7304F, -32.3816F, -0.8378F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(322, 343).addBox(-56.0F, -21.1F, -10.5F, 4.1F, 1.0F, 1.0F, NSWDU), PartPose.offsetAndRotation(0.0F, -45.1622F, -1.7641F, 1.5708F, -0.733F, -1.5708F));
        trim_detail.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(356, 348).addBox(10.4F, -20.75F, -53.2F, 2.0F, 0.25F, 0.3F, SEDU)
            .texOffs(361, 348).addBox(7.6F, -20.75F, -53.2F, 2.0F, 0.25F, 0.3F, NSWDU), PartPose.offsetAndRotation(0.0F, -45.1622F, -1.7641F, 0.8378F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(213, 343).addBox(7.3F, -30.7F, -47.5F, 5.4F, 0.7F, 1.1F, NSWED)
            .texOffs(509, 343).addBox(10.9F, -32.0F, -47.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(509, 345).addBox(8.7F, -32.0F, -47.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(504, 217).addBox(13.4F, -30.5F, -46.3F, 0.8F, 10.5F, 0.15F, NSWED), PartPose.offsetAndRotation(0.0F, 9.4332F, -4.6491F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(333, 343).addBox(-2.4F, -0.32F, -0.32F, 4.8F, 0.64F, 0.64F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.4F, -31.465F, -30.2429F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(344, 343).addBox(-2.4F, -0.32F, -0.32F, 4.8F, 0.64F, 0.64F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.2F, -31.465F, -30.2429F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(390, 325).addBox(-20.6F, -0.4F, -0.4F, 41.2F, 0.8F, 0.8F, NSDU), PartPose.offsetAndRotation(2.4F, -28.8F, -24.6F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(355, 343).addBox(-2.4F, -0.32F, -0.32F, 4.8F, 0.64F, 0.64F, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.4F, -31.465F, -30.2429F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(366, 343).addBox(-2.4F, -0.32F, -0.32F, 4.8F, 0.64F, 0.64F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.2F, -31.465F, -30.2429F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(236, 327).addBox(-20.6F, -0.4F, -0.4F, 41.2F, 0.8F, 0.8F, NSDU), PartPose.offsetAndRotation(-2.4F, -28.8F, -24.6F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(377, 343).addBox(-2.4F, -0.32F, -0.32F, 4.8F, 0.64F, 0.64F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.4F, -31.465F, -14.2429F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(388, 343).addBox(-2.4F, -0.32F, -0.32F, 4.8F, 0.64F, 0.64F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.2F, -31.465F, -14.2429F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(320, 327).addBox(-20.6F, -0.4F, -0.4F, 41.2F, 0.8F, 0.8F, NSDU), PartPose.offsetAndRotation(2.4F, -28.8F, -8.6F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(399, 343).addBox(-2.4F, -0.32F, -0.32F, 4.8F, 0.64F, 0.64F, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.4F, -31.465F, -14.2429F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(410, 343).addBox(-2.4F, -0.32F, -0.32F, 4.8F, 0.64F, 0.64F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.2F, -31.465F, -14.2429F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(404, 327).addBox(-20.6F, -0.4F, -0.4F, 41.2F, 0.8F, 0.8F, NSDU), PartPose.offsetAndRotation(-2.4F, -28.8F, -8.6F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(421, 343).addBox(-2.4F, -0.32F, -0.32F, 4.8F, 0.64F, 0.64F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.4F, -31.465F, 1.7571F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(432, 343).addBox(-2.4F, -0.32F, -0.32F, 4.8F, 0.64F, 0.64F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.2F, -31.465F, 1.7571F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(0, 328).addBox(-20.6F, -0.4F, -0.4F, 41.2F, 0.8F, 0.8F, NSDU), PartPose.offsetAndRotation(2.4F, -28.8F, 7.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(443, 343).addBox(-2.4F, -0.32F, -0.32F, 4.8F, 0.64F, 0.64F, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.4F, -31.465F, 1.7571F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(454, 343).addBox(-2.4F, -0.32F, -0.32F, 4.8F, 0.64F, 0.64F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.2F, -31.465F, 1.7571F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(84, 328).addBox(-20.6F, -0.4F, -0.4F, 41.2F, 0.8F, 0.8F, NSDU), PartPose.offsetAndRotation(-2.4F, -28.8F, 7.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(465, 343).addBox(-2.4F, -0.32F, -0.32F, 4.8F, 0.64F, 0.64F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.4F, -31.465F, 17.7571F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(476, 343).addBox(-2.4F, -0.32F, -0.32F, 4.8F, 0.64F, 0.64F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.2F, -31.465F, 17.7571F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(168, 329).addBox(-20.6F, -0.4F, -0.4F, 41.2F, 0.8F, 0.8F, NSDU), PartPose.offsetAndRotation(2.4F, -28.8F, 23.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(487, 343).addBox(-2.4F, -0.32F, -0.32F, 4.8F, 0.64F, 0.64F, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.4F, -31.465F, 17.7571F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(498, 343).addBox(-2.4F, -0.32F, -0.32F, 4.8F, 0.64F, 0.64F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.2F, -31.465F, 17.7571F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(252, 329).addBox(-20.6F, -0.4F, -0.4F, 41.2F, 0.8F, 0.8F, NSDU), PartPose.offsetAndRotation(-2.4F, -28.8F, 23.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(236, 325).addBox(-38.0F, -0.35F, -0.35F, 76.0F, 0.7F, 0.7F, NSWEU), PartPose.offsetAndRotation(2.4F, -46.4F, 0.0F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(0, 326).addBox(-38.0F, -0.35F, -0.35F, 76.0F, 0.7F, 0.7F, NSWEU), PartPose.offsetAndRotation(-2.4F, -46.4F, 0.0F, 0.0F, 1.5708F, 0.0F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(222, 282).addBox(-12.6F, -50.6F, -61.75F, 25.2F, 4.6F, 0.55F, NWEDU)
            .texOffs(480, 299).addBox(-11.4F, -44.4F, 61.4F, 5.0F, 3.6F, 0.5F, CubeDeformation.NONE)
            .texOffs(130, 323).addBox(12.05F, -11.4F, -62.6F, 2.4F, 2.4F, 0.0F, N)
            .texOffs(135, 323).addBox(9.55F, -11.4F, -62.6F, 2.4F, 2.4F, 0.0F, N)
            .texOffs(0, 323).addBox(10.2F, -6.6F, -63.6F, 2.8F, 1.6F, 0.5F, NWEDU)
            .texOffs(160, 323).addBox(-11.95F, -11.4F, -62.6F, 2.4F, 2.4F, 0.0F, N)
            .texOffs(165, 323).addBox(-14.45F, -11.4F, -62.6F, 2.4F, 2.4F, 0.0F, N)
            .texOffs(14, 323).addBox(-13.0F, -6.6F, -63.6F, 2.8F, 1.6F, 0.5F, NWEDU)
            .texOffs(491, 299).addBox(12.4F, -24.6F, 62.0F, 2.6F, 4.0F, 0.95F, SWEDU)
            .texOffs(499, 299).addBox(12.4F, -16.2F, 62.0F, 2.6F, 3.4F, 0.95F, SWEDU)
            .texOffs(173, 313).addBox(12.4F, -12.4F, 62.0F, 2.6F, 2.8F, 0.95F, SWEDU)
            .texOffs(488, 304).addBox(-15.0F, -24.6F, 62.0F, 2.6F, 4.0F, 0.95F, SWEDU)
            .texOffs(496, 304).addBox(-15.0F, -16.2F, 62.0F, 2.6F, 3.4F, 0.95F, SWEDU)
            .texOffs(181, 313).addBox(-15.0F, -12.4F, 62.0F, 2.6F, 2.8F, 0.95F, SWEDU)
            .texOffs(84, 313).addBox(7.0F, -22.6F, -55.5F, 6.0F, 3.0F, 0.7F, SWEDU)
            .texOffs(503, 322).addBox(1.2F, -22.0F, -55.5F, 4.2F, 2.2F, 0.3F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(240, 0).addBox(7.7F, 25.5F, -49.45F, 1.8F, 26.5F, 0.55F, SWEU)
            .texOffs(245, 0).addBox(7.7F, -1.0F, -49.45F, 1.8F, 26.5F, 0.55F, SWE)
            .texOffs(250, 0).addBox(7.7F, -27.5F, -49.45F, 1.8F, 26.5F, 0.55F, SWE)
            .texOffs(255, 0).addBox(7.7F, -54.0F, -49.45F, 1.8F, 26.5F, 0.55F, SWED)
            .texOffs(260, 0).addBox(-9.5F, 25.5F, -49.45F, 1.8F, 26.5F, 0.55F, SWEU)
            .texOffs(265, 0).addBox(-9.5F, -1.0F, -49.45F, 1.8F, 26.5F, 0.55F, SWE)
            .texOffs(270, 0).addBox(-9.5F, -27.5F, -49.45F, 1.8F, 26.5F, 0.55F, SWE)
            .texOffs(275, 0).addBox(-9.5F, -54.0F, -49.45F, 1.8F, 26.5F, 0.55F, SWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        lights.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(454, 305).addBox(-43.6F, -49.6F, 15.55F, 11.6F, 3.6F, 0.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(7, 323).addBox(11.7F, -52.5F, -60.2F, 1.8F, 1.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(145, 323).addBox(15.7F, -13.2F, -20.9F, 0.5F, 1.0F, 1.8F, NSEDU)
            .texOffs(150, 323).addBox(15.7F, -13.2F, 3.1F, 0.5F, 1.0F, 1.8F, NSEDU)
            .texOffs(155, 323).addBox(15.7F, -13.2F, 47.1F, 0.5F, 1.0F, 1.8F, NEDU)
            .texOffs(21, 323).addBox(-13.5F, -52.5F, -60.2F, 1.8F, 1.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(175, 323).addBox(-16.3F, -13.2F, -20.9F, 0.5F, 1.0F, 1.8F, NSWDU)
            .texOffs(180, 323).addBox(-16.3F, -13.2F, 3.1F, 0.5F, 1.0F, 1.8F, NSWDU)
            .texOffs(185, 323).addBox(-16.3F, -13.2F, 47.1F, 0.5F, 1.0F, 1.8F, NSWDU)
            .texOffs(116, 345).addBox(10.8F, -50.8F, 61.0F, 2.4F, 1.2F, 0.8F, CubeDeformation.NONE)
            .texOffs(123, 345).addBox(-13.2F, -50.8F, 61.0F, 2.4F, 1.2F, 0.8F, CubeDeformation.NONE)
            .texOffs(40, 346).addBox(-3.8F, -21.2F, -54.7F, 2.0F, 1.2F, 0.25F, SWEDU), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(102, 345).addBox(-52.2F, -46.2F, 15.9F, 3.2F, 1.0F, 0.25F, SWEDU)
            .texOffs(109, 345).addBox(26.5F, -46.2F, 15.9F, 3.2F, 1.0F, 0.25F, SWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(341, 322).addBox(9.47F, -13.13F, -62.88F, 5.06F, 1.46F, 1.21F, CubeDeformation.NONE)
            .texOffs(502, 282).addBox(12.27F, -20.33F, 61.87F, 2.86F, 3.86F, 1.21F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(354, 322).addBox(-14.53F, -13.13F, -62.88F, 5.06F, 1.46F, 1.21F, CubeDeformation.NONE)
            .texOffs(502, 288).addBox(-15.13F, -20.33F, 61.87F, 2.86F, 3.86F, 1.21F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(509, 341).addBox(1.7172F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offset(13.2F, 17.0F, -40.0F));
        wheel_fl.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(53, 182).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.4F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(318, 182).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.4F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r485", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r486", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r487", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r488", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r489", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r490", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r491", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r492", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r493", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r494", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r495", CubeListBuilder.create()
            .texOffs(397, 244).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(1.7672F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r496", CubeListBuilder.create()
            .texOffs(433, 244).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(0.6672F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r497", CubeListBuilder.create()
            .texOffs(195, 323).addBox(-40.868F, -7.868F, -15.2472F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(-13.2F, 7.0F, 40.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r498", CubeListBuilder.create()
            .texOffs(200, 323).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(2.0472F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-13.2F, 17.0F, -40.0F));
        wheel_fr.addOrReplaceChild("r499", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_fr.addOrReplaceChild("r500", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_fr.addOrReplaceChild("r501", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r502", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_fr.addOrReplaceChild("r503", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_fr.addOrReplaceChild("r504", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_fr.addOrReplaceChild("r505", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_fr.addOrReplaceChild("r506", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r507", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_fr.addOrReplaceChild("r508", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_fr.addOrReplaceChild("r509", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_fr.addOrReplaceChild("r510", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_fr.addOrReplaceChild("r511", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r512", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_fr.addOrReplaceChild("r513", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_fr.addOrReplaceChild("r514", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_fr.addOrReplaceChild("r515", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_fr.addOrReplaceChild("r516", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r517", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_fr.addOrReplaceChild("r518", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_fr.addOrReplaceChild("r519", CubeListBuilder.create()
            .texOffs(53, 182).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.4F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r520", CubeListBuilder.create()
            .texOffs(318, 182).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.4F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r521", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r522", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r523", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r524", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r525", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r526", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r527", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r528", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r529", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r530", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r531", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r532", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r533", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r534", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r535", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r536", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r537", CubeListBuilder.create()
            .texOffs(397, 244).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-1.7672F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r538", CubeListBuilder.create()
            .texOffs(433, 244).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(-0.6672F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r539", CubeListBuilder.create()
            .texOffs(195, 323).addBox(-0.868F, -0.868F, -2.0472F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r540", CubeListBuilder.create()
            .texOffs(200, 323).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(-2.0472F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r541", CubeListBuilder.create()
            .texOffs(509, 341).addBox(1.7172F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(509, 341).addBox(1.7172F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offset(13.2F, 17.0F, 36.0F));
        wheel_rl.addOrReplaceChild("r542", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r543", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r544", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r545", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r546", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r547", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r548", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r549", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r550", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r551", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r552", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r553", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r554", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r555", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r556", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r557", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r558", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r559", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r560", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r561", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r562", CubeListBuilder.create()
            .texOffs(53, 182).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.4F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r563", CubeListBuilder.create()
            .texOffs(318, 182).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.4F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r564", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r565", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r566", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r567", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r568", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r569", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r570", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r571", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r572", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r573", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r574", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r575", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r576", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r577", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r578", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r579", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6036F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r580", CubeListBuilder.create()
            .texOffs(397, 244).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(1.7672F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r581", CubeListBuilder.create()
            .texOffs(433, 244).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(0.6672F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r582", CubeListBuilder.create()
            .texOffs(195, 323).addBox(35.132F, -7.868F, -15.2472F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(-13.2F, 7.0F, -36.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r583", CubeListBuilder.create()
            .texOffs(200, 323).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(2.0472F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-13.2F, 17.0F, 36.0F));
        wheel_rr.addOrReplaceChild("r584", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r585", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r586", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r587", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r588", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r589", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r590", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r591", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r592", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r593", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r594", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r595", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r596", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r597", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r598", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r599", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r600", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r601", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r602", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r603", CubeListBuilder.create()
            .texOffs(292, 294).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r604", CubeListBuilder.create()
            .texOffs(53, 182).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.4F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r605", CubeListBuilder.create()
            .texOffs(318, 182).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.4F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r606", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r607", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r608", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r609", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r610", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r611", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r612", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r613", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r614", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r615", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r616", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r617", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r618", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r619", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r620", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r621", CubeListBuilder.create()
            .texOffs(190, 323).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6036F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r622", CubeListBuilder.create()
            .texOffs(397, 244).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-1.7672F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r623", CubeListBuilder.create()
            .texOffs(433, 244).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(-0.6672F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r624", CubeListBuilder.create()
            .texOffs(195, 323).addBox(-0.868F, -0.868F, -2.0472F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r625", CubeListBuilder.create()
            .texOffs(200, 323).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(-2.0472F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r626", CubeListBuilder.create()
            .texOffs(509, 341).addBox(1.7172F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(509, 341).addBox(1.7172F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }
}
