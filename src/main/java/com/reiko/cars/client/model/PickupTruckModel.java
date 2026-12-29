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
 * Pickup Truck: the same model as {@code blockbench/pickup_truck.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/pickup_truck.png}, by {@code tools/models/build.py pickup_truck}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class PickupTruckModel {
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> ND = EnumSet.of(Direction.NORTH, Direction.DOWN);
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
    private static final Set<Direction> NSWED = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NSWEU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> NSWU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> NW = EnumSet.of(Direction.NORTH, Direction.WEST);
    private static final Set<Direction> NWD = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> S = EnumSet.of(Direction.SOUTH);
    private static final Set<Direction> SD = EnumSet.of(Direction.SOUTH, Direction.DOWN);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SE = EnumSet.of(Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> SED = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SEU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.UP);
    private static final Set<Direction> SU = EnumSet.of(Direction.SOUTH, Direction.UP);
    private static final Set<Direction> SW = EnumSet.of(Direction.SOUTH, Direction.WEST);
    private static final Set<Direction> SWD = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> SWDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWE = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> SWED = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);

    private PickupTruckModel() {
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
        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 99).addBox(-14.6F, -11.4F, -29.8F, 29.2F, 4.0F, 0.0F, N)
            .texOffs(0, 89).addBox(-14.6F, -15.6F, -29.8F, 29.2F, 4.2F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(192, 134).addBox(-0.9412F, -0.9394F, 0.0F, 1.8069F, 1.7269F, 0.0F, N), PartPose.offsetAndRotation(-14.0375F, -6.6F, -29.1F, -0.3859F, 1.1255F, -0.9285F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(196, 134).addBox(-0.8657F, -0.9394F, 0.0F, 1.8069F, 1.7269F, 0.0F, N), PartPose.offsetAndRotation(14.0375F, -6.6F, -29.1F, -0.3859F, -1.1255F, 0.9285F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(138, 128).addBox(-4.2635F, -0.882F, 0.0F, 8.5271F, 1.7639F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -6.1F, -24.2F, -0.9661F, 1.4985F, -1.4056F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(156, 128).addBox(-4.2635F, -0.882F, 0.0F, 8.5271F, 1.7639F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -6.1F, -24.2F, -0.9661F, -1.4985F, 1.4056F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(0, 94).addBox(-4.3555F, -2.3474F, 0.0F, 8.6898F, 4.3961F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -8.95F, -24.2F, -1.3737F, 1.499F, -1.4351F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(18, 94).addBox(-4.3342F, -2.3474F, 0.0F, 8.6898F, 4.3961F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -8.95F, -24.2F, -1.3737F, -1.499F, 1.4351F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(237, 75).addBox(-4.3314F, -2.7027F, 0.0F, 8.6533F, 5.6048F, 0.0F, N), PartPose.offsetAndRotation(-14.775F, -13.7F, -24.2F, 1.2909F, 1.5222F, 1.356F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(237, 81).addBox(-4.3219F, -2.7027F, 0.0F, 8.6533F, 5.6048F, 0.0F, N), PartPose.offsetAndRotation(14.775F, -13.7F, -24.2F, 1.2909F, -1.5222F, -1.356F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(66, 126).addBox(-5.2F, -0.8835F, 0.0F, 10.4F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(-14.375F, -5.8F, -14.8F, 0.4383F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(87, 126).addBox(-5.2F, -0.8835F, 0.0F, 10.4F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(14.375F, -5.8F, -14.8F, 0.4383F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(206, 88).addBox(-5.2F, -2.2035F, 0.0F, 10.4F, 4.4071F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -8.8F, -14.8F, 0.0568F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(175, 89).addBox(-5.2F, -2.2035F, 0.0F, 10.4F, 4.4071F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -8.8F, -14.8F, 0.0568F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(0, 77).addBox(-5.3153F, -2.9031F, 0.0F, 10.6229F, 6.0058F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -13.9F, -14.8F, 1.5406F, 1.5324F, 1.6009F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(22, 77).addBox(-5.3076F, -2.9031F, 0.0F, 10.6229F, 6.0058F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -13.9F, -14.8F, 1.5406F, -1.5324F, -1.6009F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(174, 128).addBox(-4.3F, -0.8835F, 0.0F, 8.6F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(-14.375F, -5.8F, -5.2F, 0.4383F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(192, 128).addBox(-4.3F, -0.8835F, 0.0F, 8.6F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(14.375F, -5.8F, -5.2F, 0.4383F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(36, 94).addBox(-4.3F, -2.2035F, 0.0F, 8.6F, 4.4071F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -8.8F, -5.2F, 0.0568F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(54, 94).addBox(-4.3F, -2.2035F, 0.0F, 8.6F, 4.4071F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -8.8F, -5.2F, 0.0568F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(86, 83).addBox(-4.3F, -2.9053F, 0.0F, 8.6F, 5.8106F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -13.9F, -5.2F, -0.0603F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(104, 83).addBox(-4.3F, -2.9053F, 0.0F, 8.6F, 5.8106F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -13.9F, -5.2F, -0.0603F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(0, 130).addBox(-4.3F, -0.8835F, 0.0F, 8.6F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(-14.375F, -5.8F, 3.4F, 0.4383F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(18, 130).addBox(-4.3F, -0.8835F, 0.0F, 8.6F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(14.375F, -5.8F, 3.4F, 0.4383F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(72, 94).addBox(-4.3F, -2.2035F, 0.0F, 8.6F, 4.4071F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -8.8F, 3.4F, 0.0568F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(90, 94).addBox(-4.3F, -2.2035F, 0.0F, 8.6F, 4.4071F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -8.8F, 3.4F, 0.0568F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(122, 83).addBox(-4.3F, -2.9053F, 0.0F, 8.6F, 5.8106F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -13.9F, 3.4F, -0.0603F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(140, 83).addBox(-4.3F, -2.9053F, 0.0F, 8.6F, 5.8106F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -13.9F, 3.4F, -0.0603F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(150, 126).addBox(-5.0856F, -0.883F, 0.0F, 10.1712F, 1.7659F, 0.0F, N), PartPose.offsetAndRotation(-14.375F, -6.0F, 12.95F, 2.0094F, 1.5312F, 1.5708F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(171, 126).addBox(-5.0856F, -0.883F, 0.0F, 10.1712F, 1.7659F, 0.0F, N), PartPose.offsetAndRotation(14.375F, -6.0F, 12.95F, 2.0094F, -1.5312F, -1.5708F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(227, 92).addBox(-5.1292F, -2.3016F, 0.0F, 10.2662F, 4.4036F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -8.9F, 12.95F, 1.6006F, 1.5313F, 1.5411F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(196, 93).addBox(-5.1371F, -2.3016F, 0.0F, 10.2662F, 4.4036F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -8.9F, 12.95F, 1.6006F, -1.5313F, -1.5411F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(44, 83).addBox(-5.05F, -2.7057F, 0.0F, 10.1F, 5.4113F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -13.7F, 12.95F, -0.0647F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(65, 83).addBox(-5.05F, -2.7057F, 0.0F, 10.1F, 5.4113F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -13.7F, 12.95F, -0.0647F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(128, 124).addBox(-5.3339F, -0.883F, 0.0F, 10.6679F, 1.766F, 0.0F, N), PartPose.offsetAndRotation(-14.375F, -6.4F, 23.3F, 2.0094F, 1.5331F, 1.5708F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(150, 124).addBox(-5.3339F, -0.883F, 0.0F, 10.6679F, 1.766F, 0.0F, N), PartPose.offsetAndRotation(14.375F, -6.4F, 23.3F, 2.0094F, -1.5331F, -1.5708F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(206, 83).addBox(-5.3679F, -2.1022F, 0.0F, 10.7433F, 4.0049F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -9.1F, 23.3F, 1.6037F, 1.5331F, 1.538F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(228, 87).addBox(-5.3754F, -2.1022F, 0.0F, 10.7433F, 4.0049F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -9.1F, 23.3F, 1.6037F, -1.5331F, -1.538F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(141, 77).addBox(-5.3F, -2.7057F, 0.0F, 10.6F, 5.4113F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -13.7F, 23.3F, -0.0647F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(163, 77).addBox(-5.3F, -2.7057F, 0.0F, 10.6F, 5.4113F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -13.7F, 23.3F, -0.0647F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(59, 99).addBox(-14.75F, -1.9F, 0.0F, 29.5F, 3.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -9.5F, 29.7F, -3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(59, 89).addBox(-14.75F, -2.5F, 0.0F, 29.5F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -13.9F, 29.7F, -3.1416F, 0.0F, -3.1416F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(92, 51).addBox(-6.8354F, -2.606F, 0.0F, 15.6842F, 8.8156F, 0.0F, N), PartPose.offsetAndRotation(13.3265F, -22.64F, -5.86F, 1.5708F, -0.4021F, -1.715F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(124, 51).addBox(-8.8488F, -2.606F, 0.0F, 15.6842F, 8.8156F, 0.0F, N), PartPose.offsetAndRotation(-13.3265F, -22.64F, -5.86F, 1.5708F, 0.4021F, 1.715F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(0, 41).addBox(-7.7403F, -3.92F, 0.0F, 13.2373F, 9.15F, 0.0F, N), PartPose.offsetAndRotation(13.3265F, -22.64F, 3.78F, -1.5708F, 0.0F, 1.4266F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(229, 48).addBox(-5.497F, -3.92F, 0.0F, 13.2373F, 9.15F, 0.0F, N), PartPose.offsetAndRotation(-13.3265F, -22.64F, 3.78F, -1.5708F, 0.0F, -1.4266F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(135, 114).addBox(-6.585F, -1.3782F, 0.0F, 13.17F, 2.7565F, 0.0F, N), PartPose.offsetAndRotation(12.5927F, -24.25F, -8.0F, 0.0F, 0.4059F, 1.5708F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(162, 114).addBox(-6.5851F, -1.3782F, 0.0F, 13.17F, 2.7565F, 0.0F, N), PartPose.offsetAndRotation(-12.5927F, -24.25F, -8.0F, 0.0F, 0.4059F, 1.5708F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(78, 117).addBox(-6.0749F, -1.3782F, 0.0F, 12.1499F, 2.7565F, 0.0F, N), PartPose.offsetAndRotation(12.5927F, -24.25F, 7.15F, -3.1416F, -0.0907F, 1.5708F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(103, 117).addBox(-6.075F, -1.3782F, 0.0F, 12.1499F, 2.7565F, 0.0F, N), PartPose.offsetAndRotation(-12.5927F, -24.25F, 7.15F, -3.1416F, -0.0907F, 1.5708F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(100, 128).addBox(-4.6F, -0.922F, 0.0F, 9.2F, 1.8439F, 0.0F, N), PartPose.offsetAndRotation(-11.5F, -31.0F, 0.6F, -0.8622F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(119, 128).addBox(-4.6F, -0.922F, 0.0F, 9.2F, 1.8439F, 0.0F, N), PartPose.offsetAndRotation(11.5F, -31.0F, 0.6F, -0.8622F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(91, 107).addBox(-4.6F, -1.5133F, 0.0F, 9.2F, 3.0265F, 0.0F, N), PartPose.offsetAndRotation(-9.3F, -31.8F, 0.6F, -1.4382F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(110, 107).addBox(-4.6F, -1.5133F, 0.0F, 9.2F, 3.0265F, 0.0F, N), PartPose.offsetAndRotation(9.3F, -31.8F, 0.6F, -1.7033F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(197, 40).addBox(-7.8F, -4.6F, 0.0F, 15.6F, 9.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -32.0F, 0.6F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(75, 111).addBox(-12.2F, -1.1011F, 0.0F, 24.4F, 2.2023F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -31.15F, -4.7F, -0.6889F, 0.0F, 0.0F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(0, 114).addBox(-12.2F, -1.1011F, 0.0F, 24.4F, 2.2023F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -31.15F, 5.9F, 2.4527F, 0.0F, 3.1416F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(61, 120).addBox(-14.2F, -7.4F, -29.8F, 28.4F, 1.2F, 0.0F, N)
            .texOffs(0, 136).addBox(-14.5F, -16.6F, -29.8F, 29.0F, 1.0F, 0.0F, N)
            .texOffs(116, 136).addBox(-13.9F, -16.9F, -29.8F, 27.8F, 0.3F, 0.0F, N)
            .texOffs(210, 117).addBox(-0.35F, -32.6F, -2.4F, 0.7F, 0.8F, 1.6F, CubeDeformation.NONE), PartPose.ZERO);
        body_detail.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(237, 130).addBox(-2.1403F, -0.7284F, 0.0F, 4.1747F, 1.4746F, 0.0F, N), PartPose.offsetAndRotation(-14.5875F, -9.25F, -29.1F, 1.2934F, 0.0044F, 1.4864F));
        body_detail.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(246, 130).addBox(-2.0344F, -0.7284F, 0.0F, 4.1747F, 1.4746F, 0.0F, N), PartPose.offsetAndRotation(14.5875F, -9.25F, -29.1F, 1.2934F, -0.0044F, -1.4864F));
        body_detail.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(120, 130).addBox(-2.5614F, -0.7058F, 0.0F, 5.2108F, 1.4233F, 0.0F, N), PartPose.offsetAndRotation(-14.6375F, -13.55F, -29.1F, -1.4432F, 0.0024F, -1.5226F));
        body_detail.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(131, 130).addBox(-2.6494F, -0.7058F, 0.0F, 5.2108F, 1.4233F, 0.0F, N), PartPose.offsetAndRotation(14.6375F, -13.55F, -29.1F, -1.4432F, -0.0024F, 1.5226F));
        body_detail.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(162, 134).addBox(-1.079F, -0.5707F, 0.0F, 2.1089F, 1.2279F, 0.0F, N), PartPose.offsetAndRotation(-14.2125F, -16.45F, -29.1F, 1.0241F, 1.0605F, 1.5994F));
        body_detail.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(167, 134).addBox(-1.0299F, -0.5707F, 0.0F, 2.1089F, 1.2279F, 0.0F, N), PartPose.offsetAndRotation(14.2125F, -16.45F, -29.1F, 1.0241F, -1.0605F, -1.5994F));
        body_detail.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(72, 130).addBox(-4.2297F, -0.6819F, 0.0F, 8.4595F, 1.3638F, 0.0F, N), PartPose.offsetAndRotation(-14.275F, -17.0F, -24.2F, 0.8288F, 1.5218F, 1.3258F));
        body_detail.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(89, 130).addBox(-4.2297F, -0.6819F, 0.0F, 8.4595F, 1.3638F, 0.0F, N), PartPose.offsetAndRotation(14.275F, -17.0F, -24.2F, 0.8288F, -1.5218F, -1.3258F));
        body_detail.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(108, 126).addBox(-5.2269F, -0.682F, 0.0F, 10.4538F, 1.364F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -17.4F, -14.8F, 1.0741F, 1.5324F, 1.5708F));
        body_detail.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(129, 126).addBox(-5.2269F, -0.682F, 0.0F, 10.4538F, 1.364F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -17.4F, -14.8F, 1.0741F, -1.5324F, -1.5708F));
        body_detail.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(252, 139).addBox(-0.8835F, -0.05F, 0.0F, 1.7671F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(-14.375F, -5.8F, -9.55F, 1.5708F, 0.0F, 1.1325F));
        body_detail.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(22, 140).addBox(-0.8835F, -0.05F, 0.0F, 1.7671F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(14.375F, -5.8F, -9.55F, -1.5708F, 0.0F, 2.0091F));
        body_detail.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(245, 138).addBox(-2.2035F, -0.05F, 0.0F, 4.4071F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -8.8F, -9.55F, 1.5708F, 0.0F, 1.514F));
        body_detail.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(163, 139).addBox(-2.2035F, -0.05F, 0.0F, 4.4071F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -8.8F, -9.55F, -1.5708F, 0.0F, 1.6276F));
        body_detail.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(113, 139).addBox(-3.055F, -0.0501F, 0.0F, 6.0102F, 0.1005F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -13.95F, -9.55F, 1.6299F, -0.0001F, 1.63F));
        body_detail.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(126, 139).addBox(-2.9552F, -0.0501F, 0.0F, 6.0102F, 0.1005F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -13.95F, -9.55F, 1.6299F, 0.0001F, -1.63F));
        body_detail.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(26, 140).addBox(-0.7703F, -0.0691F, 0.0F, 1.5406F, 0.1381F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -17.5F, -9.55F, 2.3319F, 0.0F, 2.0672F));
        body_detail.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(30, 140).addBox(-0.7703F, -0.0691F, 0.0F, 1.5406F, 0.1381F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -17.5F, -9.55F, 2.3319F, 0.0F, -2.0672F));
        body_detail.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(210, 128).addBox(-4.3F, -0.6824F, 0.0F, 8.6F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -17.4F, -5.2F, -0.4964F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(228, 128).addBox(-4.3F, -0.6824F, 0.0F, 8.6F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -17.4F, -5.2F, -0.4964F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(36, 130).addBox(-4.3F, -0.6824F, 0.0F, 8.6F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -17.4F, 3.4F, -0.4964F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(54, 130).addBox(-4.3F, -0.6824F, 0.0F, 8.6F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -17.4F, 3.4F, -0.4964F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(34, 140).addBox(-0.8835F, -0.1F, 0.0F, 1.7671F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(-14.375F, -5.8F, 7.8F, 1.5708F, 0.0F, 1.1325F));
        body_detail.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(38, 140).addBox(-0.8835F, -0.1F, 0.0F, 1.7671F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(14.375F, -5.8F, 7.8F, -1.5708F, 0.0F, 2.0091F));
        body_detail.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(172, 139).addBox(-2.2035F, -0.1F, 0.0F, 4.4071F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -8.8F, 7.8F, 1.5708F, 0.0F, 1.514F));
        body_detail.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(181, 139).addBox(-2.2035F, -0.1F, 0.0F, 4.4071F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -8.8F, 7.8F, -1.5708F, 0.0F, 1.6276F));
        body_detail.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(139, 139).addBox(-3.0051F, -0.1002F, 0.0F, 5.8106F, 0.2011F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -13.8F, 7.8F, 1.6331F, -0.0001F, 1.6332F));
        body_detail.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(151, 139).addBox(-2.8055F, -0.1002F, 0.0F, 5.8106F, 0.2011F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -13.8F, 7.8F, 1.6331F, 0.0001F, -1.6332F));
        body_detail.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(42, 140).addBox(-0.8582F, -0.1381F, 0.0F, 1.7165F, 0.2762F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -17.2F, 7.8F, 2.3319F, 0.0F, 2.0672F));
        body_detail.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(46, 140).addBox(-0.8582F, -0.1381F, 0.0F, 1.7165F, 0.2762F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -17.2F, 7.8F, 2.3319F, 0.0F, -2.0672F));
        body_detail.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(192, 126).addBox(-5.05F, -0.6824F, 0.0F, 10.1F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -17.0F, 12.95F, -0.4964F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(213, 126).addBox(-5.05F, -0.6824F, 0.0F, 10.1F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -17.0F, 12.95F, -0.4964F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(172, 124).addBox(-5.3F, -0.6824F, 0.0F, 10.6F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -17.0F, 23.3F, -0.4964F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(194, 124).addBox(-5.3F, -0.6824F, 0.0F, 10.6F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -17.0F, 23.3F, -0.4964F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(200, 134).addBox(-1.0487F, -0.5663F, 0.0F, 1.8846F, 1.129F, 0.0F, N), PartPose.offsetAndRotation(-14.3375F, -6.8F, 29.15F, -1.7867F, -0.0023F, -2.0196F));
        body_detail.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(204, 134).addBox(-0.8359F, -0.5663F, 0.0F, 1.8846F, 1.129F, 0.0F, N), PartPose.offsetAndRotation(14.3375F, -6.8F, 29.15F, -1.7867F, 0.0023F, 2.0196F));
        body_detail.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(36, 132).addBox(-1.9501F, -0.5601F, 0.0F, 3.9973F, 1.1306F, 0.0F, N), PartPose.offsetAndRotation(-14.775F, -9.35F, 29.15F, -1.7646F, -0.0027F, -1.6243F));
        body_detail.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(44, 132).addBox(-2.0472F, -0.5601F, 0.0F, 3.9973F, 1.1306F, 0.0F, N), PartPose.offsetAndRotation(14.775F, -9.35F, 29.15F, -1.7646F, 0.0027F, 1.6243F));
        body_detail.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(142, 130).addBox(-2.6093F, -0.5579F, 0.0F, 5.4212F, 1.122F, 0.0F, N), PartPose.offsetAndRotation(-14.725F, -13.8F, 29.15F, 1.7402F, 0.0012F, 1.6286F));
        body_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(153, 130).addBox(-2.8119F, -0.5579F, 0.0F, 5.4212F, 1.122F, 0.0F, N), PartPose.offsetAndRotation(14.725F, -13.8F, 29.15F, 1.7402F, -0.0012F, -1.6286F));
        body_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(216, 134).addBox(-0.6861F, -0.5518F, 0.0F, 1.364F, 1.1071F, 0.0F, N), PartPose.offsetAndRotation(-14.2875F, -16.975F, 29.15F, 1.6519F, 0.0026F, 2.0347F));
        body_detail.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(219, 134).addBox(-0.6779F, -0.5518F, 0.0F, 1.364F, 1.1071F, 0.0F, N), PartPose.offsetAndRotation(14.2875F, -16.975F, 29.15F, 1.6519F, -0.0026F, -2.0347F));
        body_detail.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(2, 120).addBox(-14.6F, -0.6F, 0.0F, 29.2F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -7.0F, 29.7F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(58, 136).addBox(-14.5F, -0.5F, 0.0F, 29.0F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -16.9F, 29.7F, -3.1416F, 0.0F, -3.1416F));
        body_detail.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(114, 122).addBox(-6.6433F, -0.3F, -0.3F, 13.2867F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.9127F, -24.25F, -8.0F, -1.5708F, 0.4021F, 1.4266F));
        body_detail.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(142, 122).addBox(-6.6434F, -0.3F, -0.3F, 13.2867F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.9127F, -24.25F, -8.0F, -1.5708F, 0.4021F, 1.715F));
        body_detail.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(26, 124).addBox(-6.1381F, -0.3F, -0.3F, 12.2762F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.9127F, -24.25F, 7.15F, -1.5708F, -0.0897F, 1.4266F));
        body_detail.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(52, 124).addBox(-6.1381F, -0.3F, -0.3F, 12.2762F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.9127F, -24.25F, 7.15F, -1.5708F, -0.0897F, 1.715F));
        body_detail.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(172, 134).addBox(-1.0836F, -0.3638F, 0.0F, 2.3685F, 1.0915F, 0.0F, N), PartPose.offsetAndRotation(11.7333F, -30.7667F, -4.4667F, 1.5036F, -0.6324F, -2.3932F));
        body_detail.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(246, 128).addBox(-2.5805F, -0.731F, 0.0F, 4.9204F, 1.0965F, 0.0F, N), PartPose.offsetAndRotation(10.2667F, -31.3F, -4.4667F, -0.8688F, 0.2885F, 0.3687F));
        body_detail.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(177, 134).addBox(-1.2849F, -0.3638F, 0.0F, 2.3685F, 1.0915F, 0.0F, N), PartPose.offsetAndRotation(-11.7333F, -30.7667F, -4.4667F, 1.5036F, 0.6324F, 2.3932F));
        body_detail.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(197, 130).addBox(-2.3399F, -0.731F, 0.0F, 4.9204F, 1.0965F, 0.0F, N), PartPose.offsetAndRotation(-10.2667F, -31.3F, -4.4667F, -0.8688F, -0.2885F, -0.3687F));
        body_detail.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(182, 134).addBox(-1.2849F, -0.3638F, 0.0F, 2.3685F, 1.0915F, 0.0F, N), PartPose.offsetAndRotation(11.7333F, -30.7667F, 5.6667F, -1.638F, -0.6324F, 0.7484F));
        body_detail.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(207, 130).addBox(-2.34F, -0.731F, 0.0F, 4.9204F, 1.0965F, 0.0F, N), PartPose.offsetAndRotation(10.2667F, -31.3F, 5.6667F, 2.2728F, 0.2885F, -2.7729F));
        body_detail.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(187, 134).addBox(-1.0837F, -0.3638F, 0.0F, 2.3685F, 1.0915F, 0.0F, N), PartPose.offsetAndRotation(-11.7333F, -30.7667F, 5.6667F, -1.638F, 0.6324F, -0.7484F));
        body_detail.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(217, 130).addBox(-2.5804F, -0.731F, 0.0F, 4.9204F, 1.0965F, 0.0F, N), PartPose.offsetAndRotation(-10.2667F, -31.3F, 5.6667F, 2.2728F, -0.2885F, 2.7729F));
        body_detail.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(52, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSWDU), PartPose.offsetAndRotation(14.7F, -6.0F, -20.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(59, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -20.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(66, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -20.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(73, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -20.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(80, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -20.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(87, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -20.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(94, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -20.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(101, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -20.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(108, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -20.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(115, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -20.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(122, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSEDU), PartPose.offsetAndRotation(14.7F, -6.0F, -20.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(129, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSWDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -20.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(136, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -20.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(143, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -20.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(150, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -20.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(157, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -20.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(164, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -20.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(171, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -20.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(178, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -20.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(185, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -20.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(192, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -20.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(199, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSEDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -20.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(213, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSWDU), PartPose.offsetAndRotation(14.7F, -6.0F, 18.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(220, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 18.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(227, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 18.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(234, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 18.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(241, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NDU), PartPose.offsetAndRotation(14.7F, -6.0F, 18.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(248, 132).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NDU), PartPose.offsetAndRotation(14.7F, -6.0F, 18.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(0, 134).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NDU), PartPose.offsetAndRotation(14.7F, -6.0F, 18.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(7, 134).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 18.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(14, 134).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 18.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(21, 134).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 18.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(28, 134).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSEDU), PartPose.offsetAndRotation(14.7F, -6.0F, 18.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(35, 134).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSWDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 18.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(42, 134).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 18.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(49, 134).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 18.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(56, 134).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 18.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(63, 134).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, SDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 18.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(70, 134).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, SDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 18.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(77, 134).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, SDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 18.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(84, 134).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 18.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(91, 134).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 18.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(98, 134).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 18.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(105, 134).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSEDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 18.0F, -1.5708F, -0.0159F, 1.5708F));
        PartDefinition hood = body.addOrReplaceChild("hood", CubeListBuilder.create(), PartPose.offset(0.0F, -18.55F, -9.6F));
        hood.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(2, 122).addBox(-6.962F, -0.8124F, 0.0F, 13.9246F, 1.6376F, 0.0F, N), PartPose.offsetAndRotation(-6.95F, 1.3875F, -19.5F, -1.0384F, -0.0008F, -0.0238F));
        hood.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(30, 122).addBox(-6.9626F, -0.8124F, 0.0F, 13.9246F, 1.6376F, 0.0F, N), PartPose.offsetAndRotation(6.95F, 1.3875F, -19.5F, -1.0384F, 0.0008F, 0.0238F));
        hood.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(156, 51).addBox(-7.0222F, -4.2048F, 0.0F, 14.0044F, 8.4096F, 0.0F, N), PartPose.offsetAndRotation(-6.975F, 0.775F, -14.6F, -1.5231F, 0.0F, -0.0251F));
        hood.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(25, 52).addBox(-6.9822F, -4.2048F, 0.0F, 14.0044F, 8.4096F, 0.0F, N), PartPose.offsetAndRotation(6.975F, 0.775F, -14.6F, -1.5231F, 0.0F, 0.0251F));
        hood.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(139, 40).addBox(-7.0072F, -5.2038F, 0.0F, 14.0144F, 10.4077F, 0.0F, N), PartPose.offsetAndRotation(-7.0F, 0.375F, -5.2F, -1.5324F, 0.0F, -0.025F));
    }

    private static void body2(PartDefinition root) {
        PartDefinition hood = root.getChild("body").getChild("hood");
        hood.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(168, 40).addBox(-7.0072F, -5.2038F, 0.0F, 14.0144F, 10.4077F, 0.0F, N), PartPose.offsetAndRotation(7.0F, 0.375F, -5.2F, -1.5324F, 0.0F, 0.025F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(105, 15).addBox(0.0F, -18.2F, 7.2F, 13.4F, 12.2F, 0.5F, NSEDU)
            .texOffs(0, 28).addBox(-13.4F, -18.2F, 7.2F, 13.4F, 12.2F, 0.5F, NSWDU)
            .texOffs(198, 67).addBox(0.0F, -16.2F, -30.3F, 14.2F, 6.6F, 0.9F, NSEDU)
            .texOffs(0, 69).addBox(-14.2F, -16.2F, -30.3F, 14.2F, 6.6F, 0.9F, NSWDU)
            .texOffs(105, 77).addBox(-8.6F, -15.6F, -30.5F, 17.2F, 5.4F, 0.5F, NWEDU)
            .texOffs(128, 117).addBox(-2.0F, -13.8F, -30.8F, 4.0F, 1.8F, 0.5F, NWEDU)
            .texOffs(184, 83).addBox(9.1F, -15.6F, -30.45F, 4.6F, 5.4F, 0.45F, NWEDU)
            .texOffs(0, 132).addBox(9.4F, -12.0F, -30.62F, 4.0F, 1.5F, 0.42F, NWEDU)
            .texOffs(195, 83).addBox(-13.7F, -15.6F, -30.45F, 4.6F, 5.4F, 0.45F, NWEDU)
            .texOffs(9, 132).addBox(-13.4F, -12.0F, -30.62F, 4.0F, 1.5F, 0.42F, NWEDU)
            .texOffs(155, 106).addBox(0.0F, -8.9F, -31.6F, 13.2F, 2.7F, 1.2F, NSEDU)
            .texOffs(184, 106).addBox(-13.2F, -8.9F, -31.6F, 13.2F, 2.7F, 1.2F, NSWDU)
            .texOffs(213, 106).addBox(0.0F, -6.2F, -30.4F, 12.0F, 1.8F, 1.4F, NSEDU)
            .texOffs(0, 107).addBox(-12.0F, -6.2F, -30.4F, 12.0F, 1.8F, 1.4F, NSWDU)
            .texOffs(126, 94).addBox(-3.4F, -8.5F, -31.75F, 6.8F, 3.8F, 0.3F, CubeDeformation.NONE)
            .texOffs(240, 106).addBox(-3.0F, -8.1F, -31.95F, 6.0F, 3.0F, 0.4F, NWEDU)
            .texOffs(141, 94).addBox(9.9F, -11.8F, 11.2F, 3.6F, 1.6F, 2.4F, NWD)
            .texOffs(154, 94).addBox(9.9F, -11.8F, 22.4F, 3.6F, 1.6F, 2.4F, SWD)
            .texOffs(167, 94).addBox(-13.5F, -11.8F, 11.2F, 3.6F, 1.6F, 2.4F, NED)
            .texOffs(180, 94).addBox(-13.5F, -11.8F, 22.4F, 3.6F, 1.6F, 2.4F, SED)
            .texOffs(75, 69).addBox(4.5F, -17.5F, 8.3F, 9.0F, 7.3F, 0.6F, NSU)
            .texOffs(95, 69).addBox(-4.5F, -17.5F, 8.3F, 9.0F, 7.3F, 0.6F, NSU)
            .texOffs(115, 69).addBox(-13.5F, -17.5F, 8.3F, 9.0F, 7.3F, 0.6F, NSU)
            .texOffs(135, 69).addBox(4.5F, -17.4F, 28.7F, 8.8F, 7.4F, 0.5F, N)
            .texOffs(154, 69).addBox(-4.5F, -17.4F, 28.7F, 9.0F, 7.4F, 0.5F, N)
            .texOffs(173, 69).addBox(-13.3F, -17.4F, 28.7F, 8.8F, 7.4F, 0.5F, NW)
            .texOffs(249, 58).addBox(-14.9F, -16.9F, 29.4F, 2.3F, 7.8F, 0.58F, CubeDeformation.NONE)
            .texOffs(192, 60).addBox(12.6F, -16.9F, 29.4F, 2.3F, 7.8F, 0.58F, CubeDeformation.NONE)
            .texOffs(49, 107).addBox(4.6F, -8.6F, 30.6F, 8.8F, 2.4F, 1.4F, CubeDeformation.NONE)
            .texOffs(70, 107).addBox(-13.4F, -8.6F, 30.6F, 8.8F, 2.4F, 1.4F, CubeDeformation.NONE)
            .texOffs(27, 107).addBox(-4.6F, -7.4F, 30.6F, 9.2F, 2.0F, 1.6F, CubeDeformation.NONE)
            .texOffs(240, 102).addBox(-3.4F, -10.5F, 30.5F, 6.8F, 3.4F, 0.3F, CubeDeformation.NONE)
            .texOffs(129, 107).addBox(-3.0F, -10.1F, 30.6F, 6.0F, 2.6F, 0.4F, SWED)
            .texOffs(28, 28).addBox(-12.8F, -18.0F, -10.0F, 25.6F, 11.0F, 0.6F, NSWEU)
            .texOffs(44, 77).addBox(-12.8F, -19.6F, -11.0F, 25.6F, 1.2F, 4.4F, NSWED)
            .texOffs(118, 89).addBox(-12.8F, -18.4F, -9.8F, 25.6F, 2.2F, 2.8F, SE)
            .texOffs(118, 99).addBox(-12.8F, -16.2F, -9.8F, 25.6F, 1.6F, 2.0F, SEU)
            .texOffs(108, 94).addBox(3.0F, -20.6F, -9.0F, 6.0F, 1.6F, 2.7F, NSWED)
            .texOffs(0, 61).addBox(-11.5F, -8.6F, -4.7F, 23.0F, 1.6F, 5.9F, S), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(201, 0).addBox(-9.8333F, -8.488F, 0.0F, 18.3F, 13.2373F, 0.0F, N), PartPose.offsetAndRotation(12.9885F, -21.8354F, -0.7667F, -0.1442F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(148, 14).addBox(-8.4667F, -8.488F, 0.0F, 18.3F, 13.2373F, 0.0F, N), PartPose.offsetAndRotation(-12.9885F, -21.8354F, -0.7667F, -0.1442F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(197, 50).addBox(-5.28F, -4.729F, 0.0F, 12.2F, 9.9027F, 0.0F, N), PartPose.offsetAndRotation(12.8847F, -24.2913F, -2.32F, -0.1442F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(0, 51).addBox(-6.92F, -4.729F, 0.0F, 12.2F, 9.9027F, 0.0F, N), PartPose.offsetAndRotation(-12.8847F, -24.2913F, -2.32F, -0.1442F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(148, 0).addBox(-13.171F, -6.585F, 0.0F, 26.3419F, 13.17F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -24.2026F, -7.8897F, -0.4059F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(0, 15).addBox(-13.171F, -6.075F, 0.0F, 26.3419F, 12.1499F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -24.2391F, 7.0305F, 3.0509F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(92, 40).addBox(-11.7F, -5.3F, 0.0F, 23.4F, 10.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -30.05F, 0.6F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(53, 15).addBox(-12.771F, -6.0749F, 0.0F, 25.5419F, 12.1499F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -24.1957F, 6.5525F, 3.0509F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, NSWDU), PartPose.offsetAndRotation(12.35F, -6.0F, -20.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, NSD), PartPose.offsetAndRotation(12.35F, -6.0F, -20.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, SD), PartPose.offsetAndRotation(12.35F, -6.0F, -20.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, SD), PartPose.offsetAndRotation(12.35F, -6.0F, -20.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, NSD), PartPose.offsetAndRotation(12.35F, -6.0F, -20.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, NSD), PartPose.offsetAndRotation(12.35F, -6.0F, -20.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, NSD), PartPose.offsetAndRotation(12.35F, -6.0F, -20.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, NSEDU), PartPose.offsetAndRotation(12.35F, -6.0F, -20.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-7.3F, -7.3F, 0.0F, 14.6F, 14.6F, 0.0F, N), PartPose.offsetAndRotation(10.0F, -6.0F, -20.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, NSWDU), PartPose.offsetAndRotation(-12.35F, -6.0F, -20.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, NSU), PartPose.offsetAndRotation(-12.35F, -6.0F, -20.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, SU), PartPose.offsetAndRotation(-12.35F, -6.0F, -20.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, SU), PartPose.offsetAndRotation(-12.35F, -6.0F, -20.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, NSU), PartPose.offsetAndRotation(-12.35F, -6.0F, -20.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, NSDU), PartPose.offsetAndRotation(-12.35F, -6.0F, -20.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, NSU), PartPose.offsetAndRotation(-12.35F, -6.0F, -20.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, NSEDU), PartPose.offsetAndRotation(-12.35F, -6.0F, -20.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(30, 0).addBox(-7.3F, -7.3F, 0.0F, 14.6F, 14.6F, 0.0F, N), PartPose.offsetAndRotation(-10.0F, -6.0F, -20.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, NSWDU), PartPose.offsetAndRotation(12.35F, -6.0F, 18.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, NSD), PartPose.offsetAndRotation(12.35F, -6.0F, 18.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, S), PartPose.offsetAndRotation(12.35F, -6.0F, 18.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, NSD), PartPose.offsetAndRotation(12.35F, -6.0F, 18.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, NSD), PartPose.offsetAndRotation(12.35F, -6.0F, 18.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, S), PartPose.offsetAndRotation(12.35F, -6.0F, 18.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, NSD), PartPose.offsetAndRotation(12.35F, -6.0F, 18.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, NSEDU), PartPose.offsetAndRotation(12.35F, -6.0F, 18.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(60, 0).addBox(-7.3F, -7.3F, 0.0F, 14.6F, 14.6F, 0.0F, N), PartPose.offsetAndRotation(10.0F, -6.0F, 18.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, NSWDU), PartPose.offsetAndRotation(-12.35F, -6.0F, 18.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, NSU), PartPose.offsetAndRotation(-12.35F, -6.0F, 18.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, NS), PartPose.offsetAndRotation(-12.35F, -6.0F, 18.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, NSU), PartPose.offsetAndRotation(-12.35F, -6.0F, 18.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, NSU), PartPose.offsetAndRotation(-12.35F, -6.0F, 18.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, S), PartPose.offsetAndRotation(-12.35F, -6.0F, 18.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, NSU), PartPose.offsetAndRotation(-12.35F, -6.0F, 18.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.6627F, -2.35F, -7.5F, 3.3254F, 4.7F, 0.2F, NSEDU), PartPose.offsetAndRotation(-12.35F, -6.0F, 18.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(90, 0).addBox(-7.3F, -7.3F, 0.0F, 14.6F, 14.6F, 0.0F, N), PartPose.offsetAndRotation(-10.0F, -6.0F, 18.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(193, 98).addBox(-27.0F, -6.8F, -6.7F, 14.0F, 1.8F, 1.4F, NSWU)
            .texOffs(174, 102).addBox(-13.0F, -6.8F, -6.7F, 14.0F, 1.8F, 1.4F, NSU)
            .texOffs(205, 102).addBox(1.0F, -6.8F, -6.7F, 14.0F, 1.8F, 1.4F, NSDU)
            .texOffs(0, 103).addBox(15.0F, -6.8F, -6.7F, 14.0F, 1.8F, 1.4F, NSEU)
            .texOffs(31, 103).addBox(-27.0F, -6.8F, 5.3F, 14.0F, 1.8F, 1.4F, NSWU)
            .texOffs(62, 103).addBox(-13.0F, -6.8F, 5.3F, 14.0F, 1.8F, 1.4F, NSU)
            .texOffs(93, 103).addBox(1.0F, -6.8F, 5.3F, 14.0F, 1.8F, 1.4F, NSDU)
            .texOffs(124, 103).addBox(15.0F, -6.8F, 5.3F, 14.0F, 1.8F, 1.4F, NSEU)
            .texOffs(58, 61).addBox(8.4F, -17.4F, -13.9F, 10.35F, 7.2F, 0.4F, NSWU)
            .texOffs(229, 67).addBox(18.75F, -17.4F, -13.9F, 10.35F, 7.2F, 0.4F, NSEU)
            .texOffs(31, 69).addBox(8.4F, -17.4F, 13.5F, 10.35F, 7.2F, 0.4F, NSWU)
            .texOffs(53, 69).addBox(18.75F, -17.4F, 13.5F, 10.35F, 7.2F, 0.4F, NSEU)
            .texOffs(28, 40).addBox(-8.4F, -18.8F, 12.5F, 7.15F, 11.2F, 0.5F, NSWDU)
            .texOffs(44, 40).addBox(-1.25F, -18.8F, 12.5F, 7.25F, 11.2F, 0.5F, NSEDU)
            .texOffs(60, 40).addBox(-8.4F, -18.8F, -13.0F, 7.15F, 11.2F, 0.5F, NSWDU)
            .texOffs(76, 40).addBox(-1.25F, -18.8F, -13.0F, 7.25F, 11.2F, 0.5F, NSEDU)
            .texOffs(183, 117).addBox(-7.2F, -10.8F, 12.3F, 2.4F, 2.4F, 0.3F, NED)
            .texOffs(189, 117).addBox(-7.2F, -10.8F, -12.6F, 2.4F, 2.4F, 0.3F, SED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(209, 110).addBox(-1.3F, -1.35F, -0.4F, 2.6F, 2.7F, 0.8F, NSEDU), PartPose.offsetAndRotation(14.2F, -7.55F, -30.6F, 0.0F, -0.2443F, 0.0F));
        trim.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(216, 110).addBox(-1.3F, -1.35F, -0.4F, 2.6F, 2.7F, 0.8F, NSWDU), PartPose.offsetAndRotation(-14.2F, -7.55F, -30.6F, 0.0F, 0.2443F, 0.0F));
        trim.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(129, 28).addBox(4.5F, -18.75F, -10.2F, 9.0F, 10.35F, 0.8F, NSEU)
            .texOffs(149, 28).addBox(4.5F, -29.1F, -10.2F, 9.0F, 10.35F, 0.8F, NSE)
            .texOffs(169, 28).addBox(-4.5F, -18.75F, -10.2F, 9.0F, 10.35F, 0.8F, NS)
            .texOffs(189, 28).addBox(-4.5F, -29.1F, -10.2F, 9.0F, 10.35F, 0.8F, NS)
            .texOffs(209, 28).addBox(-13.5F, -18.75F, -10.2F, 9.0F, 10.35F, 0.8F, NSWU)
            .texOffs(229, 28).addBox(-13.5F, -29.1F, -10.2F, 9.0F, 10.35F, 0.8F, NSW)
            .texOffs(120, 0).addBox(9.9F, -23.6F, -13.4F, 3.6F, 11.2F, 3.2F, NWDU)
            .texOffs(134, 0).addBox(-13.5F, -23.6F, -13.4F, 3.6F, 11.2F, 3.2F, NEDU)
            .texOffs(244, 97).addBox(-0.8F, -33.4F, -5.4F, 1.6F, 3.4F, 1.2F, CubeDeformation.NONE)
            .texOffs(54, 52).addBox(0.0F, 1.25F, -7.0F, 12.8F, 8.15F, 0.6F, NSEU)
            .texOffs(222, 58).addBox(0.0F, -7.0F, -7.0F, 12.8F, 8.25F, 0.6F, NSED)
            .texOffs(81, 60).addBox(-12.8F, 1.25F, -7.0F, 12.8F, 8.15F, 0.6F, NSWU)
            .texOffs(108, 60).addBox(-12.8F, -7.0F, -7.0F, 12.8F, 8.25F, 0.6F, NSWD)
            .texOffs(135, 60).addBox(4.0533F, -1.2F, -10.0F, 7.6267F, 6.7F, 1.6F, NWU)
            .texOffs(154, 60).addBox(-3.8133F, -1.2F, -10.0F, 7.6267F, 6.7F, 1.6F, NWEDU)
            .texOffs(173, 60).addBox(-11.68F, -1.2F, -10.0F, 7.6267F, 6.7F, 1.6F, NEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(193, 110).addBox(-1.3F, -1.2F, -0.5F, 2.6F, 2.4F, 1.0F, NSEDU), PartPose.offsetAndRotation(14.2F, -7.4F, 30.7F, 0.0F, 0.2443F, 0.0F));
        trim.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(201, 110).addBox(-1.3F, -1.2F, -0.5F, 2.6F, 2.4F, 1.0F, NSWDU), PartPose.offsetAndRotation(-14.2F, -7.4F, 30.7F, 0.0F, -0.2443F, 0.0F));
        trim.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(217, 93).addBox(-1.6F, -1.5F, -0.7F, 3.2F, 3.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(145, 117).addBox(-1.3F, -1.25F, -1.1F, 2.6F, 2.45F, 0.4F, NWEDU)
            .texOffs(165, 117).addBox(-1.35F, -1.25F, 0.7F, 2.7F, 2.5F, 0.12F, SWEDU), PartPose.offsetAndRotation(17.3F, -19.9F, -8.0F, 0.0F, -0.1571F, 0.0F));
        trim.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(227, 97).addBox(-1.6F, -1.5F, -0.7F, 3.2F, 3.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(152, 117).addBox(-1.3F, -1.25F, -1.1F, 2.6F, 2.45F, 0.4F, NWEDU)
            .texOffs(171, 117).addBox(-1.35F, -1.25F, 0.7F, 2.7F, 2.5F, 0.12F, SWEDU), PartPose.offsetAndRotation(-17.3F, -19.9F, -8.0F, 0.0F, 0.1571F, 0.0F));
        trim.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(177, 117).addBox(5.0F, -18.6F, -6.35F, 2.0F, 1.6F, 0.75F, SWEDU), PartPose.offsetAndRotation(0.0F, -4.2034F, 6.9605F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(185, 14).addBox(4.0533F, -21.0F, 0.2F, 7.6267F, 11.6F, 1.5F, NSWED)
            .texOffs(204, 14).addBox(-3.8133F, -21.0F, 0.2F, 7.6267F, 11.6F, 1.5F, NSWED)
            .texOffs(223, 14).addBox(-11.68F, -21.0F, 0.2F, 7.6267F, 11.6F, 1.5F, NSWED)
            .texOffs(153, 110).addBox(4.1F, -23.6F, 0.3F, 3.8F, 2.6F, 1.2F, NSWED)
            .texOffs(164, 110).addBox(-7.9F, -23.6F, 0.3F, 3.8F, 2.6F, 1.2F, NSWED), PartPose.offsetAndRotation(0.0F, -0.3717F, -1.9369F, -0.2094F, 0.0F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(189, 114).addBox(-6.0F, -6.5F, -26.5F, 12.0F, 1.3F, 1.0F, NSU)
            .texOffs(215, 114).addBox(-6.0F, -6.5F, -13.0F, 12.0F, 1.3F, 1.0F, NSU)
            .texOffs(0, 117).addBox(-6.0F, -6.5F, 0.5F, 12.0F, 1.3F, 1.0F, NSU)
            .texOffs(26, 117).addBox(-6.0F, -6.5F, 14.0F, 12.0F, 1.3F, 1.0F, NSU)
            .texOffs(52, 117).addBox(-6.0F, -6.5F, 27.5F, 12.0F, 1.3F, 1.0F, NSU)
            .texOffs(251, 113).addBox(7.0F, -5.0F, -32.2F, 1.0F, 0.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(208, 134).addBox(7.0F, -4.2F, -32.2F, 1.0F, 0.8F, 0.6F, NSWEU)
            .texOffs(251, 116).addBox(-8.0F, -5.0F, -32.2F, 1.0F, 0.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(212, 134).addBox(-8.0F, -4.2F, -32.2F, 1.0F, 0.8F, 0.6F, NSWEU)
            .texOffs(224, 136).addBox(0.0F, -7.8F, -31.75F, 12.8F, 0.5F, 0.25F, NEDU)
            .texOffs(66, 137).addBox(-12.8F, -7.8F, -31.75F, 12.8F, 0.5F, 0.25F, NWDU)
            .texOffs(118, 120).addBox(-12.8F, -18.3F, -10.9F, 25.6F, 0.45F, 1.4F, NDU)
            .texOffs(222, 134).addBox(-3.8F, -18.4F, -11.6F, 0.6F, 0.8F, 0.6F, NWEDU)
            .texOffs(225, 134).addBox(3.2F, -18.4F, -11.6F, 0.6F, 0.8F, 0.6F, NWEDU)
            .texOffs(234, 117).addBox(12.95F, -16.4F, 10.2F, 0.5F, 1.0F, 1.2F, NSWD)
            .texOffs(238, 119).addBox(12.95F, -16.4F, 25.1F, 0.5F, 1.0F, 1.2F, NSWD)
            .texOffs(242, 119).addBox(-13.45F, -16.4F, 10.2F, 0.5F, 1.0F, 1.2F, NSED)
            .texOffs(246, 119).addBox(-13.45F, -16.4F, 25.1F, 0.5F, 1.0F, 1.2F, NSED)
            .texOffs(0, 128).addBox(4.5F, -17.9F, 8.1F, 9.0F, 0.8F, 1.0F, NSEDU)
            .texOffs(20, 128).addBox(-4.5F, -17.9F, 8.1F, 9.0F, 0.8F, 1.0F, NSDU)
            .texOffs(40, 128).addBox(-13.5F, -17.9F, 8.1F, 9.0F, 0.8F, 1.0F, NSDU)
            .texOffs(60, 128).addBox(4.5F, -17.9F, 28.6F, 8.8F, 0.7F, 1.15F, NSEDU)
            .texOffs(234, 126).addBox(-4.5F, -17.9F, 28.6F, 9.0F, 0.7F, 1.15F, NSDU)
            .texOffs(80, 128).addBox(-13.3F, -17.9F, 28.6F, 8.8F, 0.7F, 1.15F, NSWDU)
            .texOffs(78, 124).addBox(0.0F, -14.0F, 29.6F, 12.0F, 0.6F, 0.4F, SEDU)
            .texOffs(103, 124).addBox(-12.0F, -14.0F, 29.6F, 12.0F, 0.6F, 0.4F, SWDU)
            .texOffs(18, 132).addBox(-1.8F, -15.8F, 29.6F, 3.6F, 1.2F, 0.5F, SWEDU)
            .texOffs(228, 110).addBox(14.69F, -14.95F, 2.9F, 0.08F, 1.1F, 2.0F, NWEDU)
            .texOffs(233, 110).addBox(-14.81F, -14.95F, 2.9F, 0.08F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(172, 136).addBox(-12.8F, -18.0F, -7.1F, 25.6F, 0.4F, 0.22F, SD)
            .texOffs(138, 134).addBox(10.3F, -17.75F, -7.1F, 2.2F, 1.1F, 0.35F, SWD)
            .texOffs(144, 134).addBox(-12.5F, -17.75F, -7.1F, 2.2F, 1.1F, 0.35F, SED)
            .texOffs(150, 134).addBox(-4.7F, -17.75F, -7.1F, 2.2F, 1.1F, 0.35F, SWED)
            .texOffs(186, 130).addBox(-8.6F, -16.1F, -7.9F, 5.2F, 1.2F, 0.3F, SWE)
            .texOffs(215, 117).addBox(-12.6F, -14.7F, -4.6F, 0.5F, 0.5F, 1.6F, NSED)
            .texOffs(220, 117).addBox(12.1F, -14.7F, -4.6F, 0.5F, 0.5F, 1.6F, NSWD)
            .texOffs(225, 117).addBox(-2.6F, -14.8F, -5.4F, 1.1F, 1.2F, 1.0F, NSWED), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(164, 130).addBox(-2.1647F, -0.56F, -0.36F, 4.3295F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.487F, -26.8914F, -6.2637F, 1.2663F, 0.4802F, 1.4266F));
        trim_detail.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(175, 130).addBox(-2.1647F, -0.56F, -0.36F, 4.3295F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.487F, -26.8914F, -6.2637F, 1.8753F, 0.4802F, 1.715F));
        trim_detail.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(58, 122).addBox(-6.6434F, -0.42F, -0.3F, 13.2867F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.499F, -24.1638F, -7.65F, -1.5708F, 0.4021F, 1.4266F));
        trim_detail.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(86, 122).addBox(-6.6433F, -0.42F, -0.3F, 13.2867F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.499F, -24.1638F, -7.65F, -1.5708F, 0.4021F, 1.715F));
        trim_detail.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(224, 122).addBox(-6.1381F, -0.42F, -0.3F, 12.2762F, 0.84F, 0.6F, NSEDU), PartPose.offsetAndRotation(12.499F, -24.1638F, 6.8F, -1.5708F, -0.0897F, 1.4266F));
        trim_detail.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(0, 124).addBox(-6.1381F, -0.42F, -0.3F, 12.2762F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.499F, -24.1638F, 6.8F, -1.5708F, -0.0897F, 1.715F));
        trim_detail.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(173, 120).addBox(-6.6433F, -0.24F, -0.5F, 13.2867F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.8927F, -24.25F, -8.0F, -1.5708F, 0.4021F, 1.4266F));
        trim_detail.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(202, 120).addBox(-6.6434F, -0.24F, -0.5F, 13.2867F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.8927F, -24.25F, -8.0F, -1.5708F, 0.4021F, 1.715F));
        trim_detail.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(170, 122).addBox(-6.1381F, -0.24F, -0.5F, 12.2762F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.8927F, -24.25F, 7.15F, -1.5708F, -0.0897F, 1.4266F));
        trim_detail.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(197, 122).addBox(-6.1381F, -0.24F, -0.5F, 12.2762F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.8927F, -24.25F, 7.15F, -1.5708F, -0.0897F, 1.715F));
        trim_detail.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(0, 137).addBox(-7.9F, -0.22F, -0.22F, 15.8F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.9973F, -18.7144F, -1.3F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(33, 137).addBox(-7.9F, -0.22F, -0.22F, 15.8F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.9973F, -18.7144F, -1.3F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(0, 138).addBox(-5.103F, -0.3F, 0.0F, 10.2059F, 0.6F, 0.0F, N), PartPose.offsetAndRotation(13.1218F, -24.05F, -6.1F, -1.5708F, 0.0F, 1.4266F));
        trim_detail.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(21, 138).addBox(-5.1029F, -0.3F, 0.0F, 10.2059F, 0.6F, 0.0F, N), PartPose.offsetAndRotation(-13.1218F, -24.05F, -6.1F, 1.5708F, 0.0F, 1.715F));
        trim_detail.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(93, 137).addBox(-6.0F, -0.25F, -0.25F, 12.0F, 0.5F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.4415F, -30.1287F, 0.6F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(118, 137).addBox(-6.0F, -0.25F, -0.25F, 12.0F, 0.5F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.4415F, -30.1287F, 0.6F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(50, 140).addBox(-0.5063F, -0.2256F, 0.0F, 1.0134F, 0.451F, 0.0F, N), PartPose.offsetAndRotation(14.8049F, -13.1313F, -28.9168F, -0.0546F, -1.4302F, 0.0024F));
        trim_detail.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(53, 140).addBox(-0.5071F, -0.2256F, 0.0F, 1.0134F, 0.451F, 0.0F, N), PartPose.offsetAndRotation(-14.8049F, -13.1313F, -28.9168F, -0.0546F, 1.4302F, -0.0024F));
        trim_detail.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(239, 137).addBox(-4.2005F, -0.2254F, 0.0F, 8.4011F, 0.451F, 0.0F, N), PartPose.offsetAndRotation(14.9318F, -13.1328F, -24.2016F, -0.0654F, -1.5577F, 0.0006F));
        trim_detail.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(228, 138).addBox(-4.2006F, -0.2254F, 0.0F, 8.4011F, 0.451F, 0.0F, N), PartPose.offsetAndRotation(-14.9318F, -13.1328F, -24.2016F, -0.0654F, 1.5577F, -0.0006F));
        trim_detail.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(240, 139).addBox(-1.3F, -0.2255F, 0.0F, 2.6F, 0.4509F, 0.0F, N), PartPose.offsetAndRotation(14.9881F, -13.1324F, -18.7001F, -0.0619F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(246, 139).addBox(-1.3F, -0.2255F, 0.0F, 2.6F, 0.4509F, 0.0F, N), PartPose.offsetAndRotation(-14.9881F, -13.1324F, -18.7001F, -0.0619F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(34, 139).addBox(-3.9F, -0.2254F, 0.0F, 7.8F, 0.4508F, 0.0F, N), PartPose.offsetAndRotation(14.9926F, -13.1322F, -13.5001F, -0.0598F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(50, 139).addBox(-3.9F, -0.2254F, 0.0F, 7.8F, 0.4508F, 0.0F, N), PartPose.offsetAndRotation(-14.9926F, -13.1322F, -13.5001F, -0.0598F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(92, 140).addBox(-0.2255F, -0.0501F, 0.0F, 0.451F, 0.1001F, 0.0F, N), PartPose.offsetAndRotation(14.9936F, -13.1321F, -9.5449F, 1.6134F, 0.0F, -1.6301F));
        trim_detail.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(93, 140).addBox(-0.2255F, -0.0501F, 0.0F, 0.451F, 0.1001F, 0.0F, N), PartPose.offsetAndRotation(-14.9936F, -13.1321F, -9.5449F, 1.6134F, 0.0F, 1.6301F));
        trim_detail.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(190, 139).addBox(-2.05F, -0.2254F, 0.0F, 4.1F, 0.4508F, 0.0F, N), PartPose.offsetAndRotation(14.9915F, -13.1322F, -7.45F, -0.0603F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(199, 139).addBox(-2.05F, -0.2254F, 0.0F, 4.1F, 0.4508F, 0.0F, N), PartPose.offsetAndRotation(-14.9915F, -13.1322F, -7.45F, -0.0603F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(143, 137).addBox(-6.0F, -0.2254F, 0.0F, 12.0F, 0.4508F, 0.0F, N), PartPose.offsetAndRotation(14.9915F, -13.1322F, 0.6F, -0.0603F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(167, 137).addBox(-6.0F, -0.2254F, 0.0F, 12.0F, 0.4508F, 0.0F, N), PartPose.offsetAndRotation(-14.9915F, -13.1322F, 0.6F, -0.0603F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(56, 140).addBox(-0.55F, -0.2254F, 0.0F, 1.1F, 0.4508F, 0.0F, N), PartPose.offsetAndRotation(14.9915F, -13.1322F, 7.15F, -0.0603F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(59, 140).addBox(-0.55F, -0.2254F, 0.0F, 1.1F, 0.4508F, 0.0F, N), PartPose.offsetAndRotation(-14.9915F, -13.1322F, 7.15F, -0.0603F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(94, 140).addBox(-0.2257F, -0.1001F, 0.0F, 0.4515F, 0.2003F, 0.0F, N), PartPose.offsetAndRotation(14.9866F, -13.1325F, 7.8057F, 1.6182F, -0.0001F, -1.6333F));
        trim_detail.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(95, 140).addBox(-0.2258F, -0.1001F, 0.0F, 0.4515F, 0.2003F, 0.0F, N), PartPose.offsetAndRotation(-14.9866F, -13.1325F, 7.8057F, 1.6182F, 0.0001F, 1.6333F));
        trim_detail.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(42, 138).addBox(-5.05F, -0.2254F, 0.0F, 10.1F, 0.4509F, 0.0F, N), PartPose.offsetAndRotation(14.982F, -13.1328F, 12.95F, -0.0647F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(63, 138).addBox(-5.05F, -0.2254F, 0.0F, 10.1F, 0.4509F, 0.0F, N), PartPose.offsetAndRotation(-14.982F, -13.1328F, 12.95F, -0.0647F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(168, 138).addBox(-5.0F, -0.2254F, 0.0F, 10.0F, 0.4509F, 0.0F, N), PartPose.offsetAndRotation(14.982F, -13.1328F, 23.6F, -0.0647F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(188, 138).addBox(-5.0F, -0.2254F, 0.0F, 10.0F, 0.4509F, 0.0F, N), PartPose.offsetAndRotation(-14.982F, -13.1328F, 23.6F, -0.0647F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(78, 140).addBox(-0.409F, -0.2255F, 0.0F, 0.8176F, 0.4509F, 0.0F, N), PartPose.offsetAndRotation(14.9084F, -13.132F, 29.0212F, 3.0821F, -1.3931F, -3.1406F));
        trim_detail.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(80, 140).addBox(-0.4086F, -0.2255F, 0.0F, 0.8176F, 0.4509F, 0.0F, N), PartPose.offsetAndRotation(-14.9084F, -13.132F, 29.0212F, 3.0821F, 1.3931F, 3.1406F));
        trim_detail.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(62, 140).addBox(-0.5298F, -0.226F, 0.0F, 1.058F, 0.4516F, 0.0F, N), PartPose.offsetAndRotation(14.6694F, -8.1161F, -28.9356F, 0.0757F, -1.2689F, -0.0013F));
        trim_detail.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(65, 140).addBox(-0.5282F, -0.226F, 0.0F, 1.058F, 0.4516F, 0.0F, N), PartPose.offsetAndRotation(-14.6694F, -8.1161F, -28.9356F, 0.0757F, 1.2689F, 0.0013F));
        trim_detail.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(0, 139).addBox(-4.2007F, -0.2255F, 0.0F, 8.4014F, 0.451F, 0.0F, N), PartPose.offsetAndRotation(14.8935F, -8.1177F, -24.2018F, 0.0622F, -1.5558F, -0.001F));
        trim_detail.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(17, 139).addBox(-4.2007F, -0.2255F, 0.0F, 8.4014F, 0.451F, 0.0F, N), PartPose.offsetAndRotation(-14.8935F, -8.1177F, -24.2018F, 0.0622F, 1.5558F, 0.001F));
        trim_detail.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(66, 139).addBox(-3.9F, -0.2254F, 0.0F, 7.8F, 0.4507F, 0.0F, N), PartPose.offsetAndRotation(14.9565F, -8.1182F, -13.5F, 0.0568F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(82, 139).addBox(-3.9F, -0.2254F, 0.0F, 7.8F, 0.4507F, 0.0F, N), PartPose.offsetAndRotation(-14.9565F, -8.1182F, -13.5F, 0.0568F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(96, 140).addBox(-0.2254F, -0.05F, 0.0F, 0.4507F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(14.9565F, -8.1182F, -9.55F, -1.5708F, 0.0F, 1.6276F));
        trim_detail.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(97, 140).addBox(-0.2253F, -0.05F, 0.0F, 0.4507F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(-14.9565F, -8.1182F, -9.55F, 1.5708F, 0.0F, 1.514F));
        trim_detail.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(208, 139).addBox(-2.05F, -0.2254F, 0.0F, 4.1F, 0.4507F, 0.0F, N), PartPose.offsetAndRotation(14.9565F, -8.1182F, -7.45F, 0.0568F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(217, 139).addBox(-2.05F, -0.2254F, 0.0F, 4.1F, 0.4507F, 0.0F, N), PartPose.offsetAndRotation(-14.9565F, -8.1182F, -7.45F, 0.0568F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(191, 137).addBox(-6.0F, -0.2254F, 0.0F, 12.0F, 0.4507F, 0.0F, N), PartPose.offsetAndRotation(14.9565F, -8.1182F, 0.6F, 0.0568F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(215, 137).addBox(-6.0F, -0.2254F, 0.0F, 12.0F, 0.4507F, 0.0F, N), PartPose.offsetAndRotation(-14.9565F, -8.1182F, 0.6F, 0.0568F, 1.5708F, 0.0F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        PartDefinition trim = root.getChild("trim");
        trim_detail.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(68, 140).addBox(-0.55F, -0.2254F, 0.0F, 1.1F, 0.4507F, 0.0F, N), PartPose.offsetAndRotation(14.9565F, -8.1182F, 7.15F, 0.0568F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(71, 140).addBox(-0.55F, -0.2254F, 0.0F, 1.1F, 0.4507F, 0.0F, N), PartPose.offsetAndRotation(-14.9565F, -8.1182F, 7.15F, 0.0568F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(98, 140).addBox(-0.2254F, -0.1F, 0.0F, 0.4507F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(14.9565F, -8.1182F, 7.8F, -1.5708F, 0.0F, 1.6276F));
        trim_detail.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(99, 140).addBox(-0.2253F, -0.1F, 0.0F, 0.4507F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(-14.9565F, -8.1182F, 7.8F, 1.5708F, 0.0F, 1.514F));
        trim_detail.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(84, 138).addBox(-5.0501F, -0.2254F, 0.0F, 10.1001F, 0.4509F, 0.0F, N), PartPose.offsetAndRotation(14.9483F, -8.1179F, 12.9502F, 0.0596F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(105, 138).addBox(-5.05F, -0.2254F, 0.0F, 10.1001F, 0.4509F, 0.0F, N), PartPose.offsetAndRotation(-14.9483F, -8.1179F, 12.9502F, 0.0596F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(126, 138).addBox(-5.0001F, -0.2256F, 0.0F, 10.0001F, 0.4511F, 0.0F, N), PartPose.offsetAndRotation(14.9296F, -8.1171F, 23.6002F, 0.0661F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(147, 138).addBox(-5.0F, -0.2256F, 0.0F, 10.0001F, 0.4511F, 0.0F, N), PartPose.offsetAndRotation(-14.9296F, -8.1171F, 23.6002F, 0.0661F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(86, 140).addBox(-0.408F, -0.2254F, 0.0F, 0.8153F, 0.451F, 0.0F, N), PartPose.offsetAndRotation(14.8525F, -8.1181F, 29.0195F, -3.0819F, -1.4072F, 3.1395F));
        trim_detail.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(88, 140).addBox(-0.4073F, -0.2254F, 0.0F, 0.8153F, 0.451F, 0.0F, N), PartPose.offsetAndRotation(-14.8525F, -8.1181F, 29.0195F, -3.0819F, 1.4072F, -3.1395F));
        trim_detail.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(0, 111).addBox(-18.0F, -0.55F, -0.55F, 36.0F, 1.1F, 1.1F, NSEDU), PartPose.offsetAndRotation(0.0F, -5.6F, 1.0F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(126, 134).addBox(-27.8F, -14.6F, -15.05F, 2.2F, 1.0F, 0.4F, CubeDeformation.NONE)
            .texOffs(132, 134).addBox(-27.8F, -14.6F, 14.65F, 2.2F, 1.0F, 0.4F, CubeDeformation.NONE)
            .texOffs(137, 117).addBox(25.5F, -5.0F, 10.0F, 2.4F, 1.2F, 1.2F, CubeDeformation.NONE)
            .texOffs(226, 139).addBox(2.7F, -14.85F, -15.3F, 2.6F, 0.5F, 0.45F, NWEDU)
            .texOffs(233, 139).addBox(2.7F, -14.85F, 14.85F, 2.6F, 0.5F, 0.45F, SWEDU)
            .texOffs(216, 124).addBox(-11.0F, -5.6F, 14.2F, 9.75F, 1.0F, 1.0F, NSWDU)
            .texOffs(0, 126).addBox(-1.25F, -5.6F, 14.2F, 9.85F, 1.0F, 1.0F, NSEDU)
            .texOffs(22, 126).addBox(-11.0F, -5.6F, -15.2F, 9.75F, 1.0F, 1.0F, NSWDU)
            .texOffs(44, 126).addBox(-1.25F, -5.6F, -15.2F, 9.85F, 1.0F, 1.0F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(249, 0).addBox(13.3F, -18.75F, -17.95F, 1.4F, 10.55F, 0.75F, NSWEU)
            .texOffs(249, 12).addBox(13.3F, -29.2F, -17.95F, 1.4F, 10.45F, 0.75F, NSWED)
            .texOffs(249, 24).addBox(-14.7F, -18.75F, -17.95F, 1.4F, 10.55F, 0.75F, NSWEU)
            .texOffs(249, 36).addBox(-14.7F, -29.2F, -17.95F, 1.4F, 10.45F, 0.75F, NSWED)
            .texOffs(229, 75).addBox(-12.6F, -1.8F, -13.0F, 1.2F, 6.6F, 0.8F, NEDU)
            .texOffs(233, 75).addBox(11.4F, -1.8F, -13.0F, 1.2F, 6.6F, 0.8F, NWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(205, 117).addBox(-0.3107F, -0.75F, -0.7F, 0.6213F, 0.75F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -6.0F, 33.0F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(205, 117).addBox(-0.3107F, -0.75F, -0.7F, 0.6213F, 0.75F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -6.0F, 33.0F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(205, 117).addBox(-0.3107F, -0.75F, -0.7F, 0.6213F, 0.75F, 1.4F, ND), PartPose.offsetAndRotation(0.0F, -6.0F, 33.0F, 1.5708F, 1.1781F, 3.1416F));
        trim_detail.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(205, 117).addBox(-0.3107F, -0.75F, -0.7F, 0.6213F, 0.75F, 1.4F, ND), PartPose.offsetAndRotation(0.0F, -6.0F, 33.0F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(205, 117).addBox(-0.3107F, -0.75F, -0.7F, 0.6213F, 0.75F, 1.4F, ND), PartPose.offsetAndRotation(0.0F, -6.0F, 33.0F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(205, 117).addBox(-0.3107F, -0.75F, -0.7F, 0.6213F, 0.75F, 1.4F, ND), PartPose.offsetAndRotation(0.0F, -6.0F, 33.0F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(205, 117).addBox(-0.3107F, -0.75F, -0.7F, 0.6213F, 0.75F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -6.0F, 33.0F, -1.5708F, -1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(205, 117).addBox(-0.3107F, -0.75F, -0.7F, 0.6213F, 0.75F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -6.0F, 33.0F, -1.5708F, -0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(253, 106).addBox(-0.3314F, -1.5F, -0.8F, 0.6627F, 3.0F, 0.25F, NSD), PartPose.offsetAndRotation(-10.6F, -4.4F, 27.0F, -1.5708F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(253, 106).addBox(-0.3314F, -1.5F, -0.8F, 0.6627F, 3.0F, 0.25F, NSDU), PartPose.offsetAndRotation(-10.6F, -4.4F, 27.0F, -1.5708F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(253, 106).addBox(-0.3314F, -1.5F, -0.8F, 0.6627F, 3.0F, 0.25F, NSDU), PartPose.offsetAndRotation(-10.6F, -4.4F, 27.0F, -1.5708F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(253, 106).addBox(-0.3314F, -1.5F, -0.8F, 0.6627F, 3.0F, 0.25F, NSDU), PartPose.offsetAndRotation(-10.6F, -4.4F, 27.0F, -1.5708F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(253, 106).addBox(-0.3314F, -1.5F, -0.8F, 0.6627F, 3.0F, 0.25F, NSDU), PartPose.offsetAndRotation(-10.6F, -4.4F, 27.0F, -1.5708F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(253, 106).addBox(-0.3314F, -1.5F, -0.8F, 0.6627F, 3.0F, 0.25F, NSDU), PartPose.offsetAndRotation(-10.6F, -4.4F, 27.0F, -1.5708F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(253, 106).addBox(-0.3314F, -1.5F, -0.8F, 0.6627F, 3.0F, 0.25F, NSDU), PartPose.offsetAndRotation(-10.6F, -4.4F, 27.0F, -1.5708F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(253, 106).addBox(-0.3314F, -1.5F, -0.8F, 0.6627F, 3.0F, 0.25F, NSD), PartPose.offsetAndRotation(-10.6F, -4.4F, 27.0F, -1.5708F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(112, 134).addBox(-1.032F, -0.35F, -0.55F, 2.064F, 0.7F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(15.0F, -19.25F, -7.95F, 3.1295F, 0.0485F, 2.8966F));
        trim_detail.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(119, 134).addBox(-1.032F, -0.35F, -0.55F, 2.064F, 0.7F, 1.1F, NSDU), PartPose.offsetAndRotation(-15.0F, -19.25F, -7.95F, 0.0121F, 0.0485F, 0.245F));
        trim_detail.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(208, 138).addBox(-4.8117F, -0.13F, -0.13F, 9.6234F, 0.26F, 0.26F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.65F, -22.7F, -10.4F, -1.5708F, 0.2094F, 1.5177F));
        trim_detail.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(156, 134).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, SD), PartPose.offsetAndRotation(6.0F, -17.8F, -6.0F, 0.4174F, -0.131F, 0.2864F));
        trim_detail.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(156, 134).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -17.8F, -6.0F, 0.2675F, -0.3489F, 0.8951F));
        trim_detail.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(156, 134).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -17.8F, -6.0F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(156, 134).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -17.8F, -6.0F, -0.2675F, -0.3489F, 2.2465F));
        trim_detail.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(156, 134).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, SU), PartPose.offsetAndRotation(6.0F, -17.8F, -6.0F, -0.4174F, -0.131F, 2.8552F));
        trim_detail.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(156, 134).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -17.8F, -6.0F, -0.4174F, 0.131F, -2.8552F));
        trim_detail.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(156, 134).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -17.8F, -6.0F, -0.2675F, 0.3489F, -2.2465F));
        trim_detail.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(156, 134).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -17.8F, -6.0F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(156, 134).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -17.8F, -6.0F, 0.2675F, 0.3489F, -0.8951F));
        trim_detail.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(156, 134).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, NSD), PartPose.offsetAndRotation(6.0F, -17.8F, -6.0F, 0.4174F, 0.131F, -0.2864F));
        trim_detail.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(0, 120).addBox(5.65F, -20.7F, -6.12F, 0.7F, 2.5F, 0.24F, SW), PartPose.offsetAndRotation(-11.8F, -25.7736F, -3.0979F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(0, 120).addBox(5.65F, -20.7F, -6.12F, 0.7F, 2.5F, 0.24F, SE), PartPose.offsetAndRotation(23.8F, -14.8979F, 1.9736F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(0, 120).addBox(5.65F, -20.7F, -6.12F, 0.7F, 2.5F, 0.24F, SWE), PartPose.offsetAndRotation(12.0F, -36.468F, -8.0848F, -0.4363F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(234, 134).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWD), PartPose.offsetAndRotation(7.6F, -8.4F, -8.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(237, 134).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(6.0F, -8.4F, -8.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(240, 134).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(4.4F, -8.4F, -8.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(98, 139).addBox(-3.366F, -0.25F, -0.25F, 6.732F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(-1.7F, -10.8F, -6.0F, -1.5708F, 0.3016F, 1.4773F));
        trim_detail.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(27, 132).addBox(-2.0F, -0.65F, -0.2F, 4.0F, 1.3F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -28.4F, -5.6F, 0.1396F, 0.0F, 0.0F));
        PartDefinition axle_front = trim.addOrReplaceChild("axle_front", CubeListBuilder.create()
            .texOffs(158, 83).addBox(-1.6F, -7.5F, -21.5F, 3.2F, 3.0F, 3.0F, NSWEU)
            .texOffs(206, 132).addBox(7.7F, -7.0F, -20.8F, 1.6F, 0.4F, 1.6F, NSWU)
            .texOffs(206, 132).addBox(-9.3F, -7.0F, -20.8F, 1.6F, 0.4F, 1.6F, NSEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_front.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(206, 132).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.5F, -7.7F, -20.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(206, 132).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.5F, -8.6F, -20.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(206, 132).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.5F, -9.5F, -20.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(206, 132).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -7.7F, -20.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(206, 132).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -8.6F, -20.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(206, 132).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -9.5F, -20.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(49, 114).addBox(-10.0F, -6.6F, -20.6F, 20.0F, 1.2F, 1.2F, NSWEU), PartPose.ZERO);
        PartDefinition axle_rear = trim.addOrReplaceChild("axle_rear", CubeListBuilder.create()
            .texOffs(171, 83).addBox(-1.6F, -7.5F, 16.5F, 3.2F, 3.0F, 3.0F, NSWEU)
            .texOffs(206, 132).addBox(7.7F, -7.0F, 17.2F, 1.6F, 0.4F, 1.6F, NSWU)
            .texOffs(206, 132).addBox(-9.3F, -7.0F, 17.2F, 1.6F, 0.4F, 1.6F, NSEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_rear.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(206, 132).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.5F, -7.7F, 18.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(206, 132).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.5F, -8.6F, 18.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(206, 132).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.5F, -9.5F, 18.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(206, 132).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -7.7F, 18.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(206, 132).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -8.6F, 18.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(206, 132).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -9.5F, 18.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(92, 114).addBox(-10.0F, -6.6F, 17.4F, 20.0F, 1.2F, 1.2F, NSWEU), PartPose.ZERO);
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(223, 110).addBox(1.3319F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(90, 140).addBox(1.4819F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(90, 140).addBox(1.4819F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(90, 140).addBox(1.4819F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(90, 140).addBox(1.4819F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(90, 140).addBox(1.4819F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offset(13.0F, 18.0F, -20.0F));
        wheel_fl.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(81, 28).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.1F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(105, 28).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.1F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.336F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.336F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.336F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.336F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.336F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.336F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.336F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.336F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.336F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.336F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.336F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.336F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(192, 75).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(1.5319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(208, 75).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(0.4319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(230, 117).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(1.8119F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-13.0F, 18.0F, -20.0F));
        wheel_fr.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(81, 28).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.1F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(105, 28).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.1F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.336F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.336F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.336F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.336F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.336F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.336F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.336F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.336F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.336F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.336F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.336F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.336F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(192, 75).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-1.5319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(208, 75).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-0.4319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(223, 110).addBox(1.3319F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(90, 140).addBox(1.4819F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(90, 140).addBox(1.4819F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(90, 140).addBox(1.4819F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(90, 140).addBox(1.4819F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(90, 140).addBox(1.4819F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(230, 117).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(-1.8119F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(223, 110).addBox(1.3319F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(90, 140).addBox(1.4819F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(90, 140).addBox(1.4819F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(90, 140).addBox(1.4819F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(90, 140).addBox(1.4819F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(90, 140).addBox(1.4819F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offset(13.0F, 18.0F, 18.0F));
        wheel_rl.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(81, 28).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.1F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(105, 28).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.1F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.336F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.336F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.336F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.336F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.336F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.336F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.336F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.336F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.336F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.336F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.336F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.336F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(192, 75).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(1.5319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(208, 75).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(0.4319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(230, 117).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(1.8119F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-13.0F, 18.0F, 18.0F));
        wheel_rr.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(237, 97).addBox(-1.1935F, -1.8F, -6.0F, 2.3869F, 3.6F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(81, 28).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.1F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(105, 28).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.1F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.336F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.336F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.336F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.336F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.336F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.336F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.336F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.336F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.336F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.336F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.336F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(159, 117).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.336F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(192, 75).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-1.5319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(208, 75).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-0.4319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(223, 110).addBox(1.3319F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(90, 140).addBox(1.4819F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(90, 140).addBox(1.4819F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(90, 140).addBox(1.4819F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(90, 140).addBox(1.4819F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(90, 140).addBox(1.4819F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(230, 117).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(-1.8119F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(175, 110).addBox(9.4F, -15.3F, -30.65F, 4.0F, 2.9F, 0.45F, NWEDU)
            .texOffs(184, 110).addBox(-13.4F, -15.3F, -30.65F, 4.0F, 2.9F, 0.45F, NWEDU)
            .texOffs(251, 67).addBox(-14.6F, -16.6F, 29.4F, 1.7F, 7.2F, 0.7F, CubeDeformation.NONE)
            .texOffs(224, 75).addBox(12.9F, -16.6F, 29.4F, 1.7F, 7.2F, 0.7F, CubeDeformation.NONE)
            .texOffs(241, 110).addBox(3.4F, -20.3F, -6.65F, 5.2F, 2.4F, 0.4F, SWE)
            .texOffs(142, 107).addBox(-2.3F, -19.9F, -7.0F, 4.6F, 2.9F, 0.5F, NSWED), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(250, 119).addBox(-14.35F, -16.024F, 29.9F, 1.2F, 2.16F, 0.3F, SE)
            .texOffs(253, 119).addBox(13.15F, -16.024F, 29.9F, 1.2F, 2.16F, 0.3F, SE)
            .texOffs(228, 134).addBox(-14.35F, -11.416F, 29.9F, 1.2F, 1.656F, 0.3F, SE)
            .texOffs(231, 134).addBox(13.15F, -11.416F, 29.9F, 1.2F, 1.656F, 0.3F, SE)
            .texOffs(106, 130).addBox(-3.0F, -30.7F, 7.0F, 6.0F, 0.8F, 0.7F, CubeDeformation.NONE), PartPose.ZERO);
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(241, 113).addBox(9.27F, -12.13F, -30.75F, 4.26F, 1.76F, 0.68F, CubeDeformation.NONE)
            .texOffs(200, 117).addBox(13.02F, -16.154F, 29.77F, 1.46F, 2.42F, 0.56F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(241, 116).addBox(-13.53F, -12.13F, -30.75F, 4.26F, 1.76F, 0.68F, CubeDeformation.NONE)
            .texOffs(195, 117).addBox(-14.48F, -16.154F, 29.77F, 1.46F, 2.42F, 0.56F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }
}
