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
 * Electric Van: the same model as {@code blockbench/electric_van.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/electric_van.png}, by {@code tools/models/build.py electric_van}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class ElectricVanModel {
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> NDU = EnumSet.of(Direction.NORTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NED = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NEDU = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN, Direction.UP);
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
    private static final Set<Direction> NWD = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWE = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> NWED = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWEU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> NWU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> SD = EnumSet.of(Direction.SOUTH, Direction.DOWN);
    private static final Set<Direction> SE = EnumSet.of(Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> SED = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWD = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> SWDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWE = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> SWED = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);

    private ElectricVanModel() {
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        body(root);
        body2(root);
        trim(root);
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
            .texOffs(93, 195).addBox(-13.2F, -12.6F, -37.4F, 26.4F, 4.0F, 0.0F, N)
            .texOffs(95, 190).addBox(-13.2F, -17.0F, -37.4F, 26.4F, 4.4F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(241, 228).addBox(-1.4406F, -1.0527F, 0.0F, 3.0236F, 1.9869F, 0.0F, N), PartPose.offsetAndRotation(-12.925F, -7.7F, -36.5F, 0.2171F, 0.771F, -0.2741F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(248, 228).addBox(-1.583F, -1.0527F, 0.0F, 3.0236F, 1.9869F, 0.0F, N), PartPose.offsetAndRotation(12.925F, -7.7F, -36.5F, 0.2171F, -0.771F, 0.2741F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(143, 213).addBox(-2.4273F, -1.2821F, 0.0F, 4.6163F, 2.4814F, 0.0F, N), PartPose.offsetAndRotation(-13.7F, -10.65F, -36.5F, 0.851F, -0.0144F, 1.4676F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(153, 213).addBox(-2.189F, -1.2821F, 0.0F, 4.6163F, 2.4814F, 0.0F, N), PartPose.offsetAndRotation(13.7F, -10.65F, -36.5F, 0.851F, 0.0144F, -1.4676F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(107, 213).addBox(-2.6003F, -1.1756F, 0.0F, 5.7029F, 2.3594F, 0.0F, N), PartPose.offsetAndRotation(-13.775F, -15.25F, -36.5F, -0.8726F, 0.0013F, -1.4984F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(119, 213).addBox(-3.1026F, -1.1756F, 0.0F, 5.7029F, 2.3594F, 0.0F, N), PartPose.offsetAndRotation(13.775F, -15.25F, -36.5F, -0.8726F, -0.0013F, 1.4984F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(91, 232).addBox(-1.4297F, -0.8697F, 0.0F, 2.8853F, 1.7074F, 0.0F, N), PartPose.offsetAndRotation(-13.125F, -18.4F, -36.5F, 0.1309F, 0.7484F, 0.7873F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(97, 232).addBox(-1.4556F, -0.8697F, 0.0F, 2.8853F, 1.7074F, 0.0F, N), PartPose.offsetAndRotation(13.125F, -18.4F, -36.5F, 0.1309F, -0.7484F, -0.7873F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(128, 228).addBox(-2.2539F, -0.9378F, 0.0F, 4.5184F, 1.9979F, 0.0F, N), PartPose.offsetAndRotation(-14.1125F, -7.15F, -33.5F, -0.5814F, 1.3511F, -1.0444F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(138, 228).addBox(-2.2645F, -0.9378F, 0.0F, 4.5184F, 1.9979F, 0.0F, N), PartPose.offsetAndRotation(14.1125F, -7.15F, -33.5F, -0.5814F, -1.3511F, 1.0444F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(204, 194).addBox(-2.5113F, -2.118F, 0.0F, 5.4049F, 4.2272F, 0.0F, N), PartPose.offsetAndRotation(-14.6875F, -10.5F, -33.5F, 1.4758F, -0.0018F, 1.5061F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(215, 194).addBox(-2.8936F, -2.118F, 0.0F, 5.4049F, 4.2272F, 0.0F, N), PartPose.offsetAndRotation(14.6875F, -10.5F, -33.5F, 1.4758F, 0.0018F, -1.5061F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(176, 190).addBox(-3.0631F, -2.1077F, 0.0F, 6.8087F, 4.2208F, 0.0F, N), PartPose.offsetAndRotation(-14.6625F, -16.05F, -33.5F, -1.4836F, -0.0009F, -1.5095F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(190, 190).addBox(-3.7455F, -2.1077F, 0.0F, 6.8087F, 4.2208F, 0.0F, N), PartPose.offsetAndRotation(14.6625F, -16.05F, -33.5F, -1.4836F, 0.0009F, 1.5095F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(148, 228).addBox(-2.3955F, -0.822F, 0.0F, 4.7835F, 1.6877F, 0.0F, N), PartPose.offsetAndRotation(-14.0125F, -19.8F, -33.5F, 0.6416F, 1.2416F, 1.2521F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(158, 228).addBox(-2.3879F, -0.822F, 0.0F, 4.7835F, 1.6877F, 0.0F, N), PartPose.offsetAndRotation(14.0125F, -19.8F, -33.5F, 0.6416F, -1.2416F, -1.2521F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(242, 226).addBox(-2.7029F, -1.0F, 0.0F, 5.4058F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -10.3F, -30.4F, 1.5708F, 0.0F, 1.5245F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(62, 228).addBox(-2.7029F, -1.0F, 0.0F, 5.4058F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -10.3F, -30.4F, -1.5708F, 0.0F, 1.6171F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(234, 210).addBox(-3.5543F, -1.0F, 0.0F, 7.4083F, 2.0002F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -16.55F, -30.4F, -1.5634F, 0.0F, -1.5215F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(92, 213).addBox(-3.854F, -1.0F, 0.0F, 7.4083F, 2.0002F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -16.55F, -30.4F, -1.5634F, 0.0F, 1.5215F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(163, 232).addBox(-1.2452F, -0.7938F, 0.0F, 2.4903F, 1.5877F, 0.0F, N), PartPose.offsetAndRotation(-14.225F, -20.8F, -30.4F, 1.0058F, 1.2793F, 1.5708F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(168, 232).addBox(-1.2452F, -0.7938F, 0.0F, 2.4903F, 1.5877F, 0.0F, N), PartPose.offsetAndRotation(14.225F, -20.8F, -30.4F, 1.0058F, -1.2793F, -1.5708F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(0, 177).addBox(-5.4917F, -2.7029F, 0.0F, 10.9833F, 5.4058F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -10.3F, -23.8083F, 0.0463F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(70, 178).addBox(-5.4917F, -2.7029F, 0.0F, 10.9833F, 5.4058F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -10.3F, -23.8083F, 0.0463F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(94, 155).addBox(-5.4917F, -3.804F, 0.0F, 10.9833F, 7.6081F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -16.8F, -23.8083F, -0.046F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(0, 161).addBox(-5.4917F, -3.804F, 0.0F, 10.9833F, 7.6081F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -16.8F, -23.8083F, -0.046F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(44, 224).addBox(-5.4917F, -0.8189F, 0.0F, 10.9833F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(-14.225F, -21.3F, -23.8083F, -0.5457F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(66, 224).addBox(-5.4917F, -0.8189F, 0.0F, 10.9833F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(14.225F, -21.3F, -23.8083F, -0.5457F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(88, 224).addBox(-5.4917F, -0.8835F, 0.0F, 10.9833F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(-14.375F, -6.8F, -12.825F, 0.4383F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(110, 224).addBox(-5.4917F, -0.8835F, 0.0F, 10.9833F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(14.375F, -6.8F, -12.825F, 0.4383F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(22, 179).addBox(-5.4917F, -2.7029F, 0.0F, 10.9833F, 5.4058F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -10.3F, -12.825F, 0.0463F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(92, 179).addBox(-5.4917F, -2.7029F, 0.0F, 10.9833F, 5.4058F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -10.3F, -12.825F, 0.0463F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(213, 162).addBox(-5.4917F, -3.804F, 0.0F, 10.9833F, 7.6081F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -16.8F, -12.825F, -0.046F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(46, 163).addBox(-5.4917F, -3.804F, 0.0F, 10.9833F, 7.6081F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -16.8F, -12.825F, -0.046F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(132, 224).addBox(-5.4917F, -0.8189F, 0.0F, 10.9833F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(-14.225F, -21.3F, -12.825F, -0.5457F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(154, 224).addBox(-5.4917F, -0.8189F, 0.0F, 10.9833F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(14.225F, -21.3F, -12.825F, -0.5457F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(176, 224).addBox(-5.4917F, -0.8835F, 0.0F, 10.9833F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(-14.375F, -6.8F, -1.8417F, 0.4383F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(198, 224).addBox(-5.4917F, -0.8835F, 0.0F, 10.9833F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(14.375F, -6.8F, -1.8417F, 0.4383F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(114, 179).addBox(-5.4917F, -2.7029F, 0.0F, 10.9833F, 5.4058F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -10.3F, -1.8417F, 0.0463F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(0, 183).addBox(-5.4917F, -2.7029F, 0.0F, 10.9833F, 5.4058F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -10.3F, -1.8417F, 0.0463F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(68, 163).addBox(-5.4917F, -3.804F, 0.0F, 10.9833F, 7.6081F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -16.8F, -1.8417F, -0.046F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(90, 163).addBox(-5.4917F, -3.804F, 0.0F, 10.9833F, 7.6081F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -16.8F, -1.8417F, -0.046F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(220, 224).addBox(-5.4917F, -0.8189F, 0.0F, 10.9833F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(-14.225F, -21.3F, -1.8417F, -0.5457F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(0, 226).addBox(-5.4917F, -0.8189F, 0.0F, 10.9833F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(14.225F, -21.3F, -1.8417F, -0.5457F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(22, 226).addBox(-5.4917F, -0.8835F, 0.0F, 10.9833F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(-14.375F, -6.8F, 9.1417F, 0.4383F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(44, 226).addBox(-5.4917F, -0.8835F, 0.0F, 10.9833F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(14.375F, -6.8F, 9.1417F, 0.4383F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(214, 183).addBox(-5.4917F, -2.7029F, 0.0F, 10.9833F, 5.4058F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -10.3F, 9.1417F, 0.0463F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(44, 184).addBox(-5.4917F, -2.7029F, 0.0F, 10.9833F, 5.4058F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -10.3F, 9.1417F, 0.0463F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(189, 163).addBox(-5.4917F, -3.804F, 0.0F, 10.9833F, 7.6081F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -16.8F, 9.1417F, -0.046F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(22, 164).addBox(-5.4917F, -3.804F, 0.0F, 10.9833F, 7.6081F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -16.8F, 9.1417F, -0.046F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(66, 226).addBox(-5.4917F, -0.8189F, 0.0F, 10.9833F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(-14.225F, -21.3F, 9.1417F, -0.5457F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(88, 226).addBox(-5.4917F, -0.8189F, 0.0F, 10.9833F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(14.225F, -21.3F, 9.1417F, -0.5457F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(110, 226).addBox(-5.4917F, -0.8835F, 0.0F, 10.9833F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(-14.375F, -6.8F, 20.125F, 0.4383F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(132, 226).addBox(-5.4917F, -0.8835F, 0.0F, 10.9833F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(14.375F, -6.8F, 20.125F, 0.4383F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(66, 184).addBox(-5.4917F, -2.7029F, 0.0F, 10.9833F, 5.4058F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -10.3F, 20.125F, 0.0463F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(136, 184).addBox(-5.4917F, -2.7029F, 0.0F, 10.9833F, 5.4058F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -10.3F, 20.125F, 0.0463F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(112, 164).addBox(-5.4917F, -3.804F, 0.0F, 10.9833F, 7.6081F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -16.8F, 20.125F, -0.046F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(134, 164).addBox(-5.4917F, -3.804F, 0.0F, 10.9833F, 7.6081F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -16.8F, 20.125F, -0.046F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(154, 226).addBox(-5.4917F, -0.8189F, 0.0F, 10.9833F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(-14.225F, -21.3F, 20.125F, -0.5457F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(176, 226).addBox(-5.4917F, -0.8189F, 0.0F, 10.9833F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(14.225F, -21.3F, 20.125F, -0.5457F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(198, 226).addBox(-5.4917F, -0.8835F, 0.0F, 10.9833F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(-14.375F, -6.8F, 31.1083F, 0.4383F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(220, 226).addBox(-5.4917F, -0.8835F, 0.0F, 10.9833F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(14.375F, -6.8F, 31.1083F, 0.4383F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(158, 184).addBox(-5.4917F, -2.7029F, 0.0F, 10.9833F, 5.4058F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -10.3F, 31.1083F, 0.0463F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(180, 184).addBox(-5.4917F, -2.7029F, 0.0F, 10.9833F, 5.4058F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -10.3F, 31.1083F, 0.0463F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(156, 164).addBox(-5.4917F, -3.804F, 0.0F, 10.9833F, 7.6081F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -16.8F, 31.1083F, -0.046F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(0, 169).addBox(-5.4917F, -3.804F, 0.0F, 10.9833F, 7.6081F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -16.8F, 31.1083F, -0.046F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(0, 228).addBox(-5.4917F, -0.8189F, 0.0F, 10.9833F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(-14.225F, -21.3F, 31.1083F, -0.5457F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(22, 228).addBox(-5.4917F, -0.8189F, 0.0F, 10.9833F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(14.225F, -21.3F, 31.1083F, -0.5457F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(66, 120).addBox(-10.4887F, -3.575F, 0.0F, 24.0003F, 12.8389F, 0.0F, N), PartPose.offsetAndRotation(14.1993F, -28.6879F, -24.328F, 1.5708F, -0.4293F, -1.6202F));
        body.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(115, 120).addBox(-13.5116F, -3.575F, 0.0F, 24.0003F, 12.8389F, 0.0F, N), PartPose.offsetAndRotation(-14.1993F, -28.6879F, -24.328F, 1.5708F, 0.4293F, 1.6202F));
        body.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(129, 92).addBox(-10.0825F, -6.84F, 0.0F, 20.185F, 13.68F, 0.0F, N), PartPose.offsetAndRotation(14.1082F, -30.5299F, -11.08F, -1.5708F, 0.0F, 1.5214F));
        body.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(170, 92).addBox(-10.1025F, -6.84F, 0.0F, 20.185F, 13.68F, 0.0F, N), PartPose.offsetAndRotation(-14.1082F, -30.5299F, -11.08F, -1.5708F, 0.0F, -1.5214F));
        body.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(211, 92).addBox(-10.0825F, -6.84F, 0.0F, 20.1447F, 13.68F, 0.0F, N), PartPose.offsetAndRotation(14.1072F, -30.55F, 2.6F, 1.5708F, 0.0F, -1.6202F));
        body.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(50, 100).addBox(-10.0623F, -6.84F, 0.0F, 20.1447F, 13.68F, 0.0F, N), PartPose.offsetAndRotation(-14.1072F, -30.55F, 2.6F, 1.5708F, 0.0F, 1.6202F));
        body.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(0, 102).addBox(-10.0422F, -6.84F, 0.0F, 20.1044F, 13.68F, 0.0F, N), PartPose.offsetAndRotation(14.1062F, -30.5701F, 16.28F, -1.5708F, 0.0F, 1.5214F));
        body.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(91, 106).addBox(-10.0623F, -6.84F, 0.0F, 20.1044F, 13.68F, 0.0F, N), PartPose.offsetAndRotation(-14.1062F, -30.5701F, 16.28F, -1.5708F, 0.0F, -1.5214F));
        body.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(132, 106).addBox(-8.2417F, -8.088F, 0.0F, 20.0642F, 13.68F, 0.0F, N), PartPose.offsetAndRotation(14.1941F, -28.7921F, 31.208F, 1.5708F, 0.0F, -1.6202F));
        body.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(173, 106).addBox(-11.8224F, -8.088F, 0.0F, 20.0642F, 13.68F, 0.0F, N), PartPose.offsetAndRotation(-14.1941F, -28.7921F, 31.208F, 1.5708F, 0.0F, 1.6202F));
        body.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(176, 218).addBox(-10.5603F, -0.975F, 0.0F, 21.1206F, 1.95F, 0.0F, N), PartPose.offsetAndRotation(13.5849F, -31.0F, -27.2F, 0.0F, 0.4298F, 1.5708F));
        body.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(0, 220).addBox(-10.5603F, -0.975F, 0.0F, 21.1206F, 1.95F, 0.0F, N), PartPose.offsetAndRotation(-13.5849F, -31.0F, -27.2F, 0.0F, 0.4298F, 1.5708F));
        body.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(205, 220).addBox(-9.5021F, -0.9701F, 0.0F, 19.0042F, 1.9401F, 0.0F, N), PartPose.offsetAndRotation(13.5799F, -31.1F, 36.6F, -3.1416F, -0.021F, 1.5708F));
        body.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(0, 222).addBox(-9.5022F, -0.9701F, 0.0F, 19.0042F, 1.9401F, 0.0F, N), PartPose.offsetAndRotation(-13.5799F, -31.1F, 36.6F, -3.1416F, -0.021F, 1.5708F));
        body.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(96, 210).addBox(-5.52F, -1.0259F, 0.0F, 11.04F, 2.0518F, 0.0F, N), PartPose.offsetAndRotation(-12.9F, -41.55F, -15.28F, -0.7509F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(119, 210).addBox(-5.52F, -1.0259F, 0.0F, 11.04F, 2.0518F, 0.0F, N), PartPose.offsetAndRotation(12.9F, -41.55F, -15.28F, -0.7509F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(120, 199).addBox(-5.52F, -1.5207F, 0.0F, 11.04F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(-10.7F, -42.55F, -15.28F, -1.4056F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(143, 199).addBox(-5.52F, -1.5207F, 0.0F, 11.04F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(10.7F, -42.55F, -15.28F, -1.7359F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(164, 120).addBox(-9.2F, -5.52F, 0.0F, 18.4F, 11.04F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -42.8F, -15.28F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(142, 210).addBox(-5.52F, -1.0259F, 0.0F, 11.04F, 2.0518F, 0.0F, N), PartPose.offsetAndRotation(-12.9F, -41.55F, -4.24F, -0.7509F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(165, 210).addBox(-5.52F, -1.0259F, 0.0F, 11.04F, 2.0518F, 0.0F, N), PartPose.offsetAndRotation(12.9F, -41.55F, -4.24F, -0.7509F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(166, 199).addBox(-5.52F, -1.5207F, 0.0F, 11.04F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(-10.7F, -42.55F, -4.24F, -1.4056F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(189, 199).addBox(-5.52F, -1.5207F, 0.0F, 11.04F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(10.7F, -42.55F, -4.24F, -1.7359F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(201, 120).addBox(-9.2F, -5.52F, 0.0F, 18.4F, 11.04F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -42.8F, -4.24F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(188, 210).addBox(-5.52F, -1.0259F, 0.0F, 11.04F, 2.0518F, 0.0F, N), PartPose.offsetAndRotation(-12.9F, -41.55F, 6.8F, -0.7509F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(211, 210).addBox(-5.52F, -1.0259F, 0.0F, 11.04F, 2.0518F, 0.0F, N), PartPose.offsetAndRotation(12.9F, -41.55F, 6.8F, -0.7509F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(212, 199).addBox(-5.52F, -1.5207F, 0.0F, 11.04F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(-10.7F, -42.55F, 6.8F, -1.4056F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(0, 203).addBox(-5.52F, -1.5207F, 0.0F, 11.04F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(10.7F, -42.55F, 6.8F, -1.7359F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(17, 128).addBox(-9.2F, -5.52F, 0.0F, 18.4F, 11.04F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -42.8F, 6.8F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(0, 213).addBox(-5.52F, -1.0259F, 0.0F, 11.04F, 2.0518F, 0.0F, N), PartPose.offsetAndRotation(-12.9F, -41.55F, 17.84F, -0.7509F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(23, 213).addBox(-5.52F, -1.0259F, 0.0F, 11.04F, 2.0518F, 0.0F, N), PartPose.offsetAndRotation(12.9F, -41.55F, 17.84F, -0.7509F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(23, 203).addBox(-5.52F, -1.5207F, 0.0F, 11.04F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(-10.7F, -42.55F, 17.84F, -1.4056F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(46, 203).addBox(-5.52F, -1.5207F, 0.0F, 11.04F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(10.7F, -42.55F, 17.84F, -1.7359F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(164, 132).addBox(-9.2F, -5.52F, 0.0F, 18.4F, 11.04F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -42.8F, 17.84F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(46, 213).addBox(-5.52F, -1.0259F, 0.0F, 11.04F, 2.0518F, 0.0F, N), PartPose.offsetAndRotation(-12.9F, -41.55F, 28.88F, -0.7509F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(69, 213).addBox(-5.52F, -1.0259F, 0.0F, 11.04F, 2.0518F, 0.0F, N), PartPose.offsetAndRotation(12.9F, -41.55F, 28.88F, -0.7509F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(69, 203).addBox(-5.52F, -1.5207F, 0.0F, 11.04F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(-10.7F, -42.55F, 28.88F, -1.4056F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(92, 203).addBox(-5.52F, -1.5207F, 0.0F, 11.04F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(10.7F, -42.55F, 28.88F, -1.7359F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(201, 132).addBox(-9.2F, -5.52F, 0.0F, 18.4F, 11.04F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -42.8F, 28.88F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(14, 207).addBox(-13.6F, -1.4866F, 0.0F, 27.2F, 2.9732F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -41.7F, -21.8F, -0.7378F, 0.0F, 0.0F));
        body.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(69, 207).addBox(-13.6F, -1.4866F, 0.0F, 27.2F, 2.9732F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -41.7F, 35.4F, 2.4038F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(180, 0).addBox(-14.8F, -10.0005F, 0.0F, 29.6F, 20.001F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -31.0F, 36.6F, 3.1316F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(131, 77).addBox(-14.9F, -7.2F, 0.0F, 29.8F, 14.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -14.2F, 36.6F, 3.1416F, 0.0F, 3.1416F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(56, 216).addBox(-12.9F, -18.4F, -37.4F, 25.8F, 1.4F, 0.0F, N)
            .texOffs(194, 233).addBox(-12.0F, -19.0F, -37.4F, 24.0F, 0.6F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(242, 233).addBox(-2.7029F, -0.05F, 0.0F, 5.4058F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -10.3F, -29.35F, 1.5708F, 0.0F, 1.5245F));
        body_detail.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(32, 234).addBox(-2.7029F, -0.05F, 0.0F, 5.4058F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -10.3F, -29.35F, -1.5708F, 0.0F, 1.6171F));
        body_detail.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(0, 234).addBox(-3.7541F, -0.0501F, 0.0F, 7.6081F, 0.1003F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -16.75F, -29.35F, -1.5242F, 0.0F, -1.5242F));
        body_detail.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(16, 234).addBox(-3.854F, -0.0501F, 0.0F, 7.6081F, 0.1003F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -16.75F, -29.35F, -1.5242F, 0.0F, 1.5242F));
        body_detail.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(111, 234).addBox(-0.9044F, -0.0721F, 0.0F, 1.8088F, 0.1441F, 0.0F, N), PartPose.offsetAndRotation(-14.225F, -21.2F, -29.35F, -0.7668F, 0.0F, -1.0251F));
        body_detail.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(115, 234).addBox(-0.9044F, -0.0721F, 0.0F, 1.8088F, 0.1441F, 0.0F, N), PartPose.offsetAndRotation(14.225F, -21.2F, -29.35F, -0.7668F, 0.0F, 1.0251F));
        body_detail.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(88, 218).addBox(-10.571F, -0.3F, -0.3F, 21.142F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.9049F, -31.0F, -27.2F, -1.5708F, 0.4293F, 1.5214F));
        body_detail.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(132, 218).addBox(-10.571F, -0.3F, -0.3F, 21.142F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.9049F, -31.0F, -27.2F, -1.5708F, 0.4293F, 1.6202F));
        body_detail.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(125, 220).addBox(-9.5137F, -0.3F, -0.3F, 19.0274F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.8999F, -31.1F, 36.6F, -1.5708F, -0.021F, 1.5214F));
        body_detail.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(165, 220).addBox(-9.5138F, -0.3F, -0.3F, 19.0274F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.8999F, -31.1F, 36.6F, -1.5708F, -0.021F, 1.6202F));
        body_detail.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(103, 232).addBox(-1.4779F, -0.4609F, 0.0F, 2.9749F, 1.3826F, 0.0F, N), PartPose.offsetAndRotation(13.1333F, -41.2333F, -21.4667F, 1.4787F, -0.7373F, -2.2597F));
        body_detail.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(73, 228).addBox(-2.6678F, -0.9425F, 0.0F, 5.3104F, 1.4137F, 0.0F, N), PartPose.offsetAndRotation(11.6667F, -41.9F, -21.4667F, -0.8858F, 0.3861F, 0.4636F));
        body_detail.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(109, 232).addBox(-1.497F, -0.4609F, 0.0F, 2.9749F, 1.3826F, 0.0F, N), PartPose.offsetAndRotation(-13.1333F, -41.2333F, -21.4667F, 1.4787F, 0.7373F, 2.2597F));
        body_detail.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(84, 228).addBox(-2.6426F, -0.9425F, 0.0F, 5.3104F, 1.4137F, 0.0F, N), PartPose.offsetAndRotation(-11.6667F, -41.9F, -21.4667F, -0.8858F, -0.3861F, -0.4636F));
        body_detail.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(115, 232).addBox(-1.4969F, -0.4609F, 0.0F, 2.9749F, 1.3826F, 0.0F, N), PartPose.offsetAndRotation(13.1333F, -41.2333F, 35.0667F, -1.6629F, -0.7373F, 0.8819F));
        body_detail.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(95, 228).addBox(-2.6427F, -0.9425F, 0.0F, 5.3104F, 1.4137F, 0.0F, N), PartPose.offsetAndRotation(11.6667F, -41.9F, 35.0667F, 2.2558F, 0.3861F, -2.6779F));
        body_detail.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(121, 232).addBox(-1.478F, -0.4609F, 0.0F, 2.9749F, 1.3826F, 0.0F, N), PartPose.offsetAndRotation(-13.1333F, -41.2333F, 35.0667F, -1.6629F, 0.7373F, -0.8819F));
        body_detail.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(106, 228).addBox(-2.6677F, -0.9425F, 0.0F, 5.3104F, 1.4137F, 0.0F, N), PartPose.offsetAndRotation(-11.6667F, -41.9F, 35.0667F, 2.2558F, -0.3861F, 2.6779F));
        body_detail.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(0, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSWDU), PartPose.offsetAndRotation(14.7F, -6.0F, -25.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(7, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -25.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(14, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -25.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(21, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -25.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(28, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -25.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(35, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -25.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(42, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -25.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(49, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -25.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(56, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -25.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(63, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -25.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(70, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSEDU), PartPose.offsetAndRotation(14.7F, -6.0F, -25.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(77, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSWDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -25.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(84, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -25.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(91, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -25.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(98, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -25.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(105, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -25.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(112, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -25.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(119, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -25.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(126, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -25.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(133, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -25.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(140, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -25.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(147, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSEDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -25.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(161, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSWDU), PartPose.offsetAndRotation(14.7F, -6.0F, 24.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(168, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 24.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(175, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 24.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(182, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 24.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(189, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 24.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(196, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 24.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(203, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 24.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(210, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 24.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(217, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 24.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(224, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 24.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(231, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSEDU), PartPose.offsetAndRotation(14.7F, -6.0F, 24.0F, -1.5708F, -0.0159F, 1.5708F));
    }

    private static void body2(PartDefinition root) {
        PartDefinition body = root.getChild("body");
        PartDefinition body_detail = root.getChild("body").getChild("detail");
        body_detail.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(238, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSWDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 24.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(245, 230).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 24.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(0, 232).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 24.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(7, 232).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 24.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(14, 232).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 24.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(21, 232).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 24.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(28, 232).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 24.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(35, 232).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 24.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(42, 232).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 24.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(49, 232).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 24.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(56, 232).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSEDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 24.0F, -1.5708F, -0.0159F, 1.5708F));
        PartDefinition hood = body.addOrReplaceChild("hood", CubeListBuilder.create(), PartPose.offset(0.0F, -22.15F, -29.4F));
        hood.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(42, 210).addBox(-6.9499F, -1.1488F, 0.0F, 13.3135F, 2.3158F, 0.0F, N), PartPose.offsetAndRotation(-6.325F, 2.75F, -7.1F, -0.8997F, 0.0011F, -0.0465F));
        hood.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(69, 210).addBox(-6.3636F, -1.1488F, 0.0F, 13.3135F, 2.3158F, 0.0F, N), PartPose.offsetAndRotation(6.325F, 2.75F, -7.1F, -0.8997F, -0.0011F, 0.0465F));
        hood.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(210, 189).addBox(-7.0107F, -2.1955F, 0.0F, 13.8038F, 4.4293F, 0.0F, N), PartPose.offsetAndRotation(-6.775F, 1.4125F, -4.1F, -1.2743F, 0.0027F, -0.0342F));
        hood.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(148, 190).addBox(-6.7931F, -2.1955F, 0.0F, 13.8038F, 4.4293F, 0.0F, N), PartPose.offsetAndRotation(6.775F, 1.4125F, -4.1F, -1.2743F, -0.0027F, 0.0342F));
        hood.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(210, 207).addBox(-6.9098F, -1.044F, 0.0F, 13.8197F, 2.088F, 0.0F, N), PartPose.offsetAndRotation(-6.9F, 0.475F, -1.0F, -1.2794F, 0.0F, -0.0254F));
        hood.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(14, 210).addBox(-6.9098F, -1.044F, 0.0F, 13.8197F, 2.088F, 0.0F, N), PartPose.offsetAndRotation(6.9F, 0.475F, -1.0F, -1.2794F, 0.0F, 0.0254F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(227, 177).addBox(0.0F, -17.4F, -37.8F, 12.0F, 5.0F, 1.0F, NSEDU)
            .texOffs(44, 178).addBox(-12.0F, -17.4F, -37.8F, 12.0F, 5.0F, 1.0F, NSWDU)
            .texOffs(163, 213).addBox(-1.6F, -15.6F, -38.2F, 3.2F, 2.0F, 0.5F, NWEDU)
            .texOffs(44, 171).addBox(0.0F, -9.6F, -38.6F, 13.0F, 4.4F, 2.0F, NSEDU)
            .texOffs(74, 171).addBox(-13.0F, -9.6F, -38.6F, 13.0F, 4.4F, 2.0F, NSWDU)
            .texOffs(146, 195).addBox(-7.4F, -11.8F, -37.9F, 14.8F, 2.0F, 1.1F, CubeDeformation.NONE)
            .texOffs(235, 199).addBox(-3.4F, -8.9F, -38.7F, 6.8F, 3.4F, 0.3F, NWDU)
            .texOffs(186, 203).addBox(-3.0F, -8.5F, -38.9F, 6.0F, 2.6F, 0.4F, NWEDU)
            .texOffs(245, 152).addBox(17.0F, -32.0F, -26.6F, 2.0F, 7.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(30, 191).addBox(17.2F, -31.7F, -25.25F, 1.6F, 4.32F, 0.15F, SE)
            .texOffs(202, 213).addBox(17.2F, -27.1F, -25.25F, 1.6F, 1.8F, 0.15F, SE)
            .texOffs(206, 154).addBox(-19.0F, -32.0F, -26.6F, 2.0F, 7.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(239, 194).addBox(-18.8F, -31.7F, -25.25F, 1.6F, 4.32F, 0.15F, SE)
            .texOffs(206, 213).addBox(-18.8F, -27.1F, -25.25F, 1.6F, 1.8F, 0.15F, SE)
            .texOffs(0, 87).addBox(0.0F, -24.0F, 36.5F, 11.6F, 13.6F, 0.6F, NSU)
            .texOffs(214, 106).addBox(0.0F, -37.4F, 36.5F, 11.6F, 13.4F, 0.6F, NSD)
            .texOffs(25, 87).addBox(-11.6F, -24.0F, 36.5F, 11.6F, 13.6F, 0.6F, NSU)
            .texOffs(41, 114).addBox(-11.6F, -37.4F, 36.5F, 11.6F, 13.4F, 0.6F, NSD)
            .texOffs(22, 172).addBox(10.2F, -8.0F, 32.2F, 4.8F, 6.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(33, 172).addBox(-15.0F, -8.0F, 32.2F, 4.8F, 6.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(227, 170).addBox(4.75F, -8.6F, 36.2F, 9.65F, 3.0F, 3.4F, NSEDU)
            .texOffs(104, 172).addBox(-4.75F, -8.6F, 36.2F, 9.5F, 3.0F, 3.4F, NSDU)
            .texOffs(178, 171).addBox(-14.4F, -8.6F, 36.2F, 9.65F, 3.0F, 3.4F, NSWDU)
            .texOffs(115, 203).addBox(-3.4F, -8.8F, 39.45F, 6.8F, 3.4F, 0.3F, CubeDeformation.NONE)
            .texOffs(199, 203).addBox(-3.0F, -8.4F, 39.55F, 6.0F, 2.6F, 0.4F, SWEDU)
            .texOffs(131, 144).addBox(-13.6F, -21.4F, -28.6F, 27.2F, 9.4F, 0.6F, NSWU)
            .texOffs(150, 178).addBox(-13.6F, -23.0F, -30.6F, 27.2F, 1.2F, 4.4F, NSWDU)
            .texOffs(35, 190).addBox(-13.6F, -21.8F, -29.4F, 27.2F, 2.2F, 2.8F, NS)
            .texOffs(34, 195).addBox(-13.6F, -19.6F, -29.4F, 27.2F, 1.6F, 2.0F, NSU)
            .texOffs(0, 189).addBox(4.0F, -24.0F, -28.6F, 6.0F, 1.6F, 2.7F, NSWED)
            .texOffs(46, 155).addBox(3.7F, -14.4F, -20.5F, 6.6F, 2.4F, 5.2F, NSWE)
            .texOffs(70, 155).addBox(-10.3F, -14.4F, -20.5F, 6.6F, 2.4F, 5.2F, NWE)
            .texOffs(102, 133).addBox(0.0F, -21.5F, -11.4F, 13.6F, 9.5F, 0.6F, NS)
            .texOffs(131, 133).addBox(0.0F, -31.0F, -11.4F, 13.6F, 9.5F, 0.6F, NSE)
            .texOffs(131, 154).addBox(0.0F, -40.4F, -11.4F, 13.6F, 9.4F, 0.6F, NSED)
            .texOffs(0, 140).addBox(-13.6F, -21.5F, -11.4F, 13.6F, 9.5F, 0.6F, NS)
            .texOffs(102, 144).addBox(-13.6F, -31.0F, -11.4F, 13.6F, 9.5F, 0.6F, NSW)
            .texOffs(160, 154).addBox(-13.6F, -40.4F, -11.4F, 13.6F, 9.4F, 0.6F, NSWD), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(8, 27).addBox(-35.618F, -13.1615F, 0.0F, 68.4003F, 20.1993F, 0.0F, N), PartPose.offsetAndRotation(13.807F, -27.5111F, 4.0F, -0.0494F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(0, 48).addBox(-32.7823F, -13.1615F, 0.0F, 68.4003F, 20.1993F, 0.0F, N), PartPose.offsetAndRotation(-13.807F, -27.5111F, 4.0F, -0.0494F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(69, 69).addBox(-7.24F, -8.4904F, 0.0F, 15.4F, 15.4188F, 0.0F, N), PartPose.offsetAndRotation(13.9287F, -30.1101F, -20.16F, -0.0494F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(100, 69).addBox(-8.16F, -8.4904F, 0.0F, 15.4F, 15.4188F, 0.0F, N), PartPose.offsetAndRotation(-13.9287F, -30.1101F, -20.16F, -0.0494F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(124, 0).addBox(-13.7599F, -10.5603F, 0.0F, 27.5198F, 21.1206F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -30.95F, -27.0909F, -0.4298F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(180, 21).addBox(-13.75F, -9.5021F, 0.0F, 27.5F, 19.0042F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -31.0975F, 36.48F, 3.1205F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(8, 0).addBox(-28.9F, -13.1F, 0.0F, 57.8F, 26.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -40.45F, 6.8F, 1.5708F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSWDU), PartPose.offsetAndRotation(12.25F, -6.0F, -25.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSD), PartPose.offsetAndRotation(12.25F, -6.0F, -25.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSD), PartPose.offsetAndRotation(12.25F, -6.0F, -25.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSD), PartPose.offsetAndRotation(12.25F, -6.0F, -25.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSD), PartPose.offsetAndRotation(12.25F, -6.0F, -25.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSD), PartPose.offsetAndRotation(12.25F, -6.0F, -25.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSD), PartPose.offsetAndRotation(12.25F, -6.0F, -25.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSEDU), PartPose.offsetAndRotation(12.25F, -6.0F, -25.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(191, 77).addBox(-7.4F, -7.4F, 0.0F, 14.8F, 14.8F, 0.0F, N), PartPose.offsetAndRotation(9.8F, -6.0F, -25.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSWDU), PartPose.offsetAndRotation(-12.25F, -6.0F, -25.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSU), PartPose.offsetAndRotation(-12.25F, -6.0F, -25.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSU), PartPose.offsetAndRotation(-12.25F, -6.0F, -25.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSU), PartPose.offsetAndRotation(-12.25F, -6.0F, -25.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSU), PartPose.offsetAndRotation(-12.25F, -6.0F, -25.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSU), PartPose.offsetAndRotation(-12.25F, -6.0F, -25.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSU), PartPose.offsetAndRotation(-12.25F, -6.0F, -25.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSEDU), PartPose.offsetAndRotation(-12.25F, -6.0F, -25.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(221, 77).addBox(-7.4F, -7.4F, 0.0F, 14.8F, 14.8F, 0.0F, N), PartPose.offsetAndRotation(-9.8F, -6.0F, -25.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSWDU), PartPose.offsetAndRotation(12.25F, -6.0F, 24.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSD), PartPose.offsetAndRotation(12.25F, -6.0F, 24.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSD), PartPose.offsetAndRotation(12.25F, -6.0F, 24.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSD), PartPose.offsetAndRotation(12.25F, -6.0F, 24.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, SD), PartPose.offsetAndRotation(12.25F, -6.0F, 24.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSD), PartPose.offsetAndRotation(12.25F, -6.0F, 24.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSD), PartPose.offsetAndRotation(12.25F, -6.0F, 24.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSEDU), PartPose.offsetAndRotation(12.25F, -6.0F, 24.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(69, 85).addBox(-7.4F, -7.4F, 0.0F, 14.8F, 14.8F, 0.0F, N), PartPose.offsetAndRotation(9.8F, -6.0F, 24.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSWDU), PartPose.offsetAndRotation(-12.25F, -6.0F, 24.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSU), PartPose.offsetAndRotation(-12.25F, -6.0F, 24.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSU), PartPose.offsetAndRotation(-12.25F, -6.0F, 24.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSU), PartPose.offsetAndRotation(-12.25F, -6.0F, 24.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSU), PartPose.offsetAndRotation(-12.25F, -6.0F, 24.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSU), PartPose.offsetAndRotation(-12.25F, -6.0F, 24.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSU), PartPose.offsetAndRotation(-12.25F, -6.0F, 24.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(202, 184).addBox(-1.6849F, -2.45F, -7.6F, 3.3698F, 4.9F, 0.2F, NSEDU), PartPose.offsetAndRotation(-12.25F, -6.0F, 24.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(99, 85).addBox(-7.4F, -7.4F, 0.0F, 14.8F, 14.8F, 0.0F, N), PartPose.offsetAndRotation(-9.8F, -6.0F, 24.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(227, 59).addBox(0.0F, 0.5F, -7.6F, 9.4F, 15.5F, 2.0F, NSEU)
            .texOffs(0, 69).addBox(0.0F, -15.0F, -7.6F, 9.4F, 15.5F, 2.0F, NSED)
            .texOffs(23, 69).addBox(-9.4F, 0.5F, -7.6F, 9.4F, 15.5F, 2.0F, NSWU)
            .texOffs(46, 69).addBox(-9.4F, -15.0F, -7.6F, 9.4F, 15.5F, 2.0F, NSWD)
            .texOffs(187, 144).addBox(0.0F, 19.25F, -12.0F, 13.6F, 8.75F, 0.6F, NSEU)
            .texOffs(45, 145).addBox(0.0F, 10.6F, -12.0F, 13.6F, 8.65F, 0.6F, NSD)
            .texOffs(0, 151).addBox(-13.6F, 19.25F, -12.0F, 13.6F, 8.75F, 0.6F, NSWU)
            .texOffs(216, 152).addBox(-13.6F, 10.6F, -12.0F, 13.6F, 8.65F, 0.6F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(130, 172).addBox(-1.4F, -2.2F, -1.0F, 2.8F, 4.4F, 2.0F, NSWDU), PartPose.offsetAndRotation(-13.8F, -7.4F, -37.0F, 0.0F, 0.384F, 0.0F));
        trim.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(140, 172).addBox(-1.4F, -2.2F, -1.0F, 2.8F, 4.4F, 2.0F, NSEDU), PartPose.offsetAndRotation(13.8F, -7.4F, -37.0F, 0.0F, -0.384F, 0.0F));
        trim.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(183, 213).addBox(-1.2088F, -1.0049F, 0.0F, 2.4168F, 2.0086F, 0.0F, N), PartPose.offsetAndRotation(14.7306F, -15.805F, -33.8069F, -1.4843F, -0.0005F, 1.5074F));
        trim.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(178, 195).addBox(-16.6F, -8.4F, 14.4F, 10.85F, 2.6F, 1.0F, NSWDU)
            .texOffs(0, 199).addBox(-5.75F, -8.4F, 14.4F, 10.75F, 2.6F, 1.0F, NSDU)
            .texOffs(24, 199).addBox(5.0F, -8.4F, 14.4F, 10.8F, 2.6F, 1.0F, NSEDU)
            .texOffs(48, 199).addBox(-16.6F, -8.4F, -15.4F, 10.85F, 2.6F, 1.0F, NSWDU)
            .texOffs(72, 199).addBox(-5.75F, -8.4F, -15.4F, 10.75F, 2.6F, 1.0F, NSDU)
            .texOffs(96, 199).addBox(5.0F, -8.4F, -15.4F, 10.8F, 2.6F, 1.0F, NSEDU)
            .texOffs(130, 203).addBox(-21.2F, -16.55F, -10.6F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(144, 203).addBox(-21.2F, -16.55F, -4.4F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(158, 203).addBox(-21.2F, -16.55F, 3.4F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(172, 203).addBox(-21.2F, -16.55F, 9.6F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(29, 140).addBox(-27.0F, -22.6F, 13.4F, 7.5F, 10.0F, 0.5F, NSWDU)
            .texOffs(239, 119).addBox(-19.5F, -22.6F, 13.4F, 7.7F, 10.0F, 0.5F, NSEDU)
            .texOffs(238, 141).addBox(-27.0F, -22.6F, -13.9F, 7.5F, 10.0F, 0.5F, NSWDU)
            .texOffs(238, 130).addBox(-19.5F, -22.6F, -13.9F, 7.7F, 10.0F, 0.5F, NSEDU)
            .texOffs(171, 213).addBox(-25.8F, -15.8F, 13.2F, 2.4F, 2.4F, 0.3F, NED)
            .texOffs(177, 213).addBox(-25.8F, -15.8F, -13.5F, 2.4F, 2.4F, 0.3F, SED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(145, 41).addBox(-11.3F, -8.6606F, 0.0F, 22.6F, 17.3212F, 0.0F, N), PartPose.offsetAndRotation(14.247F, -30.5569F, 1.7F, -0.0494F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(137, 59).addBox(-11.2F, -8.6606F, 0.0F, 22.4F, 17.3212F, 0.0F, N), PartPose.offsetAndRotation(14.247F, -30.5569F, 24.2F, -0.0494F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(191, 41).addBox(-11.3F, -8.6606F, 0.0F, 22.6F, 17.3212F, 0.0F, N), PartPose.offsetAndRotation(-14.247F, -30.5569F, 1.7F, -0.0494F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(182, 59).addBox(-11.2F, -8.6606F, 0.0F, 22.4F, 17.3212F, 0.0F, N), PartPose.offsetAndRotation(-14.247F, -30.5569F, 24.2F, -0.0494F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(249, 210).addBox(6.0F, -21.8F, -22.15F, 2.0F, 1.6F, 0.75F, NSWED), PartPose.offsetAndRotation(0.0F, -11.1806F, 6.8325F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(189, 154).addBox(-3.5F, -3.35F, -0.7F, 7.0F, 6.7F, 1.4F, NWEU), PartPose.offsetAndRotation(7.0F, -15.1F, -18.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(239, 106).addBox(3.6F, -26.5F, -15.7F, 6.8F, 11.1F, 1.4F, NWED)
            .texOffs(74, 145).addBox(9.6F, -24.5F, -16.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(80, 145).addBox(3.4F, -24.5F, -16.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(18, 191).addBox(4.9F, -30.8F, -15.9F, 4.2F, 2.7F, 1.5F, NWEDU)
            .texOffs(0, 116).addBox(-10.4F, -26.5F, -15.7F, 6.8F, 11.1F, 1.4F, NWED)
            .texOffs(86, 145).addBox(-4.4F, -24.5F, -16.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(92, 145).addBox(-10.6F, -24.5F, -16.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(0, 194).addBox(-9.1F, -30.8F, -15.9F, 4.2F, 2.7F, 1.5F, NWEDU), PartPose.offsetAndRotation(0.0F, 2.8237F, -3.534F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(29, 155).addBox(-3.5F, -3.35F, -0.7F, 7.0F, 6.7F, 1.4F, NWEU), PartPose.offsetAndRotation(-7.0F, -15.1F, -18.15F, -1.6232F, 0.0F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(10, 207).addBox(-15.1F, -24.0F, 5.2F, 0.5F, 2.6F, 1.2F, NSWDU)
            .texOffs(0, 216).addBox(-13.2F, -21.7F, -31.3F, 26.4F, 0.45F, 1.4F, NWEDU)
            .texOffs(250, 198).addBox(14.69F, -19.35F, -14.1F, 0.08F, 1.1F, 2.0F, NSWED)
            .texOffs(250, 202).addBox(-14.81F, -19.35F, -14.1F, 0.08F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(0, 0).addBox(11.5F, -38.2F, 36.6F, 1.0F, 28.2F, 0.85F, CubeDeformation.NONE)
            .texOffs(4, 0).addBox(-12.5F, -38.2F, 36.6F, 1.0F, 28.2F, 0.85F, CubeDeformation.NONE)
            .texOffs(95, 222).addBox(0.0F, -38.3F, 36.6F, 12.0F, 1.0F, 0.85F, NSDU)
            .texOffs(121, 222).addBox(-12.0F, -38.3F, 36.6F, 12.0F, 1.0F, 0.85F, NSDU)
            .texOffs(168, 228).addBox(-2.2F, -12.3F, 37.0F, 4.4F, 0.9F, 0.4F, SWEDU)
            .texOffs(253, 206).addBox(-0.35F, -15.6F, 37.0F, 0.7F, 3.3F, 0.22F, SWED)
            .texOffs(127, 232).addBox(-13.8F, -7.55F, 39.5F, 2.6F, 0.9F, 0.3F, SWEDU)
            .texOffs(133, 232).addBox(11.2F, -7.55F, 39.5F, 2.6F, 0.9F, 0.3F, SWEDU)
            .texOffs(194, 232).addBox(-13.6F, -21.4F, -26.7F, 27.2F, 0.4F, 0.22F, SD)
            .texOffs(139, 232).addBox(11.1F, -21.15F, -26.7F, 2.2F, 1.1F, 0.35F, SWD)
            .texOffs(145, 232).addBox(-13.3F, -21.15F, -26.7F, 2.2F, 1.1F, 0.35F, SED)
            .texOffs(151, 232).addBox(-4.7F, -21.15F, -26.7F, 2.2F, 1.1F, 0.35F, SWED)
            .texOffs(117, 228).addBox(-9.6F, -19.5F, -27.5F, 5.2F, 1.2F, 0.3F, SWE)
            .texOffs(188, 213).addBox(-13.5F, -19.7F, -22.8F, 0.5F, 0.5F, 1.6F, NSED)
            .texOffs(193, 213).addBox(13.0F, -19.7F, -22.8F, 0.5F, 0.5F, 1.6F, NSWD), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(39, 222).addBox(-6.4041F, -0.56F, -0.36F, 12.8082F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.784F, -32.6288F, -24.3555F, -1.5708F, 0.4352F, 1.5214F));
        trim_detail.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(67, 222).addBox(-6.4041F, -0.56F, -0.36F, 12.8082F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.784F, -32.6288F, -24.3555F, -1.5708F, 0.4352F, 1.6202F));
        trim_detail.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(0, 218).addBox(-10.571F, -0.42F, -0.3F, 21.142F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.4856F, -30.9703F, -26.85F, -1.5708F, 0.4293F, 1.5214F));
        trim_detail.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(44, 218).addBox(-10.571F, -0.42F, -0.3F, 21.142F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.4856F, -30.9703F, -26.85F, -1.5708F, 0.4293F, 1.6202F));
        trim_detail.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(159, 216).addBox(-10.571F, -0.24F, -0.5F, 21.142F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.8849F, -31.0F, -27.2F, -1.5708F, 0.4293F, 1.5214F));
        trim_detail.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(204, 216).addBox(-10.571F, -0.24F, -0.5F, 21.142F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.8849F, -31.0F, -27.2F, -1.5708F, 0.4293F, 1.6202F));
        trim_detail.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(43, 220).addBox(-9.5137F, -0.24F, -0.5F, 19.0274F, 0.48F, 1.0F, NSWDU), PartPose.offsetAndRotation(12.8799F, -31.1F, 36.6F, -1.5708F, -0.021F, 1.5214F));
        trim_detail.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(84, 220).addBox(-9.5138F, -0.24F, -0.5F, 19.0274F, 0.48F, 1.0F, NSWDU), PartPose.offsetAndRotation(-12.8799F, -31.1F, 36.6F, -1.5708F, -0.021F, 1.6202F));
        trim_detail.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(147, 222).addBox(8.4F, -23.0F, 14.5F, 11.35F, 0.7F, 0.45F, SWDU)
            .texOffs(171, 222).addBox(19.75F, -23.0F, 14.5F, 11.25F, 0.7F, 0.45F, SEDU)
            .texOffs(79, 234).addBox(-14.3F, -19.25F, -15.3F, 2.6F, 0.5F, 0.45F, NWEDU)
            .texOffs(86, 234).addBox(-14.3F, -19.25F, 14.85F, 2.6F, 0.5F, 0.45F, SWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(63, 232).addBox(-1.3342F, -0.3F, -0.3F, 2.6683F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(15.7F, -25.98F, -25.5F, -3.1416F, -0.2268F, 3.1416F));
        trim_detail.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(70, 232).addBox(-1.3342F, -0.3F, -0.3F, 2.6683F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(15.7F, -30.6F, -25.5F, -3.1416F, -0.2268F, 3.1416F));
        trim_detail.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(77, 232).addBox(-1.3342F, -0.3F, -0.3F, 2.6683F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.7F, -25.98F, -25.5F, 0.0F, -0.2268F, 0.0F));
        trim_detail.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(84, 232).addBox(-1.3342F, -0.3F, -0.3F, 2.6683F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.7F, -30.6F, -25.5F, 0.0F, -0.2268F, 0.0F));
        trim_detail.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(157, 232).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(7.0F, -21.0F, -21.8F, 0.4174F, -0.131F, 0.2864F));
        trim_detail.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(157, 232).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(7.0F, -21.0F, -21.8F, 0.2675F, -0.3489F, 0.8951F));
        trim_detail.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(157, 232).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(7.0F, -21.0F, -21.8F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(157, 232).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(7.0F, -21.0F, -21.8F, -0.2675F, -0.3489F, 2.2465F));
        trim_detail.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(157, 232).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, NSU), PartPose.offsetAndRotation(7.0F, -21.0F, -21.8F, -0.4174F, -0.131F, 2.8552F));
        trim_detail.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(157, 232).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(7.0F, -21.0F, -21.8F, -0.4174F, 0.131F, -2.8552F));
        trim_detail.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(157, 232).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(7.0F, -21.0F, -21.8F, -0.2675F, 0.3489F, -2.2465F));
        trim_detail.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(157, 232).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(7.0F, -21.0F, -21.8F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(157, 232).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(7.0F, -21.0F, -21.8F, 0.2675F, 0.3489F, -0.8951F));
        trim_detail.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(157, 232).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(7.0F, -21.0F, -21.8F, 0.4174F, 0.131F, -0.2864F));
        trim_detail.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(210, 213).addBox(6.65F, -23.9F, -21.92F, 0.7F, 2.5F, 0.24F, NSW), PartPose.offsetAndRotation(-14.0F, -36.5572F, -5.0008F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(210, 213).addBox(6.65F, -23.9F, -21.92F, 0.7F, 2.5F, 0.24F, NSE), PartPose.offsetAndRotation(28.0F, -23.8689F, 0.9158F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(210, 213).addBox(6.65F, -23.9F, -21.92F, 0.7F, 2.5F, 0.24F, NSWE), PartPose.offsetAndRotation(14.0F, -49.2455F, -10.9175F, -0.4363F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(178, 228).addBox(-25.8F, -21.5F, -7.5F, 3.7F, 1.0F, 1.0F, NSD), PartPose.offsetAndRotation(0.0F, -11.1806F, 6.8325F, 1.5708F, -1.1345F, -1.5708F));
        trim_detail.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(93, 234).addBox(7.4F, -21.15F, -23.4F, 2.0F, 0.25F, 0.3F, NSED)
            .texOffs(98, 234).addBox(4.6F, -21.15F, -23.4F, 2.0F, 0.25F, 0.3F, NSWD), PartPose.offsetAndRotation(0.0F, -11.1806F, 6.8325F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(177, 232).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(8.6F, -13.4F, -27.25F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(180, 232).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(7.0F, -13.4F, -27.25F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(183, 232).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(5.4F, -13.4F, -27.25F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(243, 222).addBox(4.4F, -27.2F, -15.5F, 5.2F, 0.7F, 1.1F, NWED)
            .texOffs(186, 232).addBox(7.9F, -28.5F, -15.1F, 0.4F, 1.4F, 0.4F, NWE)
            .texOffs(188, 232).addBox(5.7F, -28.5F, -15.1F, 0.4F, 1.4F, 0.4F, NWE)
            .texOffs(254, 141).addBox(10.3F, -27.0F, -14.3F, 0.8F, 9.0F, 0.15F, NED)
            .texOffs(242, 224).addBox(-9.6F, -27.2F, -15.5F, 5.2F, 0.7F, 1.1F, NWED)
            .texOffs(190, 232).addBox(-6.1F, -28.5F, -15.1F, 0.4F, 1.4F, 0.4F, NWE)
            .texOffs(192, 232).addBox(-8.3F, -28.5F, -15.1F, 0.4F, 1.4F, 0.4F, NWE)
            .texOffs(98, 145).addBox(-11.1F, -27.0F, -14.3F, 0.8F, 9.0F, 0.15F, NWD), PartPose.offsetAndRotation(0.0F, 2.8237F, -3.534F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(252, 152).addBox(-13.5F, 16.4F, -18.0F, 1.2F, 6.6F, 0.8F, NEDU)
            .texOffs(252, 160).addBox(12.3F, 16.4F, -18.0F, 1.2F, 6.6F, 0.8F, NWU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(224, 228).addBox(-2.0F, -0.65F, -0.2F, 4.0F, 1.3F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -38.0F, -25.0F, 0.1396F, 0.0F, 0.0F));
        PartDefinition axle_front = trim.addOrReplaceChild("axle_front", CubeListBuilder.create()
            .texOffs(236, 183).addBox(-1.6F, -7.5F, -26.5F, 3.2F, 3.0F, 3.0F, NSWEU)
            .texOffs(154, 230).addBox(7.7F, -7.0F, -25.8F, 1.6F, 0.4F, 1.6F, NSWU)
            .texOffs(154, 230).addBox(-9.3F, -7.0F, -25.8F, 1.6F, 0.4F, 1.6F, NSEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_front.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(154, 230).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.5F, -7.7F, -25.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(154, 230).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.5F, -8.6F, -25.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(154, 230).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.5F, -9.5F, -25.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(154, 230).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -7.7F, -25.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(154, 230).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -8.6F, -25.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(154, 230).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -9.5F, -25.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(124, 207).addBox(-10.0F, -6.6F, -25.6F, 20.0F, 1.2F, 1.2F, NSWEU), PartPose.ZERO);
        PartDefinition axle_rear = trim.addOrReplaceChild("axle_rear", CubeListBuilder.create()
            .texOffs(22, 185).addBox(-1.6F, -7.5F, 22.5F, 3.2F, 3.0F, 3.0F, CubeDeformation.NONE)
            .texOffs(154, 230).addBox(7.7F, -7.0F, 23.2F, 1.6F, 0.4F, 1.6F, NSWU)
            .texOffs(154, 230).addBox(-9.3F, -7.0F, 23.2F, 1.6F, 0.4F, 1.6F, NSEDU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_rear.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(154, 230).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(8.5F, -7.7F, 24.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(154, 230).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.5F, -8.6F, 24.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(154, 230).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.5F, -9.5F, 24.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(154, 230).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-8.5F, -7.7F, 24.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(154, 230).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -8.6F, 24.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(154, 230).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -9.5F, 24.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(167, 207).addBox(-10.0F, -6.6F, 23.4F, 20.0F, 1.2F, 1.2F, CubeDeformation.NONE), PartPose.ZERO);
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(250, 194).addBox(1.716F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(253, 232).addBox(1.866F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 232).addBox(1.866F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 232).addBox(1.866F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 232).addBox(1.866F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 232).addBox(1.866F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offset(12.75F, 18.0F, -25.0F));
        wheel_fl.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(54, 133).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(78, 133).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(1.578F, 0.0F, 0.0F, -1.5708F, -1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(1.578F, 0.0F, 0.0F, -1.5708F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(1.578F, 0.0F, 0.0F, -1.5708F, -0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(1.578F, 0.0F, 0.0F, -1.5708F, 0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(1.578F, 0.0F, 0.0F, -1.5708F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(1.578F, 0.0F, 0.0F, -1.5708F, 1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(1.578F, 0.0F, 0.0F, 1.5708F, 1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(1.578F, 0.0F, 0.0F, 1.5708F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(1.578F, 0.0F, 0.0F, 1.5708F, 0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(1.578F, 0.0F, 0.0F, 1.5708F, -0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(1.578F, 0.0F, 0.0F, 1.5708F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(1.578F, 0.0F, 0.0F, 1.5708F, -1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(235, 162).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(1.916F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(211, 170).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(0.816F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(198, 213).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(2.196F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-12.75F, 18.0F, -25.0F));
        wheel_fr.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(54, 133).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(78, 133).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(-1.578F, 0.0F, 0.0F, 1.5708F, 1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(-1.578F, 0.0F, 0.0F, 1.5708F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(-1.578F, 0.0F, 0.0F, 1.5708F, 0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(-1.578F, 0.0F, 0.0F, 1.5708F, -0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(-1.578F, 0.0F, 0.0F, 1.5708F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(-1.578F, 0.0F, 0.0F, 1.5708F, -1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(-1.578F, 0.0F, 0.0F, -1.5708F, -1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(-1.578F, 0.0F, 0.0F, -1.5708F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(-1.578F, 0.0F, 0.0F, -1.5708F, -0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(-1.578F, 0.0F, 0.0F, -1.5708F, 0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(-1.578F, 0.0F, 0.0F, -1.5708F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(-1.578F, 0.0F, 0.0F, -1.5708F, 1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(235, 162).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-1.916F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(211, 170).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-0.816F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(250, 194).addBox(1.716F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(253, 232).addBox(1.866F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 232).addBox(1.866F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 232).addBox(1.866F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 232).addBox(1.866F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 232).addBox(1.866F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(198, 213).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(-2.196F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(250, 194).addBox(1.716F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(253, 232).addBox(1.866F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 232).addBox(1.866F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 232).addBox(1.866F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 232).addBox(1.866F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 232).addBox(1.866F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offset(12.75F, 18.0F, 24.0F));
        wheel_rl.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(54, 133).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(78, 133).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(1.578F, 0.0F, 0.0F, -1.5708F, -1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(1.578F, 0.0F, 0.0F, -1.5708F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(1.578F, 0.0F, 0.0F, -1.5708F, -0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(1.578F, 0.0F, 0.0F, -1.5708F, 0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(1.578F, 0.0F, 0.0F, -1.5708F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(1.578F, 0.0F, 0.0F, -1.5708F, 1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(1.578F, 0.0F, 0.0F, 1.5708F, 1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(1.578F, 0.0F, 0.0F, 1.5708F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(1.578F, 0.0F, 0.0F, 1.5708F, 0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(1.578F, 0.0F, 0.0F, 1.5708F, -0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(1.578F, 0.0F, 0.0F, 1.5708F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(1.578F, 0.0F, 0.0F, 1.5708F, -1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(235, 162).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(1.916F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(211, 170).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(0.816F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(198, 213).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(2.196F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-12.75F, 18.0F, 24.0F));
        wheel_rr.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(226, 194).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(54, 133).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(78, 133).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(-1.578F, 0.0F, 0.0F, 1.5708F, 1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(-1.578F, 0.0F, 0.0F, 1.5708F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(-1.578F, 0.0F, 0.0F, 1.5708F, 0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(-1.578F, 0.0F, 0.0F, 1.5708F, -0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(-1.578F, 0.0F, 0.0F, 1.5708F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(-1.578F, 0.0F, 0.0F, 1.5708F, -1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(-1.578F, 0.0F, 0.0F, -1.5708F, -1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(-1.578F, 0.0F, 0.0F, -1.5708F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(-1.578F, 0.0F, 0.0F, -1.5708F, -0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(-1.578F, 0.0F, 0.0F, -1.5708F, 0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(-1.578F, 0.0F, 0.0F, -1.5708F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(233, 228).addBox(-1.0745F, -4.01F, -0.742F, 2.149F, 0.4F, 1.484F, NDU), PartPose.offsetAndRotation(-1.578F, 0.0F, 0.0F, -1.5708F, 1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(235, 162).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-1.916F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(211, 170).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-0.816F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(250, 194).addBox(1.716F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(253, 232).addBox(1.866F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 232).addBox(1.866F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 232).addBox(1.866F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 232).addBox(1.866F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 232).addBox(1.866F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(198, 213).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(-2.196F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(223, 203).addBox(7.4F, -16.0F, -38.02F, 4.2F, 2.6F, 0.42F, NWEDU)
            .texOffs(233, 203).addBox(-11.6F, -16.0F, -38.02F, 4.2F, 2.6F, 0.42F, NWEDU)
            .texOffs(250, 0).addBox(12.7F, -30.0F, 36.4F, 1.6F, 16.0F, 0.9F, CubeDeformation.NONE)
            .texOffs(243, 203).addBox(12.7F, -25.0F, 36.6F, 1.6F, 3.0F, 0.8F, SWE)
            .texOffs(248, 206).addBox(12.7F, -16.8F, 36.6F, 1.6F, 2.4F, 0.8F, SWE)
            .texOffs(250, 17).addBox(-14.3F, -30.0F, 36.4F, 1.6F, 16.0F, 0.9F, CubeDeformation.NONE)
            .texOffs(0, 207).addBox(-14.3F, -25.0F, 36.6F, 1.6F, 3.0F, 0.8F, SWE)
            .texOffs(5, 207).addBox(-14.3F, -16.8F, 36.6F, 1.6F, 2.4F, 0.8F, SWE)
            .texOffs(131, 213).addBox(4.4F, -23.7F, -26.25F, 5.2F, 2.4F, 0.4F, SWE)
            .texOffs(212, 203).addBox(-2.3F, -23.3F, -26.6F, 4.6F, 2.9F, 0.5F, NSWED), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(188, 228).addBox(-2.1529F, -0.9794F, 0.0F, 4.2396F, 1.9646F, 0.0F, N), PartPose.offsetAndRotation(14.0488F, -15.3392F, -36.4786F, -0.8726F, -0.0011F, 1.4982F));
        lights.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(206, 228).addBox(-2.0867F, -0.9794F, 0.0F, 4.2396F, 1.9646F, 0.0F, N), PartPose.offsetAndRotation(-14.0488F, -15.3392F, -36.4786F, -0.8726F, 0.0011F, -1.4982F));
        lights.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(238, 189).addBox(-3.6F, -2.2F, -0.2F, 7.2F, 4.4F, 0.4F, NSWED), PartPose.offsetAndRotation(0.0F, -23.8F, -25.2F, 0.1396F, 0.0F, 0.0F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(195, 222).addBox(0.0F, -17.0F, -38.05F, 11.4F, 0.6F, 0.45F, NEDU)
            .texOffs(219, 222).addBox(-11.4F, -17.0F, -38.05F, 11.4F, 0.6F, 0.45F, NWDU)
            .texOffs(44, 228).addBox(-4.0F, -40.4F, 36.2F, 8.0F, 1.0F, 0.9F, CubeDeformation.NONE), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(43, 234).addBox(-2.1243F, -0.4015F, 0.0F, 4.2146F, 0.804F, 0.0F, N), PartPose.offsetAndRotation(14.7361F, -15.6925F, -35.2176F, -1.4825F, 0.0002F, 1.4995F));
        lights_detail.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(61, 234).addBox(-2.0902F, -0.4015F, 0.0F, 4.2146F, 0.804F, 0.0F, N), PartPose.offsetAndRotation(-14.7361F, -15.6925F, -35.2176F, -1.4825F, -0.0002F, -1.4995F));
    }

    private static void signalL(PartDefinition root) {
        PartDefinition signal_l = root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(12, 194).addBox(12.57F, -25.13F, 36.47F, 1.86F, 3.26F, 1.06F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        signal_l.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(197, 228).addBox(-2.1529F, -0.9794F, 0.0F, 4.2396F, 1.9646F, 0.0F, N), PartPose.offsetAndRotation(14.1252F, -15.3447F, -36.5429F, -0.8726F, -0.0011F, 1.4982F));
        signal_l.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(52, 234).addBox(-2.1244F, -0.4015F, 0.0F, 4.2146F, 0.804F, 0.0F, N), PartPose.offsetAndRotation(14.8355F, -15.6996F, -35.2264F, -1.4825F, 0.0002F, 1.4995F));
    }

    private static void signalR(PartDefinition root) {
        PartDefinition signal_r = root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(233, 194).addBox(-14.43F, -25.13F, 36.47F, 1.86F, 3.26F, 1.06F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        signal_r.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(215, 228).addBox(-2.0867F, -0.9794F, 0.0F, 4.2396F, 1.9646F, 0.0F, N), PartPose.offsetAndRotation(-14.1252F, -15.3447F, -36.5429F, -0.8726F, 0.0011F, -1.4982F));
        signal_r.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(70, 234).addBox(-2.0902F, -0.4015F, 0.0F, 4.2146F, 0.804F, 0.0F, N), PartPose.offsetAndRotation(-14.8355F, -15.6996F, -35.2264F, -1.4825F, -0.0002F, -1.4995F));
    }
}
