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
 * Ice Cream Truck: the same model as {@code blockbench/ice_cream_truck.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/ice_cream_truck.png}, by {@code tools/models/build.py ice_cream_truck}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class IceCreamTruckModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> ND = EnumSet.of(Direction.NORTH, Direction.DOWN);
    private static final Set<Direction> NDU = EnumSet.of(Direction.NORTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NE = EnumSet.of(Direction.NORTH, Direction.EAST);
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
    private static final Set<Direction> NW = EnumSet.of(Direction.NORTH, Direction.WEST);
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
    private static final Set<Direction> WD = EnumSet.of(Direction.WEST, Direction.DOWN);
    private static final Set<Direction> WED = EnumSet.of(Direction.WEST, Direction.EAST, Direction.DOWN);

    private IceCreamTruckModel() {
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        body(root);
        body2(root);
        trim(root);
        trim2(root);
        trim3(root);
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
            .texOffs(0, 96).addBox(-13.4F, -12.0F, -36.2F, 26.8F, 4.2F, 0.0F, N)
            .texOffs(54, 96).addBox(-13.4F, -16.6F, -36.2F, 26.8F, 4.6F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(308, 123).addBox(-1.389F, -0.8939F, 0.0F, 2.8913F, 1.755F, 0.0F, N), PartPose.offsetAndRotation(-13.175F, -6.95F, -35.3F, 0.2742F, 0.8244F, -0.1986F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(314, 123).addBox(-1.5023F, -0.8939F, 0.0F, 2.8913F, 1.755F, 0.0F, N), PartPose.offsetAndRotation(13.175F, -6.95F, -35.3F, 0.2742F, -0.8244F, 0.1986F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(395, 112).addBox(-2.4978F, -1.2097F, 0.0F, 4.8083F, 2.3472F, 0.0F, N), PartPose.offsetAndRotation(-13.85F, -9.95F, -35.3F, 0.9147F, -0.0127F, 1.4919F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(405, 112).addBox(-2.3106F, -1.2097F, 0.0F, 4.8083F, 2.3472F, 0.0F, N), PartPose.offsetAndRotation(13.85F, -9.95F, -35.3F, 0.9147F, 0.0127F, -1.4919F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(357, 112).addBox(-2.8216F, -1.126F, 0.0F, 6.3422F, 2.2731F, 0.0F, N), PartPose.offsetAndRotation(-13.9F, -14.85F, -35.3F, -0.9237F, -0.0032F, -1.5166F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(370, 112).addBox(-3.5206F, -1.126F, 0.0F, 6.3422F, 2.2731F, 0.0F, N), PartPose.offsetAndRotation(13.9F, -14.85F, -35.3F, -0.9237F, 0.0032F, 1.5166F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(460, 121).addBox(-1.7304F, -0.7405F, 0.0F, 3.4298F, 1.618F, 0.0F, N), PartPose.offsetAndRotation(-13.3F, -18.15F, -35.3F, 0.2959F, 0.6623F, 1.0658F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(467, 121).addBox(-1.6995F, -0.7405F, 0.0F, 3.4298F, 1.618F, 0.0F, N), PartPose.offsetAndRotation(13.3F, -18.15F, -35.3F, 0.2959F, -0.6623F, -1.0658F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(412, 121).addBox(-1.9928F, -0.9245F, 0.0F, 3.9491F, 1.7676F, 0.0F, N), PartPose.offsetAndRotation(-14.2875F, -6.4F, -32.6F, -0.5163F, 1.3151F, -0.8757F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(420, 121).addBox(-1.9563F, -0.9245F, 0.0F, 3.9491F, 1.7676F, 0.0F, N), PartPose.offsetAndRotation(14.2875F, -6.4F, -32.6F, -0.5163F, -1.3151F, 0.8757F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(26, 109).addBox(-2.6965F, -1.8121F, 0.0F, 5.5913F, 3.6207F, 0.0F, N), PartPose.offsetAndRotation(-14.7125F, -9.7F, -32.6F, 1.4718F, -0.0007F, 1.5159F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(38, 109).addBox(-2.8948F, -1.8121F, 0.0F, 5.5913F, 3.6207F, 0.0F, N), PartPose.offsetAndRotation(14.7125F, -9.7F, -32.6F, 1.4718F, 0.0007F, -1.5159F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(384, 108).addBox(-3.7599F, -1.8064F, 0.0F, 8.2074F, 3.6147F, 0.0F, N), PartPose.offsetAndRotation(-14.6875F, -15.75F, -32.6F, -1.4858F, -0.0003F, -1.5251F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(401, 108).addBox(-4.4475F, -1.8064F, 0.0F, 8.2074F, 3.6147F, 0.0F, N), PartPose.offsetAndRotation(14.6875F, -15.75F, -32.6F, -1.4858F, 0.0003F, 1.5251F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(333, 121).addBox(-2.2486F, -0.901F, 0.0F, 4.5291F, 1.624F, 0.0F, N), PartPose.offsetAndRotation(-14.1125F, -19.95F, -32.6F, 0.7725F, 1.0878F, 1.3987F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(343, 121).addBox(-2.2805F, -0.901F, 0.0F, 4.5291F, 1.624F, 0.0F, N), PartPose.offsetAndRotation(14.1125F, -19.95F, -32.6F, 0.7725F, -1.0878F, -1.3987F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(413, 123).addBox(-0.9F, -0.8189F, 0.0F, 1.8F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(-14.575F, -6.0F, -29.9F, 0.2154F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(417, 123).addBox(-0.9F, -0.8189F, 0.0F, 1.8F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(14.575F, -6.0F, -29.9F, 0.2154F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(278, 121).addBox(-2.603F, -0.9F, 0.0F, 5.206F, 1.8F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -9.4F, -29.9F, 1.5708F, 0.0F, 1.5228F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(289, 121).addBox(-2.603F, -0.9F, 0.0F, 5.206F, 1.8F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -9.4F, -29.9F, -1.5708F, 0.0F, 1.6188F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(490, 119).addBox(-4.2036F, -0.9F, 0.0F, 8.6071F, 1.8001F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -16.2F, -29.9F, -1.5662F, 0.0F, -1.5292F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(182, 121).addBox(-4.4035F, -0.9F, 0.0F, 8.6071F, 1.8001F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -16.2F, -29.9F, -1.5662F, 0.0F, 1.5292F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(220, 84).addBox(-6.47F, -2.603F, 0.0F, 12.94F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -9.4F, -22.43F, 0.048F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(275, 84).addBox(-6.47F, -2.603F, 0.0F, 12.94F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -9.4F, -22.43F, 0.048F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(74, 68).addBox(-6.47F, -4.4035F, 0.0F, 12.94F, 8.807F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -16.4F, -22.43F, -0.0398F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(446, 69).addBox(-6.47F, -4.4035F, 0.0F, 12.94F, 8.807F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -16.4F, -22.43F, -0.0398F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(256, 119).addBox(-6.47F, -0.8189F, 0.0F, 12.94F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(-14.575F, -6.0F, -9.49F, 0.2154F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(282, 119).addBox(-6.47F, -0.8189F, 0.0F, 12.94F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(14.575F, -6.0F, -9.49F, 0.2154F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(301, 84).addBox(-6.47F, -2.603F, 0.0F, 12.94F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -9.4F, -9.49F, 0.048F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(327, 84).addBox(-6.47F, -2.603F, 0.0F, 12.94F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -9.4F, -9.49F, 0.048F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(472, 69).addBox(-6.47F, -4.4035F, 0.0F, 12.94F, 8.807F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -16.4F, -9.49F, -0.0398F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(388, 74).addBox(-6.47F, -4.4035F, 0.0F, 12.94F, 8.807F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -16.4F, -9.49F, -0.0398F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(360, 119).addBox(-6.47F, -0.8189F, 0.0F, 12.94F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(-14.575F, -6.0F, 3.45F, 0.2154F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(386, 119).addBox(-6.47F, -0.8189F, 0.0F, 12.94F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(14.575F, -6.0F, 3.45F, 0.2154F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(0, 85).addBox(-6.47F, -2.603F, 0.0F, 12.94F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -9.4F, 3.45F, 0.048F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(26, 85).addBox(-6.47F, -2.603F, 0.0F, 12.94F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -9.4F, 3.45F, 0.048F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(414, 74).addBox(-6.47F, -4.4035F, 0.0F, 12.94F, 8.807F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -16.4F, 3.45F, -0.0398F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(100, 75).addBox(-6.47F, -4.4035F, 0.0F, 12.94F, 8.807F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -16.4F, 3.45F, -0.0398F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(464, 119).addBox(-6.47F, -0.8189F, 0.0F, 12.94F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(-14.575F, -6.0F, 16.39F, 0.2154F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(0, 120).addBox(-6.47F, -0.8189F, 0.0F, 12.94F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(14.575F, -6.0F, 16.39F, 0.2154F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(246, 85).addBox(-6.47F, -2.603F, 0.0F, 12.94F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -9.4F, 16.39F, 0.048F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(445, 85).addBox(-6.47F, -2.603F, 0.0F, 12.94F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -9.4F, 16.39F, 0.048F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(126, 75).addBox(-6.47F, -4.4035F, 0.0F, 12.94F, 8.807F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -16.4F, 16.39F, -0.0398F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(152, 75).addBox(-6.47F, -4.4035F, 0.0F, 12.94F, 8.807F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -16.4F, 16.39F, -0.0398F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(78, 121).addBox(-6.47F, -0.8189F, 0.0F, 12.94F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(-14.575F, -6.0F, 29.33F, 0.2154F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(104, 121).addBox(-6.47F, -0.8189F, 0.0F, 12.94F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(14.575F, -6.0F, 29.33F, 0.2154F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(353, 89).addBox(-6.47F, -2.603F, 0.0F, 12.94F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -9.4F, 29.33F, 0.048F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(379, 89).addBox(-6.47F, -2.603F, 0.0F, 12.94F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -9.4F, 29.33F, 0.048F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(178, 75).addBox(-6.47F, -4.4035F, 0.0F, 12.94F, 8.807F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -16.4F, 29.33F, -0.0398F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(204, 75).addBox(-6.47F, -4.4035F, 0.0F, 12.94F, 8.807F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -16.4F, 29.33F, -0.0398F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(32, 28).addBox(-9.1624F, -5.984F, 0.0F, 22.406F, 13.26F, 0.0F, N), PartPose.offsetAndRotation(14.5111F, -29.76F, -24.416F, 1.5708F, 0.0F, -1.5939F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(77, 28).addBox(-13.2436F, -5.984F, 0.0F, 22.406F, 13.26F, 0.0F, N), PartPose.offsetAndRotation(-14.5111F, -29.76F, -24.416F, 1.5708F, 0.0F, 1.5939F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(135, 38).addBox(-11.203F, -6.63F, 0.0F, 22.406F, 13.26F, 0.0F, N), PartPose.offsetAndRotation(14.4639F, -31.8F, -10.51F, 1.5708F, 0.0F, -1.5939F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(180, 38).addBox(-11.203F, -6.63F, 0.0F, 22.406F, 13.26F, 0.0F, N), PartPose.offsetAndRotation(-14.4639F, -31.8F, -10.51F, -1.5708F, 0.0F, -1.5477F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(225, 38).addBox(-11.203F, -6.63F, 0.0F, 22.406F, 13.26F, 0.0F, N), PartPose.offsetAndRotation(14.4639F, -31.8F, 2.75F, 1.5708F, 0.0F, -1.5939F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(270, 38).addBox(-11.203F, -6.63F, 0.0F, 22.406F, 13.26F, 0.0F, N), PartPose.offsetAndRotation(-14.4639F, -31.8F, 2.75F, -1.5708F, 0.0F, -1.5477F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(315, 38).addBox(-11.203F, -6.63F, 0.0F, 22.406F, 13.26F, 0.0F, N), PartPose.offsetAndRotation(14.4639F, -31.8F, 16.01F, 1.5708F, 0.0F, -1.5939F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(360, 38).addBox(-11.203F, -6.63F, 0.0F, 22.406F, 13.26F, 0.0F, N), PartPose.offsetAndRotation(-14.4639F, -31.8F, 16.01F, -1.5708F, 0.0F, -1.5477F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(405, 38).addBox(-13.2435F, -5.404F, 0.0F, 22.406F, 13.26F, 0.0F, N), PartPose.offsetAndRotation(14.5111F, -29.76F, 30.496F, -1.5708F, 0.0F, 1.5477F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(32, 42).addBox(-9.1625F, -5.404F, 0.0F, 22.406F, 13.26F, 0.0F, N), PartPose.offsetAndRotation(-14.5111F, -29.76F, 30.496F, -1.5708F, 0.0F, -1.5477F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(416, 104).addBox(-5.8F, -1.5207F, 0.0F, 11.6F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -44.25F, -19.0F, -0.8086F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(440, 104).addBox(-5.8F, -1.5207F, 0.0F, 11.6F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(13.1F, -44.25F, -19.0F, -0.8086F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(464, 104).addBox(-5.8F, -1.5403F, 0.0F, 11.6F, 3.0806F, 0.0F, N), PartPose.offsetAndRotation(-10.5F, -45.65F, -19.0F, -1.3416F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(488, 104).addBox(-5.8F, -1.5403F, 0.0F, 11.6F, 3.0806F, 0.0F, N), PartPose.offsetAndRotation(10.5F, -45.65F, -19.0F, -1.8F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(346, 52).addBox(-9.0F, -5.8F, 0.0F, 18.0F, 11.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -46.0F, -19.0F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-5.8F, -1.5207F, 0.0F, 11.6F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -44.25F, -7.4F, -0.8086F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(24, 105).addBox(-5.8F, -1.5207F, 0.0F, 11.6F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(13.1F, -44.25F, -7.4F, -0.8086F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(48, 105).addBox(-5.8F, -1.5403F, 0.0F, 11.6F, 3.0806F, 0.0F, N), PartPose.offsetAndRotation(-10.5F, -45.65F, -7.4F, -1.3416F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(72, 105).addBox(-5.8F, -1.5403F, 0.0F, 11.6F, 3.0806F, 0.0F, N), PartPose.offsetAndRotation(10.5F, -45.65F, -7.4F, -1.8F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(382, 52).addBox(-9.0F, -5.8F, 0.0F, 18.0F, 11.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -46.0F, -7.4F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(96, 105).addBox(-5.8F, -1.5207F, 0.0F, 11.6F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -44.25F, 4.2F, -0.8086F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(120, 105).addBox(-5.8F, -1.5207F, 0.0F, 11.6F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(13.1F, -44.25F, 4.2F, -0.8086F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(144, 105).addBox(-5.8F, -1.5403F, 0.0F, 11.6F, 3.0806F, 0.0F, N), PartPose.offsetAndRotation(-10.5F, -45.65F, 4.2F, -1.3416F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(168, 105).addBox(-5.8F, -1.5403F, 0.0F, 11.6F, 3.0806F, 0.0F, N), PartPose.offsetAndRotation(10.5F, -45.65F, 4.2F, -1.8F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(16, 56).addBox(-9.0F, -5.8F, 0.0F, 18.0F, 11.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -46.0F, 4.2F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(192, 105).addBox(-5.8F, -1.5207F, 0.0F, 11.6F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -44.25F, 15.8F, -0.8086F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(216, 105).addBox(-5.8F, -1.5207F, 0.0F, 11.6F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(13.1F, -44.25F, 15.8F, -0.8086F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(240, 105).addBox(-5.8F, -1.5403F, 0.0F, 11.6F, 3.0806F, 0.0F, N), PartPose.offsetAndRotation(-10.5F, -45.65F, 15.8F, -1.3416F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(264, 105).addBox(-5.8F, -1.5403F, 0.0F, 11.6F, 3.0806F, 0.0F, N), PartPose.offsetAndRotation(10.5F, -45.65F, 15.8F, -1.8F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(52, 56).addBox(-9.0F, -5.8F, 0.0F, 18.0F, 11.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -46.0F, 15.8F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(288, 105).addBox(-5.8F, -1.5207F, 0.0F, 11.6F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -44.25F, 27.4F, -0.8086F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(312, 105).addBox(-5.8F, -1.5207F, 0.0F, 11.6F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(13.1F, -44.25F, 27.4F, -0.8086F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(336, 108).addBox(-5.8F, -1.5403F, 0.0F, 11.6F, 3.0806F, 0.0F, N), PartPose.offsetAndRotation(-10.5F, -45.65F, 27.4F, -1.3416F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(360, 108).addBox(-5.8F, -1.5403F, 0.0F, 11.6F, 3.0806F, 0.0F, N), PartPose.offsetAndRotation(10.5F, -45.65F, 27.4F, -1.8F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(88, 56).addBox(-9.0F, -5.8F, 0.0F, 18.0F, 11.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -46.0F, 27.4F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(417, 100).addBox(-14.2F, -1.9209F, 0.0F, 28.4F, 3.8419F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -44.5F, -26.0F, -0.6747F, 0.0F, 0.0F));
        body.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(428, 121).addBox(-1.8489F, -0.6115F, 0.0F, 3.9862F, 1.8345F, 0.0F, N), PartPose.offsetAndRotation(13.4667F, -43.8333F, -25.6F, 1.4954F, -0.6461F, -2.334F));
        body.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(436, 121).addBox(-2.1373F, -0.6115F, 0.0F, 3.9862F, 1.8345F, 0.0F, N), PartPose.offsetAndRotation(-13.4667F, -43.8333F, -25.6F, 1.4954F, 0.6461F, 2.334F));
        body.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(0, 101).addBox(-14.2F, -1.9209F, 0.0F, 28.4F, 3.8419F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -44.5F, 34.4F, 2.4669F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(444, 121).addBox(-2.1374F, -0.6115F, 0.0F, 3.9862F, 1.8345F, 0.0F, N), PartPose.offsetAndRotation(13.4667F, -43.8333F, 34.0F, -1.6462F, -0.6461F, 0.8076F));
        body.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(452, 121).addBox(-1.8488F, -0.6115F, 0.0F, 3.9862F, 1.8345F, 0.0F, N), PartPose.offsetAndRotation(-13.4667F, -43.8333F, 34.0F, -1.6462F, 0.6461F, -0.8076F));
        body.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(391, 0).addBox(-14.9F, -11.1005F, 0.0F, 29.8F, 22.2009F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -32.1F, 35.7F, 3.1326F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(199, 23).addBox(-14.9F, -7.5F, 0.0F, 29.8F, 15.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -13.9F, 35.8F, 3.1416F, 0.0F, 3.1416F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(205, 115).addBox(-12.9F, -7.8F, -36.2F, 25.8F, 1.4F, 0.0F, N)
            .texOffs(152, 115).addBox(-13.1F, -17.8F, -36.2F, 26.2F, 1.2F, 0.0F, N)
            .texOffs(55, 125).addBox(-12.3F, -18.4F, -36.2F, 24.6F, 0.6F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(398, 123).addBox(-1.0521F, -0.6698F, 0.0F, 2.1042F, 1.3397F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -21.0F, -29.9F, 1.0642F, 1.3521F, 1.5708F));
        body_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(403, 123).addBox(-1.0521F, -0.6698F, 0.0F, 2.1042F, 1.3397F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -21.0F, -29.9F, 1.0642F, -1.3521F, -1.5708F));
        body_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(417, 125).addBox(-2.603F, -0.05F, 0.0F, 5.206F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -9.4F, -28.95F, 1.5708F, 0.0F, 1.5228F));
        body_detail.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(428, 125).addBox(-2.603F, -0.05F, 0.0F, 5.206F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -9.4F, -28.95F, -1.5708F, 0.0F, 1.6188F));
        body_detail.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(313, 125).addBox(-4.3535F, -0.05F, 0.0F, 8.807F, 0.1002F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -16.35F, -28.95F, -1.5306F, 0.0F, -1.5306F));
        body_detail.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(331, 125).addBox(-4.4534F, -0.05F, 0.0F, 8.807F, 0.1002F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -16.35F, -28.95F, -1.5306F, 0.0F, 1.5306F));
        body_detail.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(34, 126).addBox(-0.7703F, -0.0691F, 0.0F, 1.5406F, 0.1381F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -21.3F, -28.95F, -0.8097F, 0.0F, -1.0744F));
        body_detail.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(38, 126).addBox(-0.7703F, -0.0691F, 0.0F, 1.5406F, 0.1381F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -21.3F, -28.95F, -0.8097F, 0.0F, 1.0744F));
        body_detail.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(204, 119).addBox(-6.47F, -0.6824F, 0.0F, 12.94F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -21.4F, -22.43F, -0.4964F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(230, 119).addBox(-6.47F, -0.6824F, 0.0F, 12.94F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -21.4F, -22.43F, -0.4964F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(308, 119).addBox(-6.47F, -0.6824F, 0.0F, 12.94F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -21.4F, -9.49F, -0.4964F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(334, 119).addBox(-6.47F, -0.6824F, 0.0F, 12.94F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -21.4F, -9.49F, -0.4964F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(412, 119).addBox(-6.47F, -0.6824F, 0.0F, 12.94F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -21.4F, 3.45F, -0.4964F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(438, 119).addBox(-6.47F, -0.6824F, 0.0F, 12.94F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -21.4F, 3.45F, -0.4964F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(26, 120).addBox(-6.47F, -0.6824F, 0.0F, 12.94F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -21.4F, 16.39F, -0.4964F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(52, 121).addBox(-6.47F, -0.6824F, 0.0F, 12.94F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -21.4F, 16.39F, -0.4964F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(130, 121).addBox(-6.47F, -0.6824F, 0.0F, 12.94F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -21.4F, 29.33F, -0.4964F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(156, 121).addBox(-6.47F, -0.6824F, 0.0F, 12.94F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -21.4F, 29.33F, -0.4964F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(225, 117).addBox(-10.819F, -0.7477F, 0.0F, 21.6379F, 1.4954F, 0.0F, N), PartPose.offsetAndRotation(13.9523F, -32.3F, -28.8F, 0.0F, 0.1484F, 1.5708F));
        body_detail.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(439, 115).addBox(-10.8218F, -0.3F, -0.3F, 21.6436F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.2723F, -32.3F, -28.8F, -1.5708F, 0.1484F, 1.5477F));
        body_detail.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(269, 117).addBox(-10.819F, -0.7477F, 0.0F, 21.6379F, 1.4954F, 0.0F, N), PartPose.offsetAndRotation(-13.9523F, -32.3F, -28.8F, 0.0F, 0.1484F, 1.5708F));
        body_detail.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(0, 116).addBox(-10.8218F, -0.3F, -0.3F, 21.6436F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.2723F, -32.3F, -28.8F, -1.5708F, 0.1484F, 1.5939F));
        body_detail.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(313, 117).addBox(-10.701F, -0.7477F, 0.0F, 21.4021F, 1.4954F, 0.0F, N), PartPose.offsetAndRotation(13.9523F, -32.3F, 35.75F, -3.1416F, -0.014F, 1.5708F));
        body_detail.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(90, 117).addBox(-10.7039F, -0.3F, -0.3F, 21.4078F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.2723F, -32.3F, 35.75F, -1.5708F, -0.014F, 1.5477F));
        body_detail.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(356, 117).addBox(-10.7011F, -0.7477F, 0.0F, 21.4021F, 1.4954F, 0.0F, N), PartPose.offsetAndRotation(-13.9523F, -32.3F, 35.75F, -3.1416F, -0.014F, 1.5708F));
        body_detail.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(180, 117).addBox(-10.7039F, -0.3F, -0.3F, 21.4078F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.2723F, -32.3F, 35.75F, -1.5708F, -0.014F, 1.5939F));
        body_detail.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(200, 121).addBox(-3.0676F, -0.9416F, 0.0F, 6.4653F, 1.4125F, 0.0F, N), PartPose.offsetAndRotation(11.7333F, -44.7667F, -25.6F, -0.8865F, 0.3803F, 0.5233F));
        body_detail.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(213, 121).addBox(-3.3977F, -0.9416F, 0.0F, 6.4653F, 1.4125F, 0.0F, N), PartPose.offsetAndRotation(-11.7333F, -44.7667F, -25.6F, -0.8865F, -0.3803F, -0.5233F));
        body_detail.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(226, 121).addBox(-3.3976F, -0.9416F, 0.0F, 6.4653F, 1.4125F, 0.0F, N), PartPose.offsetAndRotation(11.7333F, -44.7667F, 34.0F, 2.2551F, 0.3803F, -2.6183F));
        body_detail.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(239, 121).addBox(-3.0677F, -0.9416F, 0.0F, 6.4653F, 1.4125F, 0.0F, N), PartPose.offsetAndRotation(-11.7333F, -44.7667F, 34.0F, 2.2551F, -0.3803F, 2.6183F));
        body_detail.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(474, 121).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSWDU), PartPose.offsetAndRotation(14.7F, -6.0F, -23.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(481, 121).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -23.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(488, 121).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -23.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(495, 121).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -23.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(502, 121).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NDU), PartPose.offsetAndRotation(14.7F, -6.0F, -23.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(0, 122).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NDU), PartPose.offsetAndRotation(14.7F, -6.0F, -23.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(7, 122).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NDU), PartPose.offsetAndRotation(14.7F, -6.0F, -23.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(14, 122).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -23.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(21, 122).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -23.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(28, 122).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -23.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(35, 122).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSEDU), PartPose.offsetAndRotation(14.7F, -6.0F, -23.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(42, 122).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSWDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -23.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(49, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -23.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(56, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -23.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(63, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -23.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(70, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, SDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -23.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(77, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, SDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -23.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(84, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, SDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -23.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(91, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -23.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(98, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -23.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(105, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -23.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(112, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSEDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -23.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(126, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSWDU), PartPose.offsetAndRotation(14.7F, -6.0F, 23.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(133, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 23.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(140, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 23.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(147, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 23.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(154, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 23.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(161, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 23.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(168, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 23.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(175, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 23.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(182, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 23.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(189, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 23.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(196, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSEDU), PartPose.offsetAndRotation(14.7F, -6.0F, 23.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(203, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSWDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 23.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(210, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 23.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(217, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 23.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(224, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 23.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(231, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 23.0F, 1.5708F, -1.2598F, -1.5708F));
    }

    private static void body2(PartDefinition root) {
        PartDefinition body = root.getChild("body");
        PartDefinition body_detail = root.getChild("body").getChild("detail");
        body_detail.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(238, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 23.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(245, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 23.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(252, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 23.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(259, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 23.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(266, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 23.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(273, 123).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSEDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 23.0F, -1.5708F, -0.0159F, 1.5708F));
        PartDefinition hood = body.addOrReplaceChild("hood", CubeListBuilder.create(), PartPose.offset(0.0F, -22.15F, -29.0F));
        hood.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(135, 112).addBox(-6.9367F, -1.3538F, 0.0F, 13.4134F, 2.7259F, 0.0F, N), PartPose.offsetAndRotation(-6.425F, 3.05F, -6.3F, -0.727F, 0.0009F, -0.0456F));
        hood.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(162, 112).addBox(-6.4767F, -1.3538F, 0.0F, 13.4134F, 2.7259F, 0.0F, N), PartPose.offsetAndRotation(6.425F, 3.05F, -6.3F, -0.727F, -0.0009F, 0.0456F));
        hood.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(358, 104).addBox(-7.1334F, -1.9466F, 0.0F, 14.0038F, 3.9436F, 0.0F, N), PartPose.offsetAndRotation(-6.85F, 1.3125F, -3.6F, -1.1797F, 0.0034F, -0.0333F));
        hood.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(387, 104).addBox(-6.8704F, -1.9466F, 0.0F, 14.0038F, 3.9436F, 0.0F, N), PartPose.offsetAndRotation(6.85F, 1.3125F, -3.6F, -1.1797F, -0.0034F, 0.0333F));
        hood.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(94, 119).addBox(-7.0072F, -0.9219F, 0.0F, 14.0144F, 1.8439F, 0.0F, N), PartPose.offsetAndRotation(-7.0F, 0.375F, -0.9F, -1.3522F, 0.0F, -0.025F));
        hood.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(123, 119).addBox(-7.0072F, -0.9219F, 0.0F, 14.0144F, 1.8439F, 0.0F, N), PartPose.offsetAndRotation(7.0F, 0.375F, -0.9F, -1.3522F, 0.0F, 0.025F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(0, 78).addBox(-7.4F, -15.4F, -36.6F, 14.8F, 5.4F, 1.0F, NS)
            .texOffs(433, 112).addBox(-1.6F, -13.6F, -36.95F, 3.2F, 2.0F, 0.55F, NWEDU)
            .texOffs(471, 83).addBox(0.0F, -9.0F, -38.6F, 13.4F, 3.8F, 2.0F, NSEDU)
            .texOffs(189, 84).addBox(-13.4F, -9.0F, -38.6F, 13.4F, 3.8F, 2.0F, NSWDU)
            .texOffs(418, 108).addBox(-3.4F, -8.7F, -38.75F, 6.8F, 3.4F, 0.3F, NWEDU)
            .texOffs(0, 109).addBox(-3.0F, -8.3F, -38.95F, 6.0F, 2.6F, 0.4F, NWEDU)
            .texOffs(505, 44).addBox(17.4F, -34.0F, -28.4F, 2.0F, 8.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(241, 90).addBox(17.6F, -33.7F, -27.05F, 1.6F, 4.98F, 0.15F, SE)
            .texOffs(73, 113).addBox(17.6F, -28.4F, -27.05F, 1.6F, 2.1F, 0.15F, SE)
            .texOffs(505, 54).addBox(-19.4F, -34.0F, -28.4F, 2.0F, 8.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(341, 90).addBox(-19.2F, -33.7F, -27.05F, 1.6F, 4.98F, 0.15F, SE)
            .texOffs(77, 113).addBox(-19.2F, -28.4F, -27.05F, 1.6F, 2.1F, 0.15F, SE)
            .texOffs(505, 64).addBox(-15.0F, -19.7F, 35.8F, 2.3F, 8.6F, 0.58F, CubeDeformation.NONE)
            .texOffs(240, 65).addBox(12.7F, -19.7F, 35.8F, 2.3F, 8.6F, 0.58F, CubeDeformation.NONE)
            .texOffs(74, 77).addBox(4.75F, -7.6F, 35.6F, 9.65F, 3.0F, 3.2F, NSEDU)
            .texOffs(32, 78).addBox(-4.75F, -7.6F, 35.6F, 9.5F, 3.0F, 3.2F, NSDU)
            .texOffs(445, 78).addBox(-14.4F, -7.6F, 35.6F, 9.65F, 3.0F, 3.2F, NSWDU)
            .texOffs(433, 108).addBox(-3.4F, -7.8F, 38.65F, 6.8F, 3.4F, 0.3F, CubeDeformation.NONE)
            .texOffs(13, 109).addBox(-3.0F, -7.4F, 38.75F, 6.0F, 2.6F, 0.4F, SWEDU)
            .texOffs(253, 52).addBox(-13.6F, -20.8F, -30.0F, 27.2F, 11.2F, 0.6F, NSWU)
            .texOffs(125, 84).addBox(-13.6F, -22.4F, -30.6F, 27.2F, 1.2F, 4.4F, CubeDeformation.NONE)
            .texOffs(415, 95).addBox(-13.6F, -21.2F, -29.4F, 27.2F, 2.2F, 2.8F, SW)
            .texOffs(358, 100).addBox(-13.6F, -19.0F, -29.4F, 27.2F, 1.6F, 2.0F, S)
            .texOffs(310, 96).addBox(-10.0F, -23.4F, -28.6F, 6.0F, 1.6F, 2.7F, NSWED)
            .texOffs(420, 64).addBox(3.8F, -13.4F, -19.5F, 6.4F, 3.8F, 5.2F, NWE)
            .texOffs(0, 68).addBox(-10.2F, -13.4F, -19.5F, 6.4F, 3.8F, 5.2F, NWE)
            .texOffs(418, 52).addBox(0.0F, -20.75F, -11.2F, 13.6F, 11.15F, 0.6F, NSU)
            .texOffs(447, 57).addBox(0.0F, -31.75F, -11.2F, 13.6F, 11.0F, 0.6F, NSE)
            .texOffs(476, 57).addBox(0.0F, -42.8F, -11.2F, 13.6F, 11.05F, 0.6F, NSED)
            .texOffs(253, 64).addBox(-13.6F, -20.75F, -11.2F, 13.6F, 11.15F, 0.6F, NSU)
            .texOffs(282, 64).addBox(-13.6F, -31.75F, -11.2F, 13.6F, 11.0F, 0.6F, NSW)
            .texOffs(311, 64).addBox(-13.6F, -42.8F, -11.2F, 13.6F, 11.05F, 0.6F, NSWD)
            .texOffs(457, 112).addBox(-1.0F, -46.8F, -20.4F, 2.0F, 1.2F, 1.8F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(125, 0).addBox(-33.6333F, -14.6039F, 0.0F, 66.3F, 22.406F, 0.0F, N), PartPose.offsetAndRotation(14.0927F, -28.3896F, 3.2333F, -0.0231F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(258, 0).addBox(-32.6667F, -14.6039F, 0.0F, 66.3F, 22.406F, 0.0F, N), PartPose.offsetAndRotation(-14.0927F, -28.3896F, 3.2333F, -0.0231F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(259, 23).addBox(-9.1585F, -6.6121F, 0.0F, 18.2213F, 14.1192F, 0.0F, N), PartPose.offsetAndRotation(14.2639F, -31.7954F, -19.25F, 1.5708F, -0.1067F, -1.5939F));
        trim.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(296, 23).addBox(-9.0628F, -6.6121F, 0.0F, 18.2213F, 14.1192F, 0.0F, N), PartPose.offsetAndRotation(-14.2639F, -31.7954F, -19.25F, 1.5708F, 0.1067F, 1.5939F));
        trim.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(451, 0).addBox(-13.9F, -10.8189F, 0.0F, 27.8F, 21.6379F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -32.2823F, -28.6813F, -0.1484F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(451, 22).addBox(-13.9F, -10.7011F, 0.0F, 27.8F, 21.4021F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -32.3F, 35.63F, 3.1276F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(2, 0).addBox(-30.7F, -13.7F, 0.0F, 61.4F, 27.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -42.85F, 4.2F, 1.5708F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(125, 52).addBox(-15.8F, -6.125F, 0.0F, 31.6F, 12.25F, 0.0F, N), PartPose.offsetAndRotation(6.275F, -24.8F, 36.0F, -3.1416F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(307, 76).addBox(-3.7F, -4.0F, 0.0F, 7.4F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(6.7F, -33.0F, 35.85F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(189, 52).addBox(-15.8F, -6.125F, 0.0F, 31.6F, 12.25F, 0.0F, N), PartPose.offsetAndRotation(-6.275F, -24.8F, 36.0F, -3.1416F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(322, 76).addBox(-3.7F, -4.0F, 0.0F, 7.4F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-6.7F, -33.0F, 35.85F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSWDU), PartPose.offsetAndRotation(12.15F, -6.0F, -23.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSD), PartPose.offsetAndRotation(12.15F, -6.0F, -23.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSD), PartPose.offsetAndRotation(12.15F, -6.0F, -23.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSD), PartPose.offsetAndRotation(12.15F, -6.0F, -23.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSD), PartPose.offsetAndRotation(12.15F, -6.0F, -23.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NS), PartPose.offsetAndRotation(12.15F, -6.0F, -23.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSD), PartPose.offsetAndRotation(12.15F, -6.0F, -23.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(12.15F, -6.0F, -23.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(333, 23).addBox(-7.3F, -7.3F, 0.0F, 14.6F, 14.6F, 0.0F, N), PartPose.offsetAndRotation(9.6F, -6.0F, -23.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSWDU), PartPose.offsetAndRotation(-12.15F, -6.0F, -23.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSU), PartPose.offsetAndRotation(-12.15F, -6.0F, -23.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSU), PartPose.offsetAndRotation(-12.15F, -6.0F, -23.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSU), PartPose.offsetAndRotation(-12.15F, -6.0F, -23.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSU), PartPose.offsetAndRotation(-12.15F, -6.0F, -23.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NS), PartPose.offsetAndRotation(-12.15F, -6.0F, -23.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSU), PartPose.offsetAndRotation(-12.15F, -6.0F, -23.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(-12.15F, -6.0F, -23.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(363, 23).addBox(-7.3F, -7.3F, 0.0F, 14.6F, 14.6F, 0.0F, N), PartPose.offsetAndRotation(-9.6F, -6.0F, -23.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSWDU), PartPose.offsetAndRotation(12.15F, -6.0F, 23.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSD), PartPose.offsetAndRotation(12.15F, -6.0F, 23.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSD), PartPose.offsetAndRotation(12.15F, -6.0F, 23.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSD), PartPose.offsetAndRotation(12.15F, -6.0F, 23.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSD), PartPose.offsetAndRotation(12.15F, -6.0F, 23.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSD), PartPose.offsetAndRotation(12.15F, -6.0F, 23.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSD), PartPose.offsetAndRotation(12.15F, -6.0F, 23.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(12.15F, -6.0F, 23.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(393, 23).addBox(-7.3F, -7.3F, 0.0F, 14.6F, 14.6F, 0.0F, N), PartPose.offsetAndRotation(9.6F, -6.0F, 23.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSWDU), PartPose.offsetAndRotation(-12.15F, -6.0F, 23.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSU), PartPose.offsetAndRotation(-12.15F, -6.0F, 23.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSU), PartPose.offsetAndRotation(-12.15F, -6.0F, 23.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSU), PartPose.offsetAndRotation(-12.15F, -6.0F, 23.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSU), PartPose.offsetAndRotation(-12.15F, -6.0F, 23.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSU), PartPose.offsetAndRotation(-12.15F, -6.0F, 23.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSU), PartPose.offsetAndRotation(-12.15F, -6.0F, 23.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(325, 90).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(-12.15F, -6.0F, 23.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(2, 28).addBox(-7.3F, -7.3F, 0.0F, 14.6F, 14.6F, 0.0F, N), PartPose.offsetAndRotation(-9.6F, -6.0F, 23.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(474, 100).addBox(-33.0F, -7.0F, -6.7F, 13.5F, 1.8F, 1.4F, NSWU)
            .texOffs(57, 101).addBox(-19.5F, -7.0F, -6.7F, 13.25F, 1.8F, 1.4F, NSDU)
            .texOffs(87, 101).addBox(-6.25F, -7.0F, -6.7F, 13.5F, 1.8F, 1.4F, NSDU)
            .texOffs(117, 101).addBox(7.25F, -7.0F, -6.7F, 13.25F, 1.8F, 1.4F, NSDU)
            .texOffs(147, 101).addBox(20.5F, -7.0F, -6.7F, 13.5F, 1.8F, 1.4F, NSEDU)
            .texOffs(177, 101).addBox(-33.0F, -7.0F, 5.3F, 13.5F, 1.8F, 1.4F, NSWU)
            .texOffs(207, 101).addBox(-19.5F, -7.0F, 5.3F, 13.25F, 1.8F, 1.4F, NSDU)
            .texOffs(237, 101).addBox(-6.25F, -7.0F, 5.3F, 13.5F, 1.8F, 1.4F, NSDU)
            .texOffs(267, 101).addBox(7.25F, -7.0F, 5.3F, 13.25F, 1.8F, 1.4F, NSDU)
            .texOffs(297, 101).addBox(20.5F, -7.0F, 5.3F, 13.5F, 1.8F, 1.4F, NSEDU)
            .texOffs(448, 108).addBox(-20.2F, -15.55F, -10.5F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(462, 108).addBox(-20.2F, -15.55F, -4.5F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(476, 108).addBox(-20.2F, -15.55F, 3.5F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(490, 108).addBox(-20.2F, -15.55F, 9.5F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(77, 42).addBox(-26.4F, -22.8F, 13.4F, 7.15F, 12.6F, 0.5F, NSWDU)
            .texOffs(93, 42).addBox(-19.25F, -22.8F, 13.4F, 7.05F, 12.6F, 0.5F, NSEDU)
            .texOffs(109, 42).addBox(-26.4F, -22.8F, -13.9F, 7.15F, 12.6F, 0.5F, NSWDU)
            .texOffs(0, 43).addBox(-19.25F, -22.8F, -13.9F, 7.05F, 12.6F, 0.5F, NSEDU)
            .texOffs(378, 83).addBox(0.0F, -42.0F, -14.85F, 33.0F, 5.0F, 0.5F, NWEDU)
            .texOffs(58, 84).addBox(0.0F, -42.0F, 14.35F, 33.0F, 5.0F, 0.5F, SWEDU)
            .texOffs(309, 52).addBox(0.4F, -33.6F, -14.8019F, 17.2F, 10.6F, 0.85F, CubeDeformation.NONE)
            .texOffs(388, 64).addBox(1.4F, -32.6F, -14.9519F, 15.2F, 8.6F, 0.7F, NWEDU)
            .texOffs(423, 23).addBox(19.6F, -34.6F, -14.8519F, 10.8F, 14.0F, 0.5F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(231, 90).addBox(-1.3F, -1.9F, -1.0F, 2.6F, 3.8F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.2F, -7.1F, -36.8F, 0.0F, -0.3491F, 0.0F));
        trim.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(295, 90).addBox(-1.3F, -1.9F, -1.0F, 2.6F, 3.8F, 2.0F, NSWDU), PartPose.offsetAndRotation(-14.2F, -7.1F, -36.8F, 0.0F, 0.3491F, 0.0F));
        trim.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(358, 76).addBox(14.0F, 8.0F, -5.6F, 1.8F, 7.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(364, 76).addBox(-15.2F, 8.0F, -5.6F, 1.8F, 7.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(124, 65).addBox(0.0F, 20.25F, -9.6F, 13.6F, 9.15F, 0.6F, NSEU)
            .texOffs(153, 65).addBox(0.0F, 11.0F, -9.6F, 13.6F, 9.25F, 0.6F, NSED)
            .texOffs(182, 65).addBox(-13.6F, 20.25F, -9.6F, 13.6F, 9.15F, 0.6F, NSWU)
            .texOffs(211, 65).addBox(-13.6F, 11.0F, -9.6F, 13.6F, 9.25F, 0.6F, NSWD)
            .texOffs(125, 23).addBox(14.3519F, -17.8F, -23.5F, 3.6F, 17.6F, 0.9F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(20, 113).addBox(-8.0F, -20.8F, -21.15F, 2.0F, 1.6F, 0.75F, NSWED), PartPose.offsetAndRotation(0.0F, -10.6643F, 6.5036F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(230, 75).addBox(-3.4F, -3.35F, -0.7F, 6.8F, 6.7F, 1.4F, NWU), PartPose.offsetAndRotation(7.0F, -14.1F, -17.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(450, 44).addBox(3.7F, -25.5F, -14.7F, 6.6F, 11.1F, 1.4F, NWED)
            .texOffs(246, 65).addBox(9.5F, -23.5F, -15.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(54, 68).addBox(3.5F, -23.5F, -15.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(328, 96).addBox(4.9F, -29.8F, -14.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE)
            .texOffs(467, 44).addBox(-10.3F, -25.5F, -14.7F, 6.6F, 11.1F, 1.4F, NWED)
            .texOffs(60, 68).addBox(-4.5F, -23.5F, -15.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(66, 68).addBox(-10.5F, -23.5F, -15.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(340, 100).addBox(-9.1F, -29.8F, -14.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 2.6377F, -3.3042F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(247, 76).addBox(-3.4F, -3.35F, -0.7F, 6.8F, 6.7F, 1.4F, NWEU), PartPose.offsetAndRotation(-7.0F, -14.1F, -17.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(311, 121).addBox(-2.603F, -0.8F, 0.0F, 5.206F, 1.6F, 0.0F, N), PartPose.offsetAndRotation(14.9949F, -9.3946F, -29.8F, 1.5708F, 0.0F, -1.5228F));
        trim.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(322, 121).addBox(-2.603F, -0.8F, 0.0F, 5.206F, 1.6F, 0.0F, N), PartPose.offsetAndRotation(-14.9949F, -9.3946F, -29.8F, 1.5708F, 0.0F, 1.5228F));
        trim.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(363, 121).addBox(-2.402F, -0.8F, 0.0F, 4.8039F, 1.6F, 0.0F, N), PartPose.offsetAndRotation(15.0201F, -14.4052F, -29.8003F, -1.5682F, 0.0F, 1.5292F));
        trim.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(373, 121).addBox(-2.4019F, -0.8F, 0.0F, 4.8039F, 1.6F, 0.0F, N), PartPose.offsetAndRotation(-15.0201F, -14.4052F, -29.8003F, -1.5682F, 0.0F, -1.5292F));
        trim.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(208, 90).addBox(-5.65F, -2.603F, 0.0F, 11.3F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(14.9949F, -9.3946F, -23.25F, 0.048F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(272, 90).addBox(-5.65F, -2.603F, 0.0F, 11.3F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(-14.9949F, -9.3946F, -23.25F, 0.048F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(264, 96).addBox(-5.65F, -2.4017F, 0.0F, 11.3F, 4.8034F, 0.0F, N), PartPose.offsetAndRotation(15.0244F, -14.405F, -23.25F, -0.0398F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(287, 96).addBox(-5.65F, -2.4017F, 0.0F, 11.3F, 4.8034F, 0.0F, N), PartPose.offsetAndRotation(-15.0244F, -14.405F, -23.25F, -0.0398F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(405, 89).addBox(-6.5F, -2.603F, 0.0F, 13.0F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(14.9949F, -9.3946F, -11.1F, 0.048F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(471, 89).addBox(-6.5F, -2.603F, 0.0F, 13.0F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(-14.9949F, -9.3946F, -11.1F, 0.048F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(245, 91).addBox(-6.5F, -2.4017F, 0.0F, 13.0F, 4.8034F, 0.0F, N), PartPose.offsetAndRotation(15.0244F, -14.405F, -11.1F, -0.0398F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(475, 95).addBox(-6.5F, -2.4017F, 0.0F, 13.0F, 4.8034F, 0.0F, N), PartPose.offsetAndRotation(-15.0244F, -14.405F, -11.1F, -0.0398F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(52, 90).addBox(-6.5F, -2.603F, 0.0F, 13.0F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(14.9949F, -9.3946F, 1.9F, 0.048F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(78, 90).addBox(-6.5F, -2.603F, 0.0F, 13.0F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(-14.9949F, -9.3946F, 1.9F, 0.048F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(108, 96).addBox(-6.5F, -2.4017F, 0.0F, 13.0F, 4.8034F, 0.0F, N), PartPose.offsetAndRotation(15.0244F, -14.405F, 1.9F, -0.0398F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(134, 96).addBox(-6.5F, -2.4017F, 0.0F, 13.0F, 4.8034F, 0.0F, N), PartPose.offsetAndRotation(-15.0244F, -14.405F, 1.9F, -0.0398F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(104, 90).addBox(-6.5F, -2.603F, 0.0F, 13.0F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(14.9949F, -9.3946F, 14.9F, 0.048F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(130, 90).addBox(-6.5F, -2.603F, 0.0F, 13.0F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(-14.9949F, -9.3946F, 14.9F, 0.048F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(160, 96).addBox(-6.5F, -2.4017F, 0.0F, 13.0F, 4.8034F, 0.0F, N), PartPose.offsetAndRotation(15.0244F, -14.405F, 14.9F, -0.0398F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(186, 96).addBox(-6.5F, -2.4017F, 0.0F, 13.0F, 4.8034F, 0.0F, N), PartPose.offsetAndRotation(-15.0244F, -14.405F, 14.9F, -0.0398F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(156, 90).addBox(-6.5F, -2.603F, 0.0F, 13.0F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(14.9949F, -9.3946F, 27.9F, 0.048F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(182, 90).addBox(-6.5F, -2.603F, 0.0F, 13.0F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(-14.9949F, -9.3946F, 27.9F, 0.048F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(212, 96).addBox(-6.5F, -2.4017F, 0.0F, 13.0F, 4.8034F, 0.0F, N), PartPose.offsetAndRotation(15.0244F, -14.405F, 27.9F, -0.0398F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(238, 96).addBox(-6.5F, -2.4017F, 0.0F, 13.0F, 4.8034F, 0.0F, N), PartPose.offsetAndRotation(-15.0244F, -14.405F, 27.9F, -0.0398F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(24, 68).addBox(14.3518F, -9.0F, -34.9F, 6.8F, 9.0F, 0.5F, NSU)
            .texOffs(39, 68).addBox(14.3518F, -18.0F, -34.9F, 6.8F, 9.0F, 0.5F, NSD), PartPose.offsetAndRotation(-12.815F, -8.9101F, 0.0F, -1.5708F, 0.0F, 0.4189F));
        trim.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(319, 112).addBox(0.0F, -34.9F, -21.3519F, 9.0F, 1.7F, 0.4F, NSWDU)
            .texOffs(338, 112).addBox(9.0F, -34.9F, -21.3519F, 9.0F, 1.7F, 0.4F, NSEDU), PartPose.offsetAndRotation(-12.815F, -8.9101F, 0.0F, 0.4189F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(135, 23).addBox(-16.0F, -7.302F, 0.0F, 32.0F, 14.6039F, 0.0F, N), PartPose.offsetAndRotation(-14.6571F, -29.5032F, 17.0F, -0.0231F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(351, 95).addBox(-16.0F, -2.4F, 0.0F, 32.0F, 4.8F, 0.0F, N), PartPose.offsetAndRotation(-15.12F, -19.6F, 17.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(32, 113).addBox(-1.0F, -1.6F, -0.4287F, 2.0F, 1.6F, 0.8574F, D), PartPose.offsetAndRotation(0.0F, -46.6F, 14.0F, -1.309F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(32, 113).addBox(-1.0F, -1.6F, -0.4287F, 2.0F, 1.6F, 0.8574F, D), PartPose.offsetAndRotation(0.0F, -46.6F, 14.0F, -0.7854F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(32, 113).addBox(-1.0F, -1.6F, -0.4287F, 2.0F, 1.6F, 0.8574F, D), PartPose.offsetAndRotation(0.0F, -46.6F, 14.0F, -0.2618F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(32, 113).addBox(-1.0F, -1.6F, -0.4287F, 2.0F, 1.6F, 0.8574F, D), PartPose.offsetAndRotation(0.0F, -46.6F, 14.0F, 0.2618F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(32, 113).addBox(-1.0F, -1.6F, -0.4287F, 2.0F, 1.6F, 0.8574F, D), PartPose.offsetAndRotation(0.0F, -46.6F, 14.0F, 0.7854F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(32, 113).addBox(-1.0F, -1.6F, -0.4287F, 2.0F, 1.6F, 0.8574F, D), PartPose.offsetAndRotation(0.0F, -46.6F, 14.0F, 1.309F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(32, 113).addBox(-1.0F, -1.6F, -0.4287F, 2.0F, 1.6F, 0.8574F, D), PartPose.offsetAndRotation(0.0F, -46.6F, 14.0F, 1.8326F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(32, 113).addBox(-1.0F, -1.6F, -0.4287F, 2.0F, 1.6F, 0.8574F, D), PartPose.offsetAndRotation(0.0F, -46.6F, 14.0F, 2.3562F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(32, 113).addBox(-1.0F, -1.6F, -0.4287F, 2.0F, 1.6F, 0.8574F, D), PartPose.offsetAndRotation(0.0F, -46.6F, 14.0F, 2.8798F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(32, 113).addBox(-1.0F, -1.6F, -0.4287F, 2.0F, 1.6F, 0.8574F, D), PartPose.offsetAndRotation(0.0F, -46.6F, 14.0F, -2.8798F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(32, 113).addBox(-1.0F, -1.6F, -0.4287F, 2.0F, 1.6F, 0.8574F, D), PartPose.offsetAndRotation(0.0F, -46.6F, 14.0F, -2.3562F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(32, 113).addBox(-1.0F, -1.6F, -0.4287F, 2.0F, 1.6F, 0.8574F, D), PartPose.offsetAndRotation(0.0F, -46.6F, 14.0F, -1.8326F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(99, 109).addBox(-0.8896F, -3.32F, -1.0F, 1.7792F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -50.6F, 14.0F, -1.5708F, 0.2618F, 0.0F));
        trim.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(99, 109).addBox(-0.8896F, -3.32F, -1.0F, 1.7792F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -50.6F, 14.0F, -1.5708F, 0.7854F, 0.0F));
        trim.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(99, 109).addBox(-0.8896F, -3.32F, -1.0F, 1.7792F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -50.6F, 14.0F, -1.5708F, 1.309F, 0.0F));
        trim.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(99, 109).addBox(-0.8896F, -3.32F, -1.0F, 1.7792F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -50.6F, 14.0F, 1.5708F, 1.309F, 3.1416F));
        trim.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(99, 109).addBox(-0.8896F, -3.32F, -1.0F, 1.7792F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -50.6F, 14.0F, 1.5708F, 0.7854F, 3.1416F));
        trim.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(99, 109).addBox(-0.8896F, -3.32F, -1.0F, 1.7792F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -50.6F, 14.0F, 1.5708F, 0.2618F, 3.1416F));
        trim.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(99, 109).addBox(-0.8896F, -3.32F, -1.0F, 1.7792F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -50.6F, 14.0F, 1.5708F, -0.2618F, -3.1416F));
        trim.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(99, 109).addBox(-0.8896F, -3.32F, -1.0F, 1.7792F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -50.6F, 14.0F, 1.5708F, -0.7854F, -3.1416F));
        trim.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(99, 109).addBox(-0.8896F, -3.32F, -1.0F, 1.7792F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -50.6F, 14.0F, 1.5708F, -1.309F, -3.1416F));
        trim.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(99, 109).addBox(-0.8896F, -3.32F, -1.0F, 1.7792F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -50.6F, 14.0F, -1.5708F, -1.309F, 0.0F));
        trim.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(99, 109).addBox(-0.8896F, -3.32F, -1.0F, 1.7792F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -50.6F, 14.0F, -1.5708F, -0.7854F, 0.0F));
        trim.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(99, 109).addBox(-0.8896F, -3.32F, -1.0F, 1.7792F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -50.6F, 14.0F, -1.5708F, -0.2618F, 0.0F));
        trim.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(82, 109).addBox(-1.12F, -4.18F, -1.0F, 2.2401F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -52.6F, 14.0F, -1.5708F, 0.2618F, 0.0F));
        trim.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(82, 109).addBox(-1.12F, -4.18F, -1.0F, 2.2401F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -52.6F, 14.0F, -1.5708F, 0.7854F, 0.0F));
        trim.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(82, 109).addBox(-1.12F, -4.18F, -1.0F, 2.2401F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -52.6F, 14.0F, -1.5708F, 1.309F, 0.0F));
        trim.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(82, 109).addBox(-1.12F, -4.18F, -1.0F, 2.2401F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -52.6F, 14.0F, 1.5708F, 1.309F, 3.1416F));
        trim.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(82, 109).addBox(-1.12F, -4.18F, -1.0F, 2.2401F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -52.6F, 14.0F, 1.5708F, 0.7854F, 3.1416F));
        trim.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(82, 109).addBox(-1.12F, -4.18F, -1.0F, 2.2401F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -52.6F, 14.0F, 1.5708F, 0.2618F, 3.1416F));
        trim.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(82, 109).addBox(-1.12F, -4.18F, -1.0F, 2.2401F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -52.6F, 14.0F, 1.5708F, -0.2618F, -3.1416F));
        trim.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(82, 109).addBox(-1.12F, -4.18F, -1.0F, 2.2401F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -52.6F, 14.0F, 1.5708F, -0.7854F, -3.1416F));
        trim.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(82, 109).addBox(-1.12F, -4.18F, -1.0F, 2.2401F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -52.6F, 14.0F, 1.5708F, -1.309F, -3.1416F));
        trim.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(82, 109).addBox(-1.12F, -4.18F, -1.0F, 2.2401F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -52.6F, 14.0F, -1.5708F, -1.309F, 0.0F));
        trim.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(82, 109).addBox(-1.12F, -4.18F, -1.0F, 2.2401F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -52.6F, 14.0F, -1.5708F, -0.7854F, 0.0F));
        trim.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(82, 109).addBox(-1.12F, -4.18F, -1.0F, 2.2401F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -52.6F, 14.0F, -1.5708F, -0.2618F, 0.0F));
        trim.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(72, 109).addBox(-1.3505F, -5.04F, -1.0F, 2.7009F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -54.6F, 14.0F, -1.5708F, 0.2618F, 0.0F));
        trim.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(72, 109).addBox(-1.3505F, -5.04F, -1.0F, 2.7009F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -54.6F, 14.0F, -1.5708F, 0.7854F, 0.0F));
        trim.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(72, 109).addBox(-1.3505F, -5.04F, -1.0F, 2.7009F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -54.6F, 14.0F, -1.5708F, 1.309F, 0.0F));
        trim.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(72, 109).addBox(-1.3505F, -5.04F, -1.0F, 2.7009F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -54.6F, 14.0F, 1.5708F, 1.309F, 3.1416F));
        trim.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(72, 109).addBox(-1.3505F, -5.04F, -1.0F, 2.7009F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -54.6F, 14.0F, 1.5708F, 0.7854F, 3.1416F));
        trim.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(72, 109).addBox(-1.3505F, -5.04F, -1.0F, 2.7009F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -54.6F, 14.0F, 1.5708F, 0.2618F, 3.1416F));
        trim.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(72, 109).addBox(-1.3505F, -5.04F, -1.0F, 2.7009F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -54.6F, 14.0F, 1.5708F, -0.2618F, -3.1416F));
        trim.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(72, 109).addBox(-1.3505F, -5.04F, -1.0F, 2.7009F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -54.6F, 14.0F, 1.5708F, -0.7854F, -3.1416F));
        trim.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(72, 109).addBox(-1.3505F, -5.04F, -1.0F, 2.7009F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -54.6F, 14.0F, 1.5708F, -1.309F, -3.1416F));
        trim.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(72, 109).addBox(-1.3505F, -5.04F, -1.0F, 2.7009F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -54.6F, 14.0F, -1.5708F, -1.309F, 0.0F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim = root.getChild("trim");
        trim.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(72, 109).addBox(-1.3505F, -5.04F, -1.0F, 2.7009F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -54.6F, 14.0F, -1.5708F, -0.7854F, 0.0F));
        trim.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(72, 109).addBox(-1.3505F, -5.04F, -1.0F, 2.7009F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -54.6F, 14.0F, -1.5708F, -0.2618F, 0.0F));
        trim.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(337, 76).addBox(-1.5809F, -5.9F, -1.0F, 3.1618F, 5.9F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -56.6F, 14.0F, -1.5708F, 0.2618F, 0.0F));
        trim.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(337, 76).addBox(-1.5809F, -5.9F, -1.0F, 3.1618F, 5.9F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -56.6F, 14.0F, -1.5708F, 0.7854F, 0.0F));
        trim.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(337, 76).addBox(-1.5809F, -5.9F, -1.0F, 3.1618F, 5.9F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -56.6F, 14.0F, -1.5708F, 1.309F, 0.0F));
        trim.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(337, 76).addBox(-1.5809F, -5.9F, -1.0F, 3.1618F, 5.9F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -56.6F, 14.0F, 1.5708F, 1.309F, 3.1416F));
        trim.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(337, 76).addBox(-1.5809F, -5.9F, -1.0F, 3.1618F, 5.9F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -56.6F, 14.0F, 1.5708F, 0.7854F, 3.1416F));
        trim.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(337, 76).addBox(-1.5809F, -5.9F, -1.0F, 3.1618F, 5.9F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -56.6F, 14.0F, 1.5708F, 0.2618F, 3.1416F));
        trim.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(337, 76).addBox(-1.5809F, -5.9F, -1.0F, 3.1618F, 5.9F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -56.6F, 14.0F, 1.5708F, -0.2618F, -3.1416F));
        trim.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(337, 76).addBox(-1.5809F, -5.9F, -1.0F, 3.1618F, 5.9F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -56.6F, 14.0F, 1.5708F, -0.7854F, -3.1416F));
        trim.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(337, 76).addBox(-1.5809F, -5.9F, -1.0F, 3.1618F, 5.9F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -56.6F, 14.0F, 1.5708F, -1.309F, -3.1416F));
        trim.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(337, 76).addBox(-1.5809F, -5.9F, -1.0F, 3.1618F, 5.9F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -56.6F, 14.0F, -1.5708F, -1.309F, 0.0F));
        trim.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(337, 76).addBox(-1.5809F, -5.9F, -1.0F, 3.1618F, 5.9F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -56.6F, 14.0F, -1.5708F, -0.7854F, 0.0F));
        trim.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(337, 76).addBox(-1.5809F, -5.9F, -1.0F, 3.1618F, 5.9F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -56.6F, 14.0F, -1.5708F, -0.2618F, 0.0F));
        trim.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(61, 109).addBox(-1.7953F, -6.7F, -0.7F, 3.5905F, 2.1F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -57.8F, 14.0F, -1.5708F, 0.2618F, 0.0F));
        trim.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(61, 109).addBox(-1.7953F, -6.7F, -0.7F, 3.5905F, 2.1F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -57.8F, 14.0F, -1.5708F, 0.7854F, 0.0F));
        trim.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(61, 109).addBox(-1.7953F, -6.7F, -0.7F, 3.5905F, 2.1F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -57.8F, 14.0F, -1.5708F, 1.309F, 0.0F));
        trim.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(61, 109).addBox(-1.7953F, -6.7F, -0.7F, 3.5905F, 2.1F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -57.8F, 14.0F, 1.5708F, 1.309F, 3.1416F));
        trim.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(61, 109).addBox(-1.7953F, -6.7F, -0.7F, 3.5905F, 2.1F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -57.8F, 14.0F, 1.5708F, 0.7854F, 3.1416F));
        trim.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(61, 109).addBox(-1.7953F, -6.7F, -0.7F, 3.5905F, 2.1F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -57.8F, 14.0F, 1.5708F, 0.2618F, 3.1416F));
        trim.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(61, 109).addBox(-1.7953F, -6.7F, -0.7F, 3.5905F, 2.1F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -57.8F, 14.0F, 1.5708F, -0.2618F, -3.1416F));
        trim.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(61, 109).addBox(-1.7953F, -6.7F, -0.7F, 3.5905F, 2.1F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -57.8F, 14.0F, 1.5708F, -0.7854F, -3.1416F));
        trim.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(61, 109).addBox(-1.7953F, -6.7F, -0.7F, 3.5905F, 2.1F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -57.8F, 14.0F, 1.5708F, -1.309F, -3.1416F));
        trim.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(61, 109).addBox(-1.7953F, -6.7F, -0.7F, 3.5905F, 2.1F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -57.8F, 14.0F, -1.5708F, -1.309F, 0.0F));
        trim.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(61, 109).addBox(-1.7953F, -6.7F, -0.7F, 3.5905F, 2.1F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -57.8F, 14.0F, -1.5708F, -0.7854F, 0.0F));
        trim.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(61, 109).addBox(-1.7953F, -6.7F, -0.7F, 3.5905F, 2.1F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -57.8F, 14.0F, -1.5708F, -0.2618F, 0.0F));
        trim.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(498, 74).addBox(-1.6613F, -6.2F, -1.0F, 3.3226F, 6.2F, 2.0F, ND), PartPose.offsetAndRotation(0.0F, -59.4F, 14.0F, -1.5708F, 0.2618F, 0.0F));
        trim.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(498, 74).addBox(-1.6613F, -6.2F, -1.0F, 3.3226F, 6.2F, 2.0F, ND), PartPose.offsetAndRotation(0.0F, -59.4F, 14.0F, -1.5708F, 0.7854F, 0.0F));
        trim.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(498, 74).addBox(-1.6613F, -6.2F, -1.0F, 3.3226F, 6.2F, 2.0F, ND), PartPose.offsetAndRotation(0.0F, -59.4F, 14.0F, -1.5708F, 1.309F, 0.0F));
        trim.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(498, 74).addBox(-1.6613F, -6.2F, -1.0F, 3.3226F, 6.2F, 2.0F, ND), PartPose.offsetAndRotation(0.0F, -59.4F, 14.0F, 1.5708F, 1.309F, 3.1416F));
        trim.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(498, 74).addBox(-1.6613F, -6.2F, -1.0F, 3.3226F, 6.2F, 2.0F, ND), PartPose.offsetAndRotation(0.0F, -59.4F, 14.0F, 1.5708F, 0.7854F, 3.1416F));
        trim.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(498, 74).addBox(-1.6613F, -6.2F, -1.0F, 3.3226F, 6.2F, 2.0F, ND), PartPose.offsetAndRotation(0.0F, -59.4F, 14.0F, 1.5708F, 0.2618F, 3.1416F));
        trim.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(498, 74).addBox(-1.6613F, -6.2F, -1.0F, 3.3226F, 6.2F, 2.0F, ND), PartPose.offsetAndRotation(0.0F, -59.4F, 14.0F, 1.5708F, -0.2618F, -3.1416F));
        trim.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(498, 74).addBox(-1.6613F, -6.2F, -1.0F, 3.3226F, 6.2F, 2.0F, ND), PartPose.offsetAndRotation(0.0F, -59.4F, 14.0F, 1.5708F, -0.7854F, -3.1416F));
        trim.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(498, 74).addBox(-1.6613F, -6.2F, -1.0F, 3.3226F, 6.2F, 2.0F, ND), PartPose.offsetAndRotation(0.0F, -59.4F, 14.0F, 1.5708F, -1.309F, -3.1416F));
        trim.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(498, 74).addBox(-1.6613F, -6.2F, -1.0F, 3.3226F, 6.2F, 2.0F, ND), PartPose.offsetAndRotation(0.0F, -59.4F, 14.0F, -1.5708F, -1.309F, 0.0F));
        trim.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(498, 74).addBox(-1.6613F, -6.2F, -1.0F, 3.3226F, 6.2F, 2.0F, ND), PartPose.offsetAndRotation(0.0F, -59.4F, 14.0F, -1.5708F, -0.7854F, 0.0F));
        trim.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(498, 74).addBox(-1.6613F, -6.2F, -1.0F, 3.3226F, 6.2F, 2.0F, ND), PartPose.offsetAndRotation(0.0F, -59.4F, 14.0F, -1.5708F, -0.2618F, 0.0F));
        trim.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(348, 76).addBox(-1.5005F, -5.6F, -0.75F, 3.001F, 5.6F, 1.5F, ND), PartPose.offsetAndRotation(0.0F, -61.15F, 14.0F, -1.5708F, 0.2618F, 0.0F));
        trim.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(348, 76).addBox(-1.5005F, -5.6F, -0.75F, 3.001F, 5.6F, 1.5F, ND), PartPose.offsetAndRotation(0.0F, -61.15F, 14.0F, -1.5708F, 0.7854F, 0.0F));
        trim.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(348, 76).addBox(-1.5005F, -5.6F, -0.75F, 3.001F, 5.6F, 1.5F, ND), PartPose.offsetAndRotation(0.0F, -61.15F, 14.0F, -1.5708F, 1.309F, 0.0F));
        trim.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(348, 76).addBox(-1.5005F, -5.6F, -0.75F, 3.001F, 5.6F, 1.5F, ND), PartPose.offsetAndRotation(0.0F, -61.15F, 14.0F, 1.5708F, 1.309F, 3.1416F));
        trim.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(348, 76).addBox(-1.5005F, -5.6F, -0.75F, 3.001F, 5.6F, 1.5F, ND), PartPose.offsetAndRotation(0.0F, -61.15F, 14.0F, 1.5708F, 0.7854F, 3.1416F));
        trim.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(348, 76).addBox(-1.5005F, -5.6F, -0.75F, 3.001F, 5.6F, 1.5F, ND), PartPose.offsetAndRotation(0.0F, -61.15F, 14.0F, 1.5708F, 0.2618F, 3.1416F));
        trim.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(348, 76).addBox(-1.5005F, -5.6F, -0.75F, 3.001F, 5.6F, 1.5F, ND), PartPose.offsetAndRotation(0.0F, -61.15F, 14.0F, 1.5708F, -0.2618F, -3.1416F));
        trim.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(348, 76).addBox(-1.5005F, -5.6F, -0.75F, 3.001F, 5.6F, 1.5F, ND), PartPose.offsetAndRotation(0.0F, -61.15F, 14.0F, 1.5708F, -0.7854F, -3.1416F));
        trim.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(348, 76).addBox(-1.5005F, -5.6F, -0.75F, 3.001F, 5.6F, 1.5F, ND), PartPose.offsetAndRotation(0.0F, -61.15F, 14.0F, 1.5708F, -1.309F, -3.1416F));
        trim.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(348, 76).addBox(-1.5005F, -5.6F, -0.75F, 3.001F, 5.6F, 1.5F, ND), PartPose.offsetAndRotation(0.0F, -61.15F, 14.0F, -1.5708F, -1.309F, 0.0F));
        trim.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(348, 76).addBox(-1.5005F, -5.6F, -0.75F, 3.001F, 5.6F, 1.5F, ND), PartPose.offsetAndRotation(0.0F, -61.15F, 14.0F, -1.5708F, -0.7854F, 0.0F));
        trim.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(348, 76).addBox(-1.5005F, -5.6F, -0.75F, 3.001F, 5.6F, 1.5F, ND), PartPose.offsetAndRotation(0.0F, -61.15F, 14.0F, -1.5708F, -0.2618F, 0.0F));
        trim.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(378, 76).addBox(-1.313F, -4.9F, -0.85F, 2.6259F, 4.9F, 1.7F, ND), PartPose.offsetAndRotation(0.0F, -62.75F, 14.0F, -1.5708F, 0.2618F, 0.0F));
        trim.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(378, 76).addBox(-1.313F, -4.9F, -0.85F, 2.6259F, 4.9F, 1.7F, ND), PartPose.offsetAndRotation(0.0F, -62.75F, 14.0F, -1.5708F, 0.7854F, 0.0F));
        trim.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(378, 76).addBox(-1.313F, -4.9F, -0.85F, 2.6259F, 4.9F, 1.7F, ND), PartPose.offsetAndRotation(0.0F, -62.75F, 14.0F, -1.5708F, 1.309F, 0.0F));
        trim.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(378, 76).addBox(-1.313F, -4.9F, -0.85F, 2.6259F, 4.9F, 1.7F, ND), PartPose.offsetAndRotation(0.0F, -62.75F, 14.0F, 1.5708F, 1.309F, 3.1416F));
        trim.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(378, 76).addBox(-1.313F, -4.9F, -0.85F, 2.6259F, 4.9F, 1.7F, ND), PartPose.offsetAndRotation(0.0F, -62.75F, 14.0F, 1.5708F, 0.7854F, 3.1416F));
        trim.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(378, 76).addBox(-1.313F, -4.9F, -0.85F, 2.6259F, 4.9F, 1.7F, ND), PartPose.offsetAndRotation(0.0F, -62.75F, 14.0F, 1.5708F, 0.2618F, 3.1416F));
        trim.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(378, 76).addBox(-1.313F, -4.9F, -0.85F, 2.6259F, 4.9F, 1.7F, ND), PartPose.offsetAndRotation(0.0F, -62.75F, 14.0F, 1.5708F, -0.2618F, -3.1416F));
        trim.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(378, 76).addBox(-1.313F, -4.9F, -0.85F, 2.6259F, 4.9F, 1.7F, ND), PartPose.offsetAndRotation(0.0F, -62.75F, 14.0F, 1.5708F, -0.7854F, -3.1416F));
        trim.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(378, 76).addBox(-1.313F, -4.9F, -0.85F, 2.6259F, 4.9F, 1.7F, ND), PartPose.offsetAndRotation(0.0F, -62.75F, 14.0F, 1.5708F, -1.309F, -3.1416F));
        trim.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(378, 76).addBox(-1.313F, -4.9F, -0.85F, 2.6259F, 4.9F, 1.7F, ND), PartPose.offsetAndRotation(0.0F, -62.75F, 14.0F, -1.5708F, -1.309F, 0.0F));
        trim.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(378, 76).addBox(-1.313F, -4.9F, -0.85F, 2.6259F, 4.9F, 1.7F, ND), PartPose.offsetAndRotation(0.0F, -62.75F, 14.0F, -1.5708F, -0.7854F, 0.0F));
        trim.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(378, 76).addBox(-1.313F, -4.9F, -0.85F, 2.6259F, 4.9F, 1.7F, ND), PartPose.offsetAndRotation(0.0F, -62.75F, 14.0F, -1.5708F, -0.2618F, 0.0F));
        trim.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(333, 90).addBox(-1.0718F, -4.0F, -0.7F, 2.1436F, 4.0F, 1.4F, ND), PartPose.offsetAndRotation(0.0F, -64.3F, 14.0F, -1.5708F, 0.2618F, 0.0F));
        trim.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(333, 90).addBox(-1.0718F, -4.0F, -0.7F, 2.1436F, 4.0F, 1.4F, ND), PartPose.offsetAndRotation(0.0F, -64.3F, 14.0F, -1.5708F, 0.7854F, 0.0F));
        trim.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(333, 90).addBox(-1.0718F, -4.0F, -0.7F, 2.1436F, 4.0F, 1.4F, ND), PartPose.offsetAndRotation(0.0F, -64.3F, 14.0F, -1.5708F, 1.309F, 0.0F));
        trim.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(333, 90).addBox(-1.0718F, -4.0F, -0.7F, 2.1436F, 4.0F, 1.4F, ND), PartPose.offsetAndRotation(0.0F, -64.3F, 14.0F, 1.5708F, 1.309F, 3.1416F));
        trim.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(333, 90).addBox(-1.0718F, -4.0F, -0.7F, 2.1436F, 4.0F, 1.4F, ND), PartPose.offsetAndRotation(0.0F, -64.3F, 14.0F, 1.5708F, 0.7854F, 3.1416F));
        trim.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(333, 90).addBox(-1.0718F, -4.0F, -0.7F, 2.1436F, 4.0F, 1.4F, ND), PartPose.offsetAndRotation(0.0F, -64.3F, 14.0F, 1.5708F, 0.2618F, 3.1416F));
        trim.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(333, 90).addBox(-1.0718F, -4.0F, -0.7F, 2.1436F, 4.0F, 1.4F, ND), PartPose.offsetAndRotation(0.0F, -64.3F, 14.0F, 1.5708F, -0.2618F, -3.1416F));
        trim.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(333, 90).addBox(-1.0718F, -4.0F, -0.7F, 2.1436F, 4.0F, 1.4F, ND), PartPose.offsetAndRotation(0.0F, -64.3F, 14.0F, 1.5708F, -0.7854F, -3.1416F));
        trim.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(333, 90).addBox(-1.0718F, -4.0F, -0.7F, 2.1436F, 4.0F, 1.4F, ND), PartPose.offsetAndRotation(0.0F, -64.3F, 14.0F, 1.5708F, -1.309F, -3.1416F));
        trim.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(333, 90).addBox(-1.0718F, -4.0F, -0.7F, 2.1436F, 4.0F, 1.4F, ND), PartPose.offsetAndRotation(0.0F, -64.3F, 14.0F, -1.5708F, -1.309F, 0.0F));
        trim.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(333, 90).addBox(-1.0718F, -4.0F, -0.7F, 2.1436F, 4.0F, 1.4F, ND), PartPose.offsetAndRotation(0.0F, -64.3F, 14.0F, -1.5708F, -0.7854F, 0.0F));
        trim.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(333, 90).addBox(-1.0718F, -4.0F, -0.7F, 2.1436F, 4.0F, 1.4F, ND), PartPose.offsetAndRotation(0.0F, -64.3F, 14.0F, -1.5708F, -0.2618F, 0.0F));
        trim.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(352, 100).addBox(-0.7503F, -2.8F, -0.6F, 1.5005F, 2.8F, 1.2F, ND), PartPose.offsetAndRotation(0.0F, -65.6F, 14.0F, -1.5708F, 0.2618F, 0.0F));
        trim.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(352, 100).addBox(-0.7503F, -2.8F, -0.6F, 1.5005F, 2.8F, 1.2F, ND), PartPose.offsetAndRotation(0.0F, -65.6F, 14.0F, -1.5708F, 0.7854F, 0.0F));
        trim.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(352, 100).addBox(-0.7503F, -2.8F, -0.6F, 1.5005F, 2.8F, 1.2F, ND), PartPose.offsetAndRotation(0.0F, -65.6F, 14.0F, -1.5708F, 1.309F, 0.0F));
        trim.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(352, 100).addBox(-0.7503F, -2.8F, -0.6F, 1.5005F, 2.8F, 1.2F, ND), PartPose.offsetAndRotation(0.0F, -65.6F, 14.0F, 1.5708F, 1.309F, 3.1416F));
        trim.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(352, 100).addBox(-0.7503F, -2.8F, -0.6F, 1.5005F, 2.8F, 1.2F, ND), PartPose.offsetAndRotation(0.0F, -65.6F, 14.0F, 1.5708F, 0.7854F, 3.1416F));
        trim.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(352, 100).addBox(-0.7503F, -2.8F, -0.6F, 1.5005F, 2.8F, 1.2F, ND), PartPose.offsetAndRotation(0.0F, -65.6F, 14.0F, 1.5708F, 0.2618F, 3.1416F));
        trim.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(352, 100).addBox(-0.7503F, -2.8F, -0.6F, 1.5005F, 2.8F, 1.2F, ND), PartPose.offsetAndRotation(0.0F, -65.6F, 14.0F, 1.5708F, -0.2618F, -3.1416F));
        trim.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(352, 100).addBox(-0.7503F, -2.8F, -0.6F, 1.5005F, 2.8F, 1.2F, ND), PartPose.offsetAndRotation(0.0F, -65.6F, 14.0F, 1.5708F, -0.7854F, -3.1416F));
        trim.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(352, 100).addBox(-0.7503F, -2.8F, -0.6F, 1.5005F, 2.8F, 1.2F, ND), PartPose.offsetAndRotation(0.0F, -65.6F, 14.0F, 1.5708F, -1.309F, -3.1416F));
        trim.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(352, 100).addBox(-0.7503F, -2.8F, -0.6F, 1.5005F, 2.8F, 1.2F, ND), PartPose.offsetAndRotation(0.0F, -65.6F, 14.0F, -1.5708F, -1.309F, 0.0F));
        trim.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(352, 100).addBox(-0.7503F, -2.8F, -0.6F, 1.5005F, 2.8F, 1.2F, ND), PartPose.offsetAndRotation(0.0F, -65.6F, 14.0F, -1.5708F, -0.7854F, 0.0F));
        trim.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(352, 100).addBox(-0.7503F, -2.8F, -0.6F, 1.5005F, 2.8F, 1.2F, ND), PartPose.offsetAndRotation(0.0F, -65.6F, 14.0F, -1.5708F, -0.2618F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(349, 125).addBox(2.7F, -29.15F, 35.9F, 8.0F, 0.45F, 0.25F, CubeDeformation.NONE)
            .texOffs(366, 125).addBox(2.7F, -37.3F, 35.9F, 8.0F, 0.45F, 0.25F, CubeDeformation.NONE)
            .texOffs(509, 74).addBox(10.25F, -37.0F, 35.9F, 0.45F, 8.0F, 0.25F, NSWE)
            .texOffs(269, 76).addBox(2.7F, -37.0F, 35.9F, 0.45F, 8.0F, 0.25F, NSWE)
            .texOffs(421, 123).addBox(11.9F, -11.8F, 35.9F, 1.4F, 0.8F, 0.45F, CubeDeformation.NONE)
            .texOffs(425, 123).addBox(11.9F, -25.2F, 35.9F, 1.4F, 0.8F, 0.45F, CubeDeformation.NONE)
            .texOffs(429, 123).addBox(11.9F, -38.6F, 35.9F, 1.4F, 0.8F, 0.45F, CubeDeformation.NONE)
            .texOffs(129, 109).addBox(0.95F, -25.2F, 36.0F, 0.7F, 3.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(383, 125).addBox(-10.7F, -29.15F, 35.9F, 8.0F, 0.45F, 0.25F, CubeDeformation.NONE)
            .texOffs(400, 125).addBox(-10.7F, -37.3F, 35.9F, 8.0F, 0.45F, 0.25F, CubeDeformation.NONE)
            .texOffs(271, 76).addBox(-3.15F, -37.0F, 35.9F, 0.45F, 8.0F, 0.25F, NSWE)
            .texOffs(273, 76).addBox(-10.7F, -37.0F, 35.9F, 0.45F, 8.0F, 0.25F, NSWE)
            .texOffs(433, 123).addBox(-12.9F, -11.8F, 35.9F, 1.4F, 0.8F, 0.45F, CubeDeformation.NONE)
            .texOffs(437, 123).addBox(-12.9F, -25.2F, 35.9F, 1.4F, 0.8F, 0.45F, CubeDeformation.NONE)
            .texOffs(441, 123).addBox(-12.9F, -38.6F, 35.9F, 1.4F, 0.8F, 0.45F, CubeDeformation.NONE)
            .texOffs(132, 109).addBox(-1.65F, -25.2F, 36.0F, 0.7F, 3.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(0, 0).addBox(-0.18F, -40.6F, 35.8F, 0.36F, 31.6F, 0.32F, CubeDeformation.NONE)
            .texOffs(189, 112).addBox(-6.0F, -6.7F, -32.5F, 12.0F, 1.3F, 1.0F, NSDU)
            .texOffs(215, 112).addBox(-6.0F, -6.7F, -16.25F, 12.0F, 1.3F, 1.0F, NSU)
            .texOffs(241, 112).addBox(-6.0F, -6.7F, 0.0F, 12.0F, 1.3F, 1.0F, NSDU)
            .texOffs(267, 112).addBox(-6.0F, -6.7F, 16.25F, 12.0F, 1.3F, 1.0F, NSDU)
            .texOffs(293, 112).addBox(-6.0F, -6.7F, 32.5F, 12.0F, 1.3F, 1.0F, NSDU)
            .texOffs(471, 117).addBox(-7.8F, -10.2F, -36.8F, 15.6F, 0.5F, 1.2F, CubeDeformation.NONE)
            .texOffs(0, 118).addBox(-7.8F, -15.8F, -36.8F, 15.6F, 0.5F, 1.2F, CubeDeformation.NONE)
            .texOffs(370, 76).addBox(-7.8F, -15.8F, -36.8F, 0.5F, 6.1F, 1.2F, CubeDeformation.NONE)
            .texOffs(374, 76).addBox(7.3F, -15.8F, -36.8F, 0.5F, 6.1F, 1.2F, CubeDeformation.NONE)
            .texOffs(441, 112).addBox(8.9F, -10.8F, -36.7F, 3.0F, 1.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(449, 112).addBox(-11.9F, -10.8F, -36.7F, 3.0F, 1.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(95, 115).addBox(-13.4F, -21.8F, -30.7F, 26.8F, 0.45F, 1.4F, NWDU)
            .texOffs(465, 112).addBox(11.3F, -44.05F, -27.7F, 2.2F, 1.05F, 0.9F, CubeDeformation.NONE)
            .texOffs(472, 112).addBox(-13.5F, -44.05F, -27.7F, 2.2F, 1.05F, 0.9F, CubeDeformation.NONE)
            .texOffs(345, 90).addBox(14.2F, -29.6F, -13.4F, 0.7F, 5.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(348, 90).addBox(-15.2F, -29.6F, -13.4F, 0.7F, 5.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(479, 112).addBox(1.9F, -42.45F, 35.6F, 2.2F, 1.05F, 0.9F, CubeDeformation.NONE)
            .texOffs(486, 112).addBox(-1.1F, -42.45F, 35.6F, 2.2F, 1.05F, 0.9F, CubeDeformation.NONE)
            .texOffs(493, 112).addBox(-4.1F, -42.45F, 35.6F, 2.2F, 1.05F, 0.9F, CubeDeformation.NONE)
            .texOffs(500, 112).addBox(11.5F, -42.45F, 35.6F, 2.2F, 1.05F, 0.9F, CubeDeformation.NONE)
            .texOffs(0, 113).addBox(-13.7F, -42.45F, 35.6F, 2.2F, 1.05F, 0.9F, CubeDeformation.NONE)
            .texOffs(362, 123).addBox(-13.8F, -6.55F, 38.7F, 2.6F, 0.9F, 0.3F, SWEDU)
            .texOffs(368, 123).addBox(11.2F, -6.55F, 38.7F, 2.6F, 0.9F, 0.3F, SWEDU)
            .texOffs(0, 125).addBox(-13.6F, -20.8F, -26.7F, 27.2F, 0.4F, 0.22F, SD)
            .texOffs(374, 123).addBox(11.1F, -20.55F, -26.7F, 2.2F, 1.1F, 0.35F, SWD)
            .texOffs(380, 123).addBox(-13.3F, -20.55F, -26.7F, 2.2F, 1.1F, 0.35F, SED)
            .texOffs(386, 123).addBox(2.5F, -20.55F, -26.7F, 2.2F, 1.1F, 0.35F, SWED)
            .texOffs(300, 121).addBox(4.4F, -18.9F, -27.5F, 5.2F, 1.2F, 0.3F, SWE)
            .texOffs(49, 113).addBox(16.2519F, -25.6F, 10.8F, 1.2F, 1.1F, 1.2F, NSEDU)
            .texOffs(54, 113).addBox(16.2519F, -25.6F, 12.3F, 1.2F, 1.1F, 1.2F, NSEDU)
            .texOffs(59, 113).addBox(16.2519F, -25.6F, 13.8F, 1.2F, 1.1F, 1.2F, NSEDU)
            .texOffs(64, 113).addBox(16.2519F, -25.6F, 15.3F, 1.2F, 1.1F, 1.2F, CubeDeformation.NONE), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(399, 117).addBox(-8.4503F, -0.56F, -0.36F, 16.9006F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.2449F, -31.7544F, -25.5222F, -1.5708F, 0.1067F, 1.5477F));
        trim_detail.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(435, 117).addBox(-8.4503F, -0.56F, -0.36F, 16.9006F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.2449F, -31.7544F, -25.5222F, -1.5708F, 0.1067F, 1.5939F));
        trim_detail.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(349, 115).addBox(-10.8218F, -0.42F, -0.3F, 21.6436F, 0.84F, 0.6F, SWEDU), PartPose.offsetAndRotation(13.8525F, -32.2861F, -28.45F, -1.5708F, 0.1484F, 1.5477F));
        trim_detail.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(394, 115).addBox(-10.8218F, -0.42F, -0.3F, 21.6436F, 0.84F, 0.6F, NWEDU), PartPose.offsetAndRotation(-13.8525F, -32.2861F, -28.45F, -1.5708F, 0.1484F, 1.5939F));
        trim_detail.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(257, 115).addBox(-10.8218F, -0.24F, -0.5F, 21.6436F, 0.48F, 1.0F, NSEDU), PartPose.offsetAndRotation(13.2523F, -32.3F, -28.8F, -1.5708F, 0.1484F, 1.5477F));
        trim_detail.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(303, 115).addBox(-10.8218F, -0.24F, -0.5F, 21.6436F, 0.48F, 1.0F, NSEDU), PartPose.offsetAndRotation(-13.2523F, -32.3F, -28.8F, -1.5708F, 0.1484F, 1.5939F));
        trim_detail.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(45, 116).addBox(-10.7039F, -0.24F, -0.5F, 21.4078F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.2523F, -32.3F, 35.75F, -1.5708F, -0.014F, 1.5477F));
        trim_detail.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(135, 117).addBox(-10.7039F, -0.24F, -0.5F, 21.4078F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.2523F, -32.3F, 35.75F, -1.5708F, -0.014F, 1.5939F));
        trim_detail.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(135, 109).addBox(-23.5F, -0.55F, -0.55F, 47.0F, 1.1F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, -5.8F, 0.5F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(408, 123).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(10.4F, -13.4F, -36.4F, 0.0F, 0.0F, 0.2618F));
        trim_detail.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(408, 123).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(10.4F, -13.4F, -36.4F, 0.0F, 0.0F, 0.7854F));
        trim_detail.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(408, 123).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(10.4F, -13.4F, -36.4F, 0.0F, 0.0F, 1.309F));
        trim_detail.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(408, 123).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(10.4F, -13.4F, -36.4F, 0.0F, 0.0F, 1.8326F));
        trim_detail.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(408, 123).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(10.4F, -13.4F, -36.4F, 0.0F, 0.0F, 2.3562F));
        trim_detail.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(408, 123).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(10.4F, -13.4F, -36.4F, 0.0F, 0.0F, 2.8798F));
        trim_detail.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(408, 123).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(10.4F, -13.4F, -36.4F, 0.0F, 0.0F, -2.8798F));
        trim_detail.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(408, 123).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(10.4F, -13.4F, -36.4F, 0.0F, 0.0F, -2.3562F));
        trim_detail.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(408, 123).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(10.4F, -13.4F, -36.4F, 0.0F, 0.0F, -1.8326F));
        trim_detail.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(408, 123).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(10.4F, -13.4F, -36.4F, 0.0F, 0.0F, -1.309F));
        trim_detail.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(408, 123).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(10.4F, -13.4F, -36.4F, 0.0F, 0.0F, -0.7854F));
        trim_detail.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(408, 123).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(10.4F, -13.4F, -36.4F, 0.0F, 0.0F, -0.2618F));
        trim_detail.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(408, 123).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(-10.4F, -13.4F, -36.4F, 0.0F, 0.0F, 0.2618F));
        trim_detail.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(408, 123).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(-10.4F, -13.4F, -36.4F, 0.0F, 0.0F, 0.7854F));
        trim_detail.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(408, 123).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(-10.4F, -13.4F, -36.4F, 0.0F, 0.0F, 1.309F));
        trim_detail.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(408, 123).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(-10.4F, -13.4F, -36.4F, 0.0F, 0.0F, 1.8326F));
        trim_detail.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(408, 123).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(-10.4F, -13.4F, -36.4F, 0.0F, 0.0F, 2.3562F));
        trim_detail.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(408, 123).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(-10.4F, -13.4F, -36.4F, 0.0F, 0.0F, 2.8798F));
        trim_detail.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(408, 123).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(-10.4F, -13.4F, -36.4F, 0.0F, 0.0F, -2.8798F));
        trim_detail.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(408, 123).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(-10.4F, -13.4F, -36.4F, 0.0F, 0.0F, -2.3562F));
        trim_detail.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(408, 123).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(-10.4F, -13.4F, -36.4F, 0.0F, 0.0F, -1.8326F));
        trim_detail.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(408, 123).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(-10.4F, -13.4F, -36.4F, 0.0F, 0.0F, -1.309F));
        trim_detail.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(408, 123).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(-10.4F, -13.4F, -36.4F, 0.0F, 0.0F, -0.7854F));
        trim_detail.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(408, 123).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(-10.4F, -13.4F, -36.4F, 0.0F, 0.0F, -0.2618F));
        trim_detail.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(34, 118).addBox(-7.2F, -0.3F, -0.3F, 14.4F, 0.6F, 0.6F, SWEDU), PartPose.offsetAndRotation(14.3416F, -41.4023F, -5.2F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(64, 119).addBox(-7.2F, -0.3F, -0.3F, 14.4F, 0.6F, 0.6F, NEDU), PartPose.offsetAndRotation(-14.3416F, -41.4023F, -5.2F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(280, 123).addBox(-1.3342F, -0.3F, -0.3F, 2.6683F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(16.1F, -27.12F, -27.3F, -3.1416F, -0.2268F, 3.1416F));
        trim_detail.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(287, 123).addBox(-1.3342F, -0.3F, -0.3F, 2.6683F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(16.1F, -32.4F, -27.3F, -3.1416F, -0.2268F, 3.1416F));
        trim_detail.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(294, 123).addBox(-1.3342F, -0.3F, -0.3F, 2.6683F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-16.1F, -27.12F, -27.3F, 0.0F, -0.2268F, 0.0F));
        trim_detail.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(301, 123).addBox(-1.3342F, -0.3F, -0.3F, 2.6683F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-16.1F, -32.4F, -27.3F, 0.0F, -0.2268F, 0.0F));
        trim_detail.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(392, 123).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(-7.0F, -20.0F, -20.8F, 0.4174F, -0.131F, 0.2864F));
        trim_detail.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(392, 123).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(-7.0F, -20.0F, -20.8F, 0.2675F, -0.3489F, 0.8951F));
        trim_detail.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(392, 123).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(-7.0F, -20.0F, -20.8F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(392, 123).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(-7.0F, -20.0F, -20.8F, -0.2675F, -0.3489F, 2.2465F));
        trim_detail.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(392, 123).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSU), PartPose.offsetAndRotation(-7.0F, -20.0F, -20.8F, -0.4174F, -0.131F, 2.8552F));
        trim_detail.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(392, 123).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSU), PartPose.offsetAndRotation(-7.0F, -20.0F, -20.8F, -0.4174F, 0.131F, -2.8552F));
        trim_detail.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(392, 123).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(-7.0F, -20.0F, -20.8F, -0.2675F, 0.3489F, -2.2465F));
        trim_detail.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(392, 123).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(-7.0F, -20.0F, -20.8F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(392, 123).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(-7.0F, -20.0F, -20.8F, 0.2675F, 0.3489F, -0.8951F));
        trim_detail.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(392, 123).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(-7.0F, -20.0F, -20.8F, 0.4174F, 0.131F, -0.2864F));
        trim_detail.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(93, 113).addBox(-7.35F, -23.1F, -20.92F, 0.7F, 2.7F, 0.24F, NSW), PartPose.offsetAndRotation(-27.0F, -22.4463F, 1.0095F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(93, 113).addBox(-7.35F, -23.1F, -20.92F, 0.7F, 2.7F, 0.24F, NSE), PartPose.offsetAndRotation(13.0F, -35.1346F, -4.9071F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(93, 113).addBox(-7.35F, -23.1F, -20.92F, 0.7F, 2.7F, 0.24F, NSWE), PartPose.offsetAndRotation(-14.0F, -46.9166F, -10.4012F, -0.4363F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(353, 121).addBox(-24.8F, -20.5F, 6.5F, 3.7F, 1.0F, 1.0F, NSD), PartPose.offsetAndRotation(0.0F, -10.6643F, 6.5036F, 1.5708F, -1.1345F, -1.5708F));
    }

    private static void trim3(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        PartDefinition trim = root.getChild("trim");
        trim_detail.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(503, 125).addBox(-6.6F, -20.15F, -22.4F, 2.0F, 0.25F, 0.3F, NSED)
            .texOffs(20, 126).addBox(-9.4F, -20.15F, -22.4F, 2.0F, 0.25F, 0.3F, NSWD), PartPose.offsetAndRotation(0.0F, -10.6643F, 6.5036F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(509, 115).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(-5.4F, -11.0F, -28.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(509, 117).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(-7.0F, -11.0F, -28.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(509, 119).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SED), PartPose.offsetAndRotation(-8.6F, -11.0F, -28.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(252, 121).addBox(4.5F, -26.2F, -14.5F, 5.0F, 0.7F, 1.1F, NWED)
            .texOffs(509, 121).addBox(7.9F, -27.5F, -14.1F, 0.4F, 1.4F, 0.4F, NWE)
            .texOffs(481, 123).addBox(5.7F, -27.5F, -14.1F, 0.4F, 1.4F, 0.4F, NWE)
            .texOffs(444, 64).addBox(10.2F, -26.0F, -13.3F, 0.8F, 9.0F, 0.15F, NE)
            .texOffs(265, 121).addBox(-9.5F, -26.2F, -14.5F, 5.0F, 0.7F, 1.1F, NWED)
            .texOffs(483, 123).addBox(-6.1F, -27.5F, -14.1F, 0.4F, 1.4F, 0.4F, NWE)
            .texOffs(485, 123).addBox(-8.3F, -27.5F, -14.1F, 0.4F, 1.4F, 0.4F, NWE)
            .texOffs(72, 68).addBox(-11.0F, -26.0F, -13.3F, 0.8F, 9.0F, 0.15F, NW), PartPose.offsetAndRotation(0.0F, 2.6377F, -3.3042F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(403, 121).addBox(-2.0F, -0.65F, -0.2F, 4.0F, 1.3F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -40.6F, -26.2F, 0.1396F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(46, 126).addBox(-0.8F, -0.2049F, 0.0F, 1.6F, 0.4099F, 0.0F, N), PartPose.offsetAndRotation(-14.8235F, -6.5746F, -29.8F, 0.2152F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(439, 125).addBox(-2.603F, -0.05F, 0.0F, 5.206F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(14.9949F, -9.3946F, -28.95F, 1.5708F, 0.0F, -1.5228F));
        trim_detail.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(450, 125).addBox(-2.603F, -0.05F, 0.0F, 5.206F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(-14.9949F, -9.3946F, -28.95F, 1.5708F, 0.0F, 1.5228F));
        trim_detail.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(483, 125).addBox(-2.4018F, -0.0501F, 0.0F, 4.8036F, 0.1001F, 0.0F, N), PartPose.offsetAndRotation(15.0233F, -14.405F, -28.9527F, -1.5486F, 0.0F, 1.5306F));
        trim_detail.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(493, 125).addBox(-2.4017F, -0.0501F, 0.0F, 4.8036F, 0.1001F, 0.0F, N), PartPose.offsetAndRotation(-15.0233F, -14.405F, -28.9527F, -1.5486F, 0.0F, -1.5306F));
        trim_detail.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(105, 125).addBox(-6.5F, -0.2049F, 0.0F, 13.0F, 0.4099F, 0.0F, N), PartPose.offsetAndRotation(14.8235F, -6.5746F, -11.1F, 0.2152F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(131, 125).addBox(-6.5F, -0.2049F, 0.0F, 13.0F, 0.4099F, 0.0F, N), PartPose.offsetAndRotation(-14.8235F, -6.5746F, -11.1F, 0.2152F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(157, 125).addBox(-6.5F, -0.2049F, 0.0F, 13.0F, 0.4099F, 0.0F, N), PartPose.offsetAndRotation(14.8235F, -6.5746F, 1.9F, 0.2152F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(183, 125).addBox(-6.5F, -0.2049F, 0.0F, 13.0F, 0.4099F, 0.0F, N), PartPose.offsetAndRotation(-14.8235F, -6.5746F, 1.9F, 0.2152F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(209, 125).addBox(-6.5F, -0.2049F, 0.0F, 13.0F, 0.4099F, 0.0F, N), PartPose.offsetAndRotation(14.8235F, -6.5746F, 14.9F, 0.2152F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(235, 125).addBox(-6.5F, -0.2049F, 0.0F, 13.0F, 0.4099F, 0.0F, N), PartPose.offsetAndRotation(-14.8235F, -6.5746F, 14.9F, 0.2152F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(261, 125).addBox(-6.5F, -0.2049F, 0.0F, 13.0F, 0.4099F, 0.0F, N), PartPose.offsetAndRotation(14.8235F, -6.5746F, 27.9F, 0.2152F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(287, 125).addBox(-6.5F, -0.2049F, 0.0F, 13.0F, 0.4099F, 0.0F, N), PartPose.offsetAndRotation(-14.8235F, -6.5746F, 27.9F, 0.2152F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(100, 126).addBox(-0.5F, -0.2049F, 0.0F, 1.0F, 0.4099F, 0.0F, N), PartPose.offsetAndRotation(14.8235F, -6.5746F, 34.9F, 0.2152F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(102, 126).addBox(-0.5F, -0.2049F, 0.0F, 1.0F, 0.4099F, 0.0F, N), PartPose.offsetAndRotation(-14.8235F, -6.5746F, 34.9F, 0.2152F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(461, 125).addBox(-2.603F, -0.5F, 0.0F, 5.206F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(14.9949F, -9.3946F, 34.9F, -1.5708F, 0.0F, 1.6188F));
        trim_detail.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(472, 125).addBox(-2.603F, -0.5F, 0.0F, 5.206F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(-14.9949F, -9.3946F, 34.9F, 1.5708F, 0.0F, 1.5228F));
        trim_detail.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(0, 126).addBox(-2.4017F, -0.5F, 0.0F, 4.8034F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(15.0244F, -14.405F, 34.9F, -1.5708F, 0.0F, 1.531F));
        trim_detail.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(10, 126).addBox(-2.4017F, -0.5F, 0.0F, 4.8034F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(-15.0244F, -14.405F, 34.9F, 1.5708F, 0.0F, 1.6105F));
        trim_detail.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(50, 126).addBox(-0.7F, -0.3003F, 0.0F, 1.4F, 0.6007F, 0.0F, N), PartPose.offsetAndRotation(15.1853F, -11.6904F, -8.3F, 0.048F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(53, 126).addBox(-0.7F, -0.3003F, 0.0F, 1.4F, 0.6007F, 0.0F, N), PartPose.offsetAndRotation(-15.1853F, -11.6904F, -8.3F, 0.048F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(56, 126).addBox(-0.7F, -0.3003F, 0.0F, 1.4F, 0.6007F, 0.0F, N), PartPose.offsetAndRotation(15.1373F, -10.6904F, -3.5F, 0.048F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(59, 126).addBox(-0.7F, -0.3003F, 0.0F, 1.4F, 0.6007F, 0.0F, N), PartPose.offsetAndRotation(-15.1373F, -10.6904F, -3.5F, 0.048F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(62, 126).addBox(-0.7F, -0.3F, 0.0F, 1.4F, 0.6F, 0.0F, N), PartPose.offsetAndRotation(15.1872F, -12.1021F, 2.7F, -0.0105F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(65, 126).addBox(-0.7F, -0.3F, 0.0F, 1.4F, 0.6F, 0.0F, N), PartPose.offsetAndRotation(-15.1872F, -12.1021F, 2.7F, -0.0105F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(68, 126).addBox(-0.7F, -0.3003F, 0.0F, 1.4F, 0.6007F, 0.0F, N), PartPose.offsetAndRotation(15.1469F, -10.8904F, 8.1F, 0.048F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(71, 126).addBox(-0.7F, -0.3003F, 0.0F, 1.4F, 0.6007F, 0.0F, N), PartPose.offsetAndRotation(-15.1469F, -10.8904F, 8.1F, 0.048F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(74, 126).addBox(-0.7F, -0.3001F, 0.0F, 1.4F, 0.6001F, 0.0F, N), PartPose.offsetAndRotation(15.1864F, -11.8962F, 13.3F, 0.0188F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(77, 126).addBox(-0.7F, -0.3001F, 0.0F, 1.4F, 0.6001F, 0.0F, N), PartPose.offsetAndRotation(-15.1864F, -11.8962F, 13.3F, 0.0188F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(80, 126).addBox(-0.7F, -0.3003F, 0.0F, 1.4F, 0.6007F, 0.0F, N), PartPose.offsetAndRotation(15.1661F, -11.2904F, 32.3F, 0.048F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(83, 126).addBox(-0.7F, -0.3003F, 0.0F, 1.4F, 0.6007F, 0.0F, N), PartPose.offsetAndRotation(-15.1661F, -11.2904F, 32.3F, 0.048F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(86, 126).addBox(-0.7F, -0.3003F, 0.0F, 1.4F, 0.6005F, 0.0F, N), PartPose.offsetAndRotation(15.164F, -12.9079F, -0.5F, -0.0398F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(89, 126).addBox(-0.7F, -0.3003F, 0.0F, 1.4F, 0.6005F, 0.0F, N), PartPose.offsetAndRotation(-15.164F, -12.9079F, -0.5F, -0.0398F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(92, 126).addBox(-0.7F, -0.3003F, 0.0F, 1.4F, 0.6005F, 0.0F, N), PartPose.offsetAndRotation(15.164F, -12.9079F, 10.7F, -0.0398F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(95, 126).addBox(-0.7F, -0.3003F, 0.0F, 1.4F, 0.6005F, 0.0F, N), PartPose.offsetAndRotation(-15.164F, -12.9079F, 10.7F, -0.0398F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(383, 121).addBox(-2.0519F, -0.3F, -0.3F, 4.1037F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(15.8519F, -21.2F, 2.0F, 0.0F, 0.0F, -0.7509F));
        trim_detail.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(393, 121).addBox(-2.0519F, -0.3F, -0.3F, 4.1037F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(15.8519F, -21.2F, 16.0F, 0.0F, 0.0F, -0.7509F));
        trim_detail.addOrReplaceChild("r485", CubeListBuilder.create()
            .texOffs(445, 123).addBox(-0.2887F, -0.5F, -0.6F, 0.5774F, 0.5F, 1.2F, D), PartPose.offsetAndRotation(16.8519F, -24.0F, 11.4F, -1.5708F, 0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r486", CubeListBuilder.create()
            .texOffs(445, 123).addBox(-0.2887F, -0.5F, -0.6F, 0.5774F, 0.5F, 1.2F, D), PartPose.offsetAndRotation(16.8519F, -24.0F, 11.4F, -1.5708F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r487", CubeListBuilder.create()
            .texOffs(445, 123).addBox(-0.2887F, -0.5F, -0.6F, 0.5774F, 0.5F, 1.2F, D), PartPose.offsetAndRotation(16.8519F, -24.0F, 11.4F, 1.5708F, 0.5236F, 3.1416F));
        trim_detail.addOrReplaceChild("r488", CubeListBuilder.create()
            .texOffs(445, 123).addBox(-0.2887F, -0.5F, -0.6F, 0.5774F, 0.5F, 1.2F, D), PartPose.offsetAndRotation(16.8519F, -24.0F, 11.4F, 1.5708F, -0.5236F, -3.1416F));
        trim_detail.addOrReplaceChild("r489", CubeListBuilder.create()
            .texOffs(445, 123).addBox(-0.2887F, -0.5F, -0.6F, 0.5774F, 0.5F, 1.2F, D), PartPose.offsetAndRotation(16.8519F, -24.0F, 11.4F, -1.5708F, -0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r490", CubeListBuilder.create()
            .texOffs(445, 123).addBox(-0.2887F, -0.5F, -0.6F, 0.5774F, 0.5F, 1.2F, D), PartPose.offsetAndRotation(16.8519F, -24.0F, 12.9F, -1.5708F, 0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r491", CubeListBuilder.create()
            .texOffs(445, 123).addBox(-0.2887F, -0.5F, -0.6F, 0.5774F, 0.5F, 1.2F, D), PartPose.offsetAndRotation(16.8519F, -24.0F, 12.9F, -1.5708F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r492", CubeListBuilder.create()
            .texOffs(445, 123).addBox(-0.2887F, -0.5F, -0.6F, 0.5774F, 0.5F, 1.2F, D), PartPose.offsetAndRotation(16.8519F, -24.0F, 12.9F, 1.5708F, 0.5236F, 3.1416F));
        trim_detail.addOrReplaceChild("r493", CubeListBuilder.create()
            .texOffs(445, 123).addBox(-0.2887F, -0.5F, -0.6F, 0.5774F, 0.5F, 1.2F, D), PartPose.offsetAndRotation(16.8519F, -24.0F, 12.9F, 1.5708F, -0.5236F, -3.1416F));
        trim_detail.addOrReplaceChild("r494", CubeListBuilder.create()
            .texOffs(445, 123).addBox(-0.2887F, -0.5F, -0.6F, 0.5774F, 0.5F, 1.2F, D), PartPose.offsetAndRotation(16.8519F, -24.0F, 12.9F, -1.5708F, -0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r495", CubeListBuilder.create()
            .texOffs(445, 123).addBox(-0.2887F, -0.5F, -0.6F, 0.5774F, 0.5F, 1.2F, D), PartPose.offsetAndRotation(16.8519F, -24.0F, 14.4F, -1.5708F, 0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r496", CubeListBuilder.create()
            .texOffs(445, 123).addBox(-0.2887F, -0.5F, -0.6F, 0.5774F, 0.5F, 1.2F, D), PartPose.offsetAndRotation(16.8519F, -24.0F, 14.4F, -1.5708F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r497", CubeListBuilder.create()
            .texOffs(445, 123).addBox(-0.2887F, -0.5F, -0.6F, 0.5774F, 0.5F, 1.2F, D), PartPose.offsetAndRotation(16.8519F, -24.0F, 14.4F, 1.5708F, 0.5236F, 3.1416F));
        trim_detail.addOrReplaceChild("r498", CubeListBuilder.create()
            .texOffs(445, 123).addBox(-0.2887F, -0.5F, -0.6F, 0.5774F, 0.5F, 1.2F, D), PartPose.offsetAndRotation(16.8519F, -24.0F, 14.4F, 1.5708F, -0.5236F, -3.1416F));
        trim_detail.addOrReplaceChild("r499", CubeListBuilder.create()
            .texOffs(445, 123).addBox(-0.2887F, -0.5F, -0.6F, 0.5774F, 0.5F, 1.2F, D), PartPose.offsetAndRotation(16.8519F, -24.0F, 14.4F, -1.5708F, -0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r500", CubeListBuilder.create()
            .texOffs(445, 123).addBox(-0.2887F, -0.5F, -0.6F, 0.5774F, 0.5F, 1.2F, D), PartPose.offsetAndRotation(16.8519F, -24.0F, 15.9F, -1.5708F, 0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r501", CubeListBuilder.create()
            .texOffs(445, 123).addBox(-0.2887F, -0.5F, -0.6F, 0.5774F, 0.5F, 1.2F, D), PartPose.offsetAndRotation(16.8519F, -24.0F, 15.9F, -1.5708F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r502", CubeListBuilder.create()
            .texOffs(445, 123).addBox(-0.2887F, -0.5F, -0.6F, 0.5774F, 0.5F, 1.2F, D), PartPose.offsetAndRotation(16.8519F, -24.0F, 15.9F, 1.5708F, 0.5236F, 3.1416F));
        trim_detail.addOrReplaceChild("r503", CubeListBuilder.create()
            .texOffs(445, 123).addBox(-0.2887F, -0.5F, -0.6F, 0.5774F, 0.5F, 1.2F, D), PartPose.offsetAndRotation(16.8519F, -24.0F, 15.9F, 1.5708F, -0.5236F, -3.1416F));
        trim_detail.addOrReplaceChild("r504", CubeListBuilder.create()
            .texOffs(445, 123).addBox(-0.2887F, -0.5F, -0.6F, 0.5774F, 0.5F, 1.2F, D), PartPose.offsetAndRotation(16.8519F, -24.0F, 15.9F, -1.5708F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r505", CubeListBuilder.create()
            .texOffs(445, 123).addBox(-0.2887F, -0.5F, -0.6F, 0.5774F, 0.5F, 1.2F, D), PartPose.offsetAndRotation(16.8519F, -24.0F, 15.9F, -1.5708F, -0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r506", CubeListBuilder.create()
            .texOffs(26, 113).addBox(-0.787F, -1.9F, -0.6F, 1.574F, 0.9F, 1.2F, NSDU), PartPose.offsetAndRotation(0.0F, -48.2F, -21.0F, 0.0F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r507", CubeListBuilder.create()
            .texOffs(26, 113).addBox(-0.787F, -1.9F, -0.6F, 1.574F, 0.9F, 1.2F, NSDU), PartPose.offsetAndRotation(0.0F, -48.2F, -21.0F, 0.0F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r508", CubeListBuilder.create()
            .texOffs(26, 113).addBox(-0.787F, -1.9F, -0.6F, 1.574F, 0.9F, 1.2F, NSDU), PartPose.offsetAndRotation(0.0F, -48.2F, -21.0F, 0.0F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r509", CubeListBuilder.create()
            .texOffs(26, 113).addBox(-0.787F, -1.9F, -0.6F, 1.574F, 0.9F, 1.2F, NSDU), PartPose.offsetAndRotation(0.0F, -48.2F, -21.0F, 0.0F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r510", CubeListBuilder.create()
            .texOffs(26, 113).addBox(-0.787F, -1.9F, -0.6F, 1.574F, 0.9F, 1.2F, NSDU), PartPose.offsetAndRotation(0.0F, -48.2F, -21.0F, 0.0F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r511", CubeListBuilder.create()
            .texOffs(26, 113).addBox(-0.787F, -1.9F, -0.6F, 1.574F, 0.9F, 1.2F, NSDU), PartPose.offsetAndRotation(0.0F, -48.2F, -21.0F, 0.0F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r512", CubeListBuilder.create()
            .texOffs(26, 113).addBox(-0.787F, -1.9F, -0.6F, 1.574F, 0.9F, 1.2F, NSDU), PartPose.offsetAndRotation(0.0F, -48.2F, -21.0F, 0.0F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r513", CubeListBuilder.create()
            .texOffs(26, 113).addBox(-0.787F, -1.9F, -0.6F, 1.574F, 0.9F, 1.2F, NSDU), PartPose.offsetAndRotation(0.0F, -48.2F, -21.0F, 0.0F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r514", CubeListBuilder.create()
            .texOffs(7, 113).addBox(-1.0F, -1.3F, -0.5385F, 2.0F, 1.3F, 1.077F, WED), PartPose.offsetAndRotation(0.0F, -48.2F, -19.8F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r515", CubeListBuilder.create()
            .texOffs(7, 113).addBox(-1.0F, -1.3F, -0.5385F, 2.0F, 1.3F, 1.077F, WED), PartPose.offsetAndRotation(0.0F, -48.2F, -19.8F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r516", CubeListBuilder.create()
            .texOffs(7, 113).addBox(-1.0F, -1.3F, -0.5385F, 2.0F, 1.3F, 1.077F, WED), PartPose.offsetAndRotation(0.0F, -48.2F, -19.8F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r517", CubeListBuilder.create()
            .texOffs(7, 113).addBox(-1.0F, -1.3F, -0.5385F, 2.0F, 1.3F, 1.077F, WED), PartPose.offsetAndRotation(0.0F, -48.2F, -19.8F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r518", CubeListBuilder.create()
            .texOffs(7, 113).addBox(-1.0F, -1.3F, -0.5385F, 2.0F, 1.3F, 1.077F, WED), PartPose.offsetAndRotation(0.0F, -48.2F, -19.8F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r519", CubeListBuilder.create()
            .texOffs(7, 113).addBox(-1.0F, -1.3F, -0.5385F, 2.0F, 1.3F, 1.077F, WED), PartPose.offsetAndRotation(0.0F, -48.2F, -19.8F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r520", CubeListBuilder.create()
            .texOffs(7, 113).addBox(-1.0F, -1.3F, -0.5385F, 2.0F, 1.3F, 1.077F, WED), PartPose.offsetAndRotation(0.0F, -48.2F, -19.8F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r521", CubeListBuilder.create()
            .texOffs(7, 113).addBox(-1.0F, -1.3F, -0.5385F, 2.0F, 1.3F, 1.077F, WED), PartPose.offsetAndRotation(0.0F, -48.2F, -19.8F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r522", CubeListBuilder.create()
            .texOffs(107, 109).addBox(-0.6592F, -2.46F, -1.0F, 1.3183F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -48.6F, 14.0F, -1.5708F, 0.2618F, 0.0F));
        trim_detail.addOrReplaceChild("r523", CubeListBuilder.create()
            .texOffs(107, 109).addBox(-0.6592F, -2.46F, -1.0F, 1.3183F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -48.6F, 14.0F, -1.5708F, 0.7854F, 0.0F));
        trim_detail.addOrReplaceChild("r524", CubeListBuilder.create()
            .texOffs(107, 109).addBox(-0.6592F, -2.46F, -1.0F, 1.3183F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -48.6F, 14.0F, -1.5708F, 1.309F, 0.0F));
        trim_detail.addOrReplaceChild("r525", CubeListBuilder.create()
            .texOffs(107, 109).addBox(-0.6592F, -2.46F, -1.0F, 1.3183F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -48.6F, 14.0F, 1.5708F, 1.309F, 3.1416F));
        trim_detail.addOrReplaceChild("r526", CubeListBuilder.create()
            .texOffs(107, 109).addBox(-0.6592F, -2.46F, -1.0F, 1.3183F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -48.6F, 14.0F, 1.5708F, 0.7854F, 3.1416F));
        trim_detail.addOrReplaceChild("r527", CubeListBuilder.create()
            .texOffs(107, 109).addBox(-0.6592F, -2.46F, -1.0F, 1.3183F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -48.6F, 14.0F, 1.5708F, 0.2618F, 3.1416F));
        trim_detail.addOrReplaceChild("r528", CubeListBuilder.create()
            .texOffs(107, 109).addBox(-0.6592F, -2.46F, -1.0F, 1.3183F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -48.6F, 14.0F, 1.5708F, -0.2618F, -3.1416F));
        trim_detail.addOrReplaceChild("r529", CubeListBuilder.create()
            .texOffs(107, 109).addBox(-0.6592F, -2.46F, -1.0F, 1.3183F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -48.6F, 14.0F, 1.5708F, -0.7854F, -3.1416F));
        trim_detail.addOrReplaceChild("r530", CubeListBuilder.create()
            .texOffs(107, 109).addBox(-0.6592F, -2.46F, -1.0F, 1.3183F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -48.6F, 14.0F, 1.5708F, -1.309F, -3.1416F));
        trim_detail.addOrReplaceChild("r531", CubeListBuilder.create()
            .texOffs(107, 109).addBox(-0.6592F, -2.46F, -1.0F, 1.3183F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -48.6F, 14.0F, -1.5708F, -1.309F, 0.0F));
        trim_detail.addOrReplaceChild("r532", CubeListBuilder.create()
            .texOffs(107, 109).addBox(-0.6592F, -2.46F, -1.0F, 1.3183F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -48.6F, 14.0F, -1.5708F, -0.7854F, 0.0F));
        trim_detail.addOrReplaceChild("r533", CubeListBuilder.create()
            .texOffs(107, 109).addBox(-0.6592F, -2.46F, -1.0F, 1.3183F, 1.2F, 2.0F, SD), PartPose.offsetAndRotation(0.0F, -48.6F, 14.0F, -1.5708F, -0.2618F, 0.0F));
        trim_detail.addOrReplaceChild("r534", CubeListBuilder.create()
            .texOffs(449, 123).addBox(-0.5F, -0.35F, -0.5F, 1.0F, 0.7F, 1.0F, NSWDU), PartPose.offsetAndRotation(-5.6365F, -60.35F, 15.7436F, 0.0F, 0.3F, 0.3491F));
        trim_detail.addOrReplaceChild("r535", CubeListBuilder.create()
            .texOffs(453, 123).addBox(-0.5F, -0.35F, -0.5F, 1.0F, 0.7F, 1.0F, NSWDU), PartPose.offsetAndRotation(-2.7548F, -60.85F, 19.2174F, 0.0F, 1.085F, 0.3491F));
        trim_detail.addOrReplaceChild("r536", CubeListBuilder.create()
            .texOffs(457, 123).addBox(-0.5F, -0.35F, -0.5F, 1.0F, 0.7F, 1.0F, NSWDU), PartPose.offsetAndRotation(1.7391F, -61.35F, 19.6379F, -3.1416F, 1.2716F, -2.7925F));
        trim_detail.addOrReplaceChild("r537", CubeListBuilder.create()
            .texOffs(461, 123).addBox(-0.5F, -0.35F, -0.5F, 1.0F, 0.7F, 1.0F, NSWD), PartPose.offsetAndRotation(5.2152F, -60.35F, 16.7589F, -3.1416F, 0.4866F, -2.7925F));
        trim_detail.addOrReplaceChild("r538", CubeListBuilder.create()
            .texOffs(465, 123).addBox(-0.5F, -0.35F, -0.5F, 1.0F, 0.7F, 1.0F, NSWD), PartPose.offsetAndRotation(5.6393F, -60.85F, 12.2654F, -3.1416F, -0.2984F, -2.7925F));
        trim_detail.addOrReplaceChild("r539", CubeListBuilder.create()
            .texOffs(469, 123).addBox(-0.5F, -0.35F, -0.5F, 1.0F, 0.7F, 1.0F, NSWDU), PartPose.offsetAndRotation(2.7631F, -61.35F, 8.787F, -3.1416F, -1.0834F, -2.7925F));
        trim_detail.addOrReplaceChild("r540", CubeListBuilder.create()
            .texOffs(473, 123).addBox(-0.5F, -0.35F, -0.5F, 1.0F, 0.7F, 1.0F, NSWDU), PartPose.offsetAndRotation(-1.7301F, -60.35F, 8.3594F, 0.0F, -1.2732F, 0.3491F));
        trim_detail.addOrReplaceChild("r541", CubeListBuilder.create()
            .texOffs(477, 123).addBox(-0.5F, -0.35F, -0.5F, 1.0F, 0.7F, 1.0F, NSWDU), PartPose.offsetAndRotation(-5.2108F, -60.85F, 11.2328F, 0.0F, -0.4882F, 0.3491F));
        trim_detail.addOrReplaceChild("r542", CubeListBuilder.create()
            .texOffs(38, 113).addBox(-1.0F, -1.2F, -0.4971F, 2.0F, 1.2F, 0.9941F, WD), PartPose.offsetAndRotation(0.0F, -67.0F, 14.0F, -1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r543", CubeListBuilder.create()
            .texOffs(38, 113).addBox(-1.0F, -1.2F, -0.4971F, 2.0F, 1.2F, 0.9941F, WD), PartPose.offsetAndRotation(0.0F, -67.0F, 14.0F, -0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r544", CubeListBuilder.create()
            .texOffs(38, 113).addBox(-1.0F, -1.2F, -0.4971F, 2.0F, 1.2F, 0.9941F, WD), PartPose.offsetAndRotation(0.0F, -67.0F, 14.0F, 0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r545", CubeListBuilder.create()
            .texOffs(38, 113).addBox(-1.0F, -1.2F, -0.4971F, 2.0F, 1.2F, 0.9941F, WD), PartPose.offsetAndRotation(0.0F, -67.0F, 14.0F, 1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r546", CubeListBuilder.create()
            .texOffs(38, 113).addBox(-1.0F, -1.2F, -0.4971F, 2.0F, 1.2F, 0.9941F, WD), PartPose.offsetAndRotation(0.0F, -67.0F, 14.0F, 1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r547", CubeListBuilder.create()
            .texOffs(38, 113).addBox(-1.0F, -1.2F, -0.4971F, 2.0F, 1.2F, 0.9941F, WD), PartPose.offsetAndRotation(0.0F, -67.0F, 14.0F, 2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r548", CubeListBuilder.create()
            .texOffs(38, 113).addBox(-1.0F, -1.2F, -0.4971F, 2.0F, 1.2F, 0.9941F, WD), PartPose.offsetAndRotation(0.0F, -67.0F, 14.0F, -2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r549", CubeListBuilder.create()
            .texOffs(38, 113).addBox(-1.0F, -1.2F, -0.4971F, 2.0F, 1.2F, 0.9941F, WD), PartPose.offsetAndRotation(0.0F, -67.0F, 14.0F, -1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r550", CubeListBuilder.create()
            .texOffs(25, 126).addBox(-0.9849F, -0.18F, -0.18F, 1.9698F, 0.36F, 0.36F, NSWDU), PartPose.offsetAndRotation(-0.4F, -68.7F, 14.0F, -1.5708F, 0.0F, 1.1526F));
        PartDefinition axle_front = trim.addOrReplaceChild("axle_front", CubeListBuilder.create()
            .texOffs(431, 89).addBox(-1.6F, -7.5F, -24.5F, 3.2F, 3.0F, 3.0F, NSWEU)
            .texOffs(119, 123).addBox(7.7F, -7.0F, -23.8F, 1.6F, 0.4F, 1.6F, NSWU)
            .texOffs(119, 123).addBox(-9.3F, -7.0F, -23.8F, 1.6F, 0.4F, 1.6F, NSEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_front.addOrReplaceChild("r551", CubeListBuilder.create()
            .texOffs(119, 123).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.5F, -7.7F, -23.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r552", CubeListBuilder.create()
            .texOffs(119, 123).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.5F, -8.6F, -23.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r553", CubeListBuilder.create()
            .texOffs(119, 123).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, D), PartPose.offsetAndRotation(8.5F, -9.5F, -23.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("r554", CubeListBuilder.create()
            .texOffs(119, 123).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -7.7F, -23.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r555", CubeListBuilder.create()
            .texOffs(119, 123).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -8.6F, -23.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r556", CubeListBuilder.create()
            .texOffs(119, 123).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, D), PartPose.offsetAndRotation(-8.5F, -9.5F, -23.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(232, 109).addBox(-10.0F, -6.6F, -23.6F, 20.0F, 1.2F, 1.2F, CubeDeformation.NONE), PartPose.ZERO);
        PartDefinition axle_rear = trim.addOrReplaceChild("axle_rear", CubeListBuilder.create()
            .texOffs(497, 89).addBox(-1.6F, -7.5F, 21.5F, 3.2F, 3.0F, 3.0F, CubeDeformation.NONE)
            .texOffs(119, 123).addBox(7.7F, -7.0F, 22.2F, 1.6F, 0.4F, 1.6F, NSWDU)
            .texOffs(119, 123).addBox(-9.3F, -7.0F, 22.2F, 1.6F, 0.4F, 1.6F, NSEDU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_rear.addOrReplaceChild("r557", CubeListBuilder.create()
            .texOffs(119, 123).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(8.5F, -7.7F, 23.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r558", CubeListBuilder.create()
            .texOffs(119, 123).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(8.5F, -8.6F, 23.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r559", CubeListBuilder.create()
            .texOffs(119, 123).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(8.5F, -9.5F, 23.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("r560", CubeListBuilder.create()
            .texOffs(119, 123).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-8.5F, -7.7F, 23.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r561", CubeListBuilder.create()
            .texOffs(119, 123).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-8.5F, -8.6F, 23.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r562", CubeListBuilder.create()
            .texOffs(119, 123).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-8.5F, -9.5F, 23.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(275, 109).addBox(-10.0F, -6.6F, 22.4F, 20.0F, 1.2F, 1.2F, CubeDeformation.NONE), PartPose.ZERO);
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(114, 109).addBox(1.4319F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(98, 126).addBox(1.5819F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(98, 126).addBox(1.5819F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(98, 126).addBox(1.5819F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(98, 126).addBox(1.5819F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(98, 126).addBox(1.5819F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offset(12.5F, 18.0F, -23.0F));
        wheel_fl.addOrReplaceChild("r563", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r564", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r565", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r566", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r567", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r568", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r569", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r570", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r571", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r572", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r573", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r574", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r575", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r576", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r577", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r578", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r579", CubeListBuilder.create()
            .texOffs(340, 64).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r580", CubeListBuilder.create()
            .texOffs(364, 64).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r581", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r582", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r583", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r584", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r585", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r586", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r587", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r588", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r589", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r590", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r591", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r592", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r593", CubeListBuilder.create()
            .texOffs(275, 76).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(1.6319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r594", CubeListBuilder.create()
            .texOffs(291, 76).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(0.5319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r595", CubeListBuilder.create()
            .texOffs(69, 113).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(1.9119F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-12.5F, 18.0F, -23.0F));
        wheel_fr.addOrReplaceChild("r596", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r597", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r598", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r599", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r600", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r601", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r602", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r603", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r604", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r605", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r606", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r607", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r608", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r609", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r610", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r611", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r612", CubeListBuilder.create()
            .texOffs(340, 64).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r613", CubeListBuilder.create()
            .texOffs(364, 64).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r614", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r615", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r616", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r617", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r618", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r619", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r620", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r621", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r622", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r623", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r624", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r625", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r626", CubeListBuilder.create()
            .texOffs(275, 76).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-1.6319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r627", CubeListBuilder.create()
            .texOffs(291, 76).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-0.5319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r628", CubeListBuilder.create()
            .texOffs(114, 109).addBox(1.4319F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(98, 126).addBox(1.5819F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(98, 126).addBox(1.5819F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(98, 126).addBox(1.5819F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(98, 126).addBox(1.5819F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(98, 126).addBox(1.5819F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r629", CubeListBuilder.create()
            .texOffs(69, 113).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(-1.9119F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(114, 109).addBox(1.4319F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(98, 126).addBox(1.5819F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(98, 126).addBox(1.5819F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(98, 126).addBox(1.5819F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(98, 126).addBox(1.5819F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(98, 126).addBox(1.5819F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offset(12.5F, 18.0F, 23.0F));
        wheel_rl.addOrReplaceChild("r630", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r631", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r632", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r633", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r634", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r635", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r636", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r637", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r638", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r639", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r640", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r641", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r642", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r643", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r644", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r645", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r646", CubeListBuilder.create()
            .texOffs(340, 64).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r647", CubeListBuilder.create()
            .texOffs(364, 64).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r648", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r649", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r650", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r651", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r652", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r653", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r654", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r655", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r656", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r657", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r658", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r659", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r660", CubeListBuilder.create()
            .texOffs(275, 76).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(1.6319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r661", CubeListBuilder.create()
            .texOffs(291, 76).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(0.5319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r662", CubeListBuilder.create()
            .texOffs(69, 113).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(1.9119F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-12.5F, 18.0F, 23.0F));
        wheel_rr.addOrReplaceChild("r663", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r664", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r665", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r666", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r667", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r668", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r669", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r670", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r671", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r672", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r673", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r674", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r675", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r676", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r677", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r678", CubeListBuilder.create()
            .texOffs(501, 95).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r679", CubeListBuilder.create()
            .texOffs(340, 64).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r680", CubeListBuilder.create()
            .texOffs(364, 64).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r681", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r682", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r683", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r684", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r685", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r686", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r687", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r688", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r689", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r690", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r691", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r692", CubeListBuilder.create()
            .texOffs(14, 113).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r693", CubeListBuilder.create()
            .texOffs(275, 76).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-1.6319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r694", CubeListBuilder.create()
            .texOffs(291, 76).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-0.5319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r695", CubeListBuilder.create()
            .texOffs(114, 109).addBox(1.4319F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(98, 126).addBox(1.5819F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(98, 126).addBox(1.5819F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(98, 126).addBox(1.5819F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(98, 126).addBox(1.5819F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(98, 126).addBox(1.5819F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r696", CubeListBuilder.create()
            .texOffs(69, 113).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(-1.9119F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(504, 108).addBox(8.6F, -15.2F, -36.6F, 3.6F, 3.6F, 0.0F, N)
            .texOffs(507, 112).addBox(11.3F, -8.4F, -39.0F, 1.8F, 1.6F, 0.6F, NWEDU)
            .texOffs(91, 109).addBox(-12.2F, -15.2F, -36.6F, 3.6F, 3.6F, 0.0F, N)
            .texOffs(44, 113).addBox(-13.1F, -8.4F, -39.0F, 1.8F, 1.6F, 0.6F, NWEDU)
            .texOffs(440, 74).addBox(-14.7F, -19.4F, 35.8F, 1.7F, 8.0F, 0.7F, CubeDeformation.NONE)
            .texOffs(264, 76).addBox(13.0F, -19.4F, 35.8F, 1.7F, 8.0F, 0.7F, CubeDeformation.NONE)
            .texOffs(383, 112).addBox(-9.6F, -23.1F, -26.25F, 5.2F, 2.4F, 0.4F, SWE)
            .texOffs(50, 109).addBox(-2.3F, -22.7F, -26.6F, 4.6F, 2.9F, 0.5F, NSWED), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(320, 123).addBox(11.5F, -44.2F, -27.8F, 1.8F, 1.05F, 0.8F, CubeDeformation.NONE)
            .texOffs(326, 123).addBox(-13.3F, -44.2F, -27.8F, 1.8F, 1.05F, 0.8F, CubeDeformation.NONE)
            .texOffs(81, 113).addBox(-14.45F, -19.08F, 36.3F, 1.2F, 2.4F, 0.3F, SE)
            .texOffs(84, 113).addBox(13.25F, -19.08F, 36.3F, 1.2F, 2.4F, 0.3F, SE)
            .texOffs(87, 113).addBox(-14.45F, -13.8F, 36.3F, 1.2F, 2.08F, 0.3F, SE)
            .texOffs(90, 113).addBox(13.25F, -13.8F, 36.3F, 1.2F, 2.08F, 0.3F, SE)
            .texOffs(332, 123).addBox(2.1F, -42.6F, 35.5F, 1.8F, 1.05F, 0.8F, CubeDeformation.NONE)
            .texOffs(338, 123).addBox(-0.9F, -42.6F, 35.5F, 1.8F, 1.05F, 0.8F, CubeDeformation.NONE)
            .texOffs(344, 123).addBox(-3.9F, -42.6F, 35.5F, 1.8F, 1.05F, 0.8F, CubeDeformation.NONE)
            .texOffs(350, 123).addBox(11.7F, -42.6F, 35.5F, 1.8F, 1.05F, 0.8F, CubeDeformation.NONE)
            .texOffs(356, 123).addBox(-13.5F, -42.6F, 35.5F, 1.8F, 1.05F, 0.8F, CubeDeformation.NONE), PartPose.ZERO);
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(415, 112).addBox(8.77F, -10.93F, -36.83F, 3.26F, 1.66F, 1.16F, CubeDeformation.NONE)
            .texOffs(124, 109).addBox(13.12F, -19.21F, 36.17F, 1.46F, 2.66F, 0.56F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(424, 112).addBox(-12.03F, -10.93F, -36.83F, 3.26F, 1.66F, 1.16F, CubeDeformation.NONE)
            .texOffs(119, 109).addBox(-14.58F, -19.21F, 36.17F, 1.46F, 2.66F, 0.56F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }
}
