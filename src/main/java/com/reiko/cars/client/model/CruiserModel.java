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
 * Cruiser: the same model as {@code blockbench/cruiser.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/cruiser.png}, by {@code tools/models/build.py cruiser}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class CruiserModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> DU = EnumSet.of(Direction.DOWN, Direction.UP);
    private static final Set<Direction> E = EnumSet.of(Direction.EAST);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> NDU = EnumSet.of(Direction.NORTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NS = EnumSet.of(Direction.NORTH, Direction.SOUTH);
    private static final Set<Direction> NSD = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.DOWN);
    private static final Set<Direction> NSDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSEDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSEU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.UP);
    private static final Set<Direction> NSU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.UP);
    private static final Set<Direction> NSWDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSWE = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> NSWED = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NSWEU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> NSWU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SU = EnumSet.of(Direction.SOUTH, Direction.UP);
    private static final Set<Direction> SWDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);

    private CruiserModel() {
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
        fork2(root);
        wheelRl(root);
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(40, 91).addBox(-1.6707F, -0.7326F, 0.0F, 3.45F, 1.8088F, 0.0F, N), PartPose.offsetAndRotation(-2.4F, -13.65F, -7.6F, 2.7829F, -0.8767F, 3.0438F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(47, 91).addBox(-1.7793F, -0.7326F, 0.0F, 3.45F, 1.8088F, 0.0F, N), PartPose.offsetAndRotation(2.4F, -13.65F, -7.6F, 2.7829F, 0.8767F, -3.0438F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(108, 49).addBox(-1.6974F, -0.8992F, 0.0F, 3.3197F, 2.1898F, 0.0F, N), PartPose.offsetAndRotation(-2.7F, -15.2F, -7.6F, 0.14F, 0.8653F, 0.2937F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(115, 49).addBox(-1.6223F, -0.8992F, 0.0F, 3.3197F, 2.1898F, 0.0F, N), PartPose.offsetAndRotation(2.7F, -15.2F, -7.6F, 0.14F, -0.8653F, -0.2937F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(90, 89).addBox(-1.8326F, -1.1424F, 0.0F, 3.5333F, 1.8816F, 0.0F, N), PartPose.offsetAndRotation(-2.05F, -16.65F, -7.6F, -0.3859F, 0.8548F, 0.2915F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(98, 89).addBox(-1.7006F, -1.1424F, 0.0F, 3.5333F, 1.8816F, 0.0F, N), PartPose.offsetAndRotation(2.05F, -16.65F, -7.6F, -0.3859F, -0.8548F, -0.2915F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(0, 50).addBox(-1.8007F, -1.3555F, 0.0F, 3.3175F, 2.0643F, 0.0F, N), PartPose.offsetAndRotation(-0.75F, -17.35F, -7.6F, -0.5685F, 0.9251F, 0.6988F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(7, 52).addBox(-1.5169F, -1.3555F, 0.0F, 3.3175F, 2.0643F, 0.0F, N), PartPose.offsetAndRotation(0.75F, -17.35F, -7.6F, -0.5685F, -0.9251F, -0.6988F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(54, 91).addBox(-1.6092F, -0.9569F, 0.0F, 3.22F, 1.9412F, 0.0F, N), PartPose.offsetAndRotation(-3.425F, -13.3F, -4.8F, -0.0081F, 1.4715F, -0.5889F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(61, 91).addBox(-1.6108F, -0.9569F, 0.0F, 3.22F, 1.9412F, 0.0F, N), PartPose.offsetAndRotation(3.425F, -13.3F, -4.8F, -0.0081F, -1.4715F, 0.5889F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(14, 52).addBox(-1.6899F, -1.1096F, 0.0F, 3.3759F, 2.2138F, 0.0F, N), PartPose.offsetAndRotation(-3.825F, -15.2F, -4.8F, -0.7971F, 1.4699F, -0.6865F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(21, 52).addBox(-1.686F, -1.1096F, 0.0F, 3.3759F, 2.2138F, 0.0F, N), PartPose.offsetAndRotation(3.825F, -15.2F, -4.8F, -0.7971F, -1.4699F, 0.6865F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(28, 52).addBox(-1.6949F, -1.0397F, 0.0F, 3.387F, 2.0436F, 0.0F, N), PartPose.offsetAndRotation(-2.975F, -17.0F, -4.8F, -1.7108F, 1.4818F, -0.9073F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(35, 52).addBox(-1.6921F, -1.0397F, 0.0F, 3.387F, 2.0436F, 0.0F, N), PartPose.offsetAndRotation(2.975F, -17.0F, -4.8F, -1.7108F, -1.4818F, 0.9073F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(42, 52).addBox(-1.6514F, -1.1909F, 0.0F, 3.3013F, 2.3325F, 0.0F, N), PartPose.offsetAndRotation(-1.125F, -17.9F, -4.8F, -2.5258F, 1.4988F, -1.1297F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(49, 52).addBox(-1.6499F, -1.1909F, 0.0F, 3.3013F, 2.3325F, 0.0F, N), PartPose.offsetAndRotation(1.125F, -17.9F, -4.8F, -2.5258F, -1.4988F, 1.1297F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(33, 85).addBox(-2.4124F, -0.7634F, 0.0F, 4.7316F, 1.8444F, 0.0F, N), PartPose.offsetAndRotation(-2.875F, -13.05F, -1.2F, -0.9475F, -1.1797F, 0.3531F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(43, 85).addBox(-2.3192F, -0.7634F, 0.0F, 4.7316F, 1.8444F, 0.0F, N), PartPose.offsetAndRotation(2.875F, -13.05F, -1.2F, -0.9475F, 1.1797F, -0.3531F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(0, 47).addBox(-2.3655F, -0.8183F, 0.0F, 4.892F, 2.1122F, 0.0F, N), PartPose.offsetAndRotation(-3.225F, -14.55F, -1.2F, -2.4893F, 1.0861F, -2.2835F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(10, 49).addBox(-2.5265F, -0.8183F, 0.0F, 4.892F, 2.1122F, 0.0F, N), PartPose.offsetAndRotation(3.225F, -14.55F, -1.2F, -2.4893F, -1.0861F, 2.2835F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(20, 49).addBox(-2.3726F, -0.8208F, 0.0F, 4.8381F, 2.0173F, 0.0F, N), PartPose.offsetAndRotation(-2.475F, -15.95F, -1.2F, -2.8448F, 1.0455F, -1.9526F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(30, 49).addBox(-2.4655F, -0.8208F, 0.0F, 4.8381F, 2.0173F, 0.0F, N), PartPose.offsetAndRotation(2.475F, -15.95F, -1.2F, -2.8448F, -1.0455F, 1.9526F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(40, 49).addBox(-2.3948F, -1.3895F, 0.0F, 4.8292F, 2.3204F, 0.0F, N), PartPose.offsetAndRotation(-0.925F, -16.65F, -1.2F, 2.9473F, 1.0298F, -1.9572F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(50, 49).addBox(-2.4344F, -1.3895F, 0.0F, 4.8292F, 2.3204F, 0.0F, N), PartPose.offsetAndRotation(0.925F, -16.65F, -1.2F, 2.9473F, -1.0298F, 1.9572F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(33, 21).addBox(-1.091F, -2.7F, -7.3F, 2.182F, 5.4F, 0.6F, NSWDU), PartPose.offsetAndRotation(0.0F, -6.0F, 13.0F, 0.0F, -0.7069F, -1.5708F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(39, 21).addBox(-1.091F, -2.7F, -7.3F, 2.182F, 5.4F, 0.6F, NSWDU), PartPose.offsetAndRotation(0.0F, -6.0F, 13.0F, 0.0F, -1.0036F, -1.5708F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(45, 21).addBox(-1.091F, -2.7F, -7.3F, 2.182F, 5.4F, 0.6F, NSWDU), PartPose.offsetAndRotation(0.0F, -6.0F, 13.0F, 0.0F, -1.3003F, -1.5708F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(51, 21).addBox(-1.091F, -2.7F, -7.3F, 2.182F, 5.4F, 0.6F, NSWDU), PartPose.offsetAndRotation(0.0F, -6.0F, 13.0F, -3.1416F, -1.5446F, 1.5708F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(0, 26).addBox(-1.091F, -2.7F, -7.3F, 2.182F, 5.4F, 0.6F, NSWDU), PartPose.offsetAndRotation(0.0F, -6.0F, 13.0F, -3.1416F, -1.2479F, 1.5708F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(6, 26).addBox(-1.091F, -2.7F, -7.3F, 2.182F, 5.4F, 0.6F, NSWDU), PartPose.offsetAndRotation(0.0F, -6.0F, 13.0F, -3.1416F, -0.9512F, 1.5708F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(12, 26).addBox(-1.091F, -2.7F, -7.3F, 2.182F, 5.4F, 0.6F, NSWDU), PartPose.offsetAndRotation(0.0F, -6.0F, 13.0F, -3.1416F, -0.6545F, 1.5708F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(18, 26).addBox(-1.091F, -2.7F, -7.3F, 2.182F, 5.4F, 0.6F, NSWDU), PartPose.offsetAndRotation(0.0F, -6.0F, 13.0F, -3.1416F, -0.3578F, 1.5708F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(57, 26).addBox(-1.091F, -2.7F, -7.3F, 2.182F, 5.4F, 0.6F, NSDU), PartPose.offsetAndRotation(0.0F, -6.0F, 13.0F, -3.1416F, -0.0611F, 1.5708F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(63, 26).addBox(-1.091F, -2.7F, -7.3F, 2.182F, 5.4F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -6.0F, 13.0F, -3.1416F, 0.2356F, 1.5708F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(69, 26).addBox(-2.8F, -2.0F, 0.0F, 5.8F, 4.0F, 0.06F, NS), PartPose.offsetAndRotation(3.3F, -9.2F, 2.0F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(81, 26).addBox(-3.0F, -2.0F, 0.0F, 5.8F, 4.0F, 0.06F, NS), PartPose.offsetAndRotation(-3.3F, -9.2F, 2.0F, 0.0F, 1.5708F, 0.0F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(112, 101).addBox(-1.8F, -14.4F, -8.8F, 3.6F, 1.0F, 0.0F, N)
            .texOffs(106, 89).addBox(-1.8F, -15.8F, -8.8F, 3.6F, 1.4F, 0.0F, N)
            .texOffs(80, 102).addBox(-1.6F, -16.6F, -8.8F, 3.2F, 0.8F, 0.0F, N)
            .texOffs(45, 103).addBox(-0.8F, -16.8F, -8.8F, 1.6F, 0.2F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(68, 93).addBox(-1.262F, -0.4286F, 0.0F, 2.6685F, 1.1149F, 0.0F, N), PartPose.offsetAndRotation(-1.9F, -13.55F, 1.7F, -2.6899F, 0.8337F, -2.3429F));
        body_detail.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(74, 93).addBox(-1.4065F, -0.4286F, 0.0F, 2.6685F, 1.1149F, 0.0F, N), PartPose.offsetAndRotation(1.9F, -13.55F, 1.7F, -2.6899F, -0.8337F, 2.3429F));
        body_detail.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(80, 93).addBox(-1.2491F, -0.7981F, 0.0F, 2.5224F, 1.2769F, 0.0F, N), PartPose.offsetAndRotation(-1.425F, -14.3F, 1.7F, 3.0609F, 0.8148F, -2.3562F));
        body_detail.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(86, 93).addBox(-1.2733F, -0.7981F, 0.0F, 2.5224F, 1.2769F, 0.0F, N), PartPose.offsetAndRotation(1.425F, -14.3F, 1.7F, 3.0609F, -0.8148F, 2.3562F));
        body_detail.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(92, 93).addBox(-1.2869F, -0.8684F, 0.0F, 2.6396F, 1.3895F, 0.0F, N), PartPose.offsetAndRotation(-0.525F, -14.675F, 1.7F, 2.9451F, 0.8005F, -1.9832F));
        body_detail.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(98, 93).addBox(-1.3527F, -0.8684F, 0.0F, 2.6396F, 1.3895F, 0.0F, N), PartPose.offsetAndRotation(0.525F, -14.675F, 1.7F, 2.9451F, -0.8005F, 1.9832F));
        body_detail.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(0, 103).addBox(-1.2F, -0.2F, 0.0F, 2.4F, 0.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -13.6F, 2.6F, -3.1416F, 0.0F, -3.1416F));
        body_detail.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(53, 103).addBox(-0.7F, -0.0667F, 0.0F, 1.4F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -13.8333F, 2.6F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(0, 94).addBox(-1.0312F, -6.9F, -0.2F, 2.0624F, 1.3F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.55F, -6.0F, 13.0F, 1.5708F, -0.7069F, -1.5708F));
        body_detail.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(5, 94).addBox(-1.0312F, -6.9F, -0.2F, 2.0624F, 1.3F, 0.4F, NSDU), PartPose.offsetAndRotation(2.55F, -6.0F, 13.0F, 1.5708F, -1.0036F, -1.5708F));
        body_detail.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(10, 95).addBox(-1.0312F, -6.9F, -0.2F, 2.0624F, 1.3F, 0.4F, NSDU), PartPose.offsetAndRotation(2.55F, -6.0F, 13.0F, 1.5708F, -1.3003F, -1.5708F));
        body_detail.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(15, 95).addBox(-1.0312F, -6.9F, -0.2F, 2.0624F, 1.3F, 0.4F, NSDU), PartPose.offsetAndRotation(2.55F, -6.0F, 13.0F, -1.5708F, -1.5446F, 1.5708F));
        body_detail.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(20, 95).addBox(-1.0312F, -6.9F, -0.2F, 2.0624F, 1.3F, 0.4F, NSDU), PartPose.offsetAndRotation(2.55F, -6.0F, 13.0F, -1.5708F, -1.2479F, 1.5708F));
        body_detail.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(25, 95).addBox(-1.0312F, -6.9F, -0.2F, 2.0624F, 1.3F, 0.4F, NSDU), PartPose.offsetAndRotation(2.55F, -6.0F, 13.0F, -1.5708F, -0.9512F, 1.5708F));
        body_detail.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(30, 95).addBox(-1.0312F, -6.9F, -0.2F, 2.0624F, 1.3F, 0.4F, NSDU), PartPose.offsetAndRotation(2.55F, -6.0F, 13.0F, -1.5708F, -0.6545F, 1.5708F));
        body_detail.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(35, 95).addBox(-1.0312F, -6.9F, -0.2F, 2.0624F, 1.3F, 0.4F, NSDU), PartPose.offsetAndRotation(2.55F, -6.0F, 13.0F, -1.5708F, -0.3578F, 1.5708F));
        body_detail.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(40, 95).addBox(-1.0312F, -6.9F, -0.2F, 2.0624F, 1.3F, 0.4F, NSDU), PartPose.offsetAndRotation(2.55F, -6.0F, 13.0F, -1.5708F, -0.0611F, 1.5708F));
        body_detail.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(45, 95).addBox(-1.0312F, -6.9F, -0.2F, 2.0624F, 1.3F, 0.4F, NSEDU), PartPose.offsetAndRotation(2.55F, -6.0F, 13.0F, -1.5708F, 0.2356F, 1.5708F));
        body_detail.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(50, 95).addBox(-1.0312F, -6.9F, -0.2F, 2.0624F, 1.3F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.55F, -6.0F, 13.0F, 1.5708F, -0.7069F, -1.5708F));
        body_detail.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(55, 95).addBox(-1.0312F, -6.9F, -0.2F, 2.0624F, 1.3F, 0.4F, NSU), PartPose.offsetAndRotation(-2.55F, -6.0F, 13.0F, 1.5708F, -1.0036F, -1.5708F));
        body_detail.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(60, 95).addBox(-1.0312F, -6.9F, -0.2F, 2.0624F, 1.3F, 0.4F, NSU), PartPose.offsetAndRotation(-2.55F, -6.0F, 13.0F, 1.5708F, -1.3003F, -1.5708F));
        body_detail.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(65, 95).addBox(-1.0312F, -6.9F, -0.2F, 2.0624F, 1.3F, 0.4F, NSU), PartPose.offsetAndRotation(-2.55F, -6.0F, 13.0F, -1.5708F, -1.5446F, 1.5708F));
        body_detail.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(70, 95).addBox(-1.0312F, -6.9F, -0.2F, 2.0624F, 1.3F, 0.4F, NSU), PartPose.offsetAndRotation(-2.55F, -6.0F, 13.0F, -1.5708F, -1.2479F, 1.5708F));
        body_detail.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(75, 95).addBox(-1.0312F, -6.9F, -0.2F, 2.0624F, 1.3F, 0.4F, NSU), PartPose.offsetAndRotation(-2.55F, -6.0F, 13.0F, -1.5708F, -0.9512F, 1.5708F));
        body_detail.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(80, 95).addBox(-1.0312F, -6.9F, -0.2F, 2.0624F, 1.3F, 0.4F, NSU), PartPose.offsetAndRotation(-2.55F, -6.0F, 13.0F, -1.5708F, -0.6545F, 1.5708F));
        body_detail.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(85, 95).addBox(-1.0312F, -6.9F, -0.2F, 2.0624F, 1.3F, 0.4F, NSU), PartPose.offsetAndRotation(-2.55F, -6.0F, 13.0F, -1.5708F, -0.3578F, 1.5708F));
        body_detail.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(90, 95).addBox(-1.0312F, -6.9F, -0.2F, 2.0624F, 1.3F, 0.4F, NSU), PartPose.offsetAndRotation(-2.55F, -6.0F, 13.0F, -1.5708F, -0.0611F, 1.5708F));
        body_detail.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(95, 95).addBox(-1.0312F, -6.9F, -0.2F, 2.0624F, 1.3F, 0.4F, NSEU), PartPose.offsetAndRotation(-2.55F, -6.0F, 13.0F, -1.5708F, 0.2356F, 1.5708F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(24, 97).addBox(-5.6F, -7.4F, 7.6F, 2.0F, 2.0F, 0.0F, N)
            .texOffs(32, 97).addBox(-5.6F, -5.0F, 7.6F, 2.0F, 2.0F, 0.0F, N)
            .texOffs(33, 27).addBox(-1.0F, -6.4F, -8.4F, 2.0F, 3.4F, 1.4F, NWEDU)
            .texOffs(69, 31).addBox(-1.6F, -12.9F, 19.2F, 3.2F, 2.1F, 1.2F, CubeDeformation.NONE)
            .texOffs(93, 26).addBox(-2.4F, -10.5F, 20.2F, 4.8F, 3.8F, 0.3F, CubeDeformation.NONE)
            .texOffs(78, 31).addBox(-2.0F, -10.1F, 20.3F, 4.0F, 3.0F, 0.4F, SWEDU)
            .texOffs(53, 85).addBox(-2.4F, -19.4F, -13.6F, 4.8F, 1.8F, 0.0F, N)
            .texOffs(108, 55).addBox(3.15F, -16.25F, -13.0F, 2.5F, 2.5F, 0.0F, N)
            .texOffs(45, 58).addBox(-5.65F, -16.25F, -13.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(26, 21).addBox(-1.1F, -2.5F, -0.5F, 2.2F, 5.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -18.2F, -4.1F, -1.6581F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(125, 95).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-2.0F, -17.2F, -3.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(84, 97).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-2.0F, -18.4F, -3.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(96, 91).addBox(-1.6044F, -0.7423F, 0.0F, 3.1746F, 1.5809F, 0.0F, N), PartPose.offsetAndRotation(2.8596F, -15.0844F, -7.5511F, -0.2203F, -0.8566F, 0.1802F));
        trim.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(103, 91).addBox(-1.5703F, -0.7423F, 0.0F, 3.1746F, 1.5809F, 0.0F, N), PartPose.offsetAndRotation(-2.8596F, -15.0844F, -7.5511F, -0.2203F, 0.8566F, -0.1802F));
        trim.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(104, 93).addBox(-1.4F, -1.0F, 0.0F, 2.8F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(3.42F, -9.2F, 2.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(12, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(3.3F, -7.56F, 11.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(12, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(3.3F, -7.96F, 11.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(12, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(3.3F, -8.43F, 10.55F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(12, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(3.3F, -8.83F, 10.55F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(12, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(3.3F, -9.3F, 10.1F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(12, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(3.3F, -9.7F, 10.1F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(12, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(3.3F, -10.17F, 9.65F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(12, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(3.3F, -10.57F, 9.65F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(12, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(3.3F, -11.04F, 9.2F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(12, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(3.3F, -11.44F, 9.2F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(108, 20).addBox(-1.8F, -2.6F, -0.35F, 3.6F, 5.2F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.8F, -4.35F, -6.8F, -1.6755F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(81, 0).addBox(8.4F, -12.2F, -7.4F, 7.6F, 5.6F, 3.6F, NSWEU)
            .texOffs(104, 0).addBox(8.4F, -12.2F, 3.8F, 7.6F, 5.6F, 3.6F, NSWEU)
            .texOffs(27, 0).addBox(-7.2F, -9.0F, -2.8F, 9.8F, 6.0F, 5.6F, CubeDeformation.NONE)
            .texOffs(0, 14).addBox(-7.0F, -8.0F, -4.0F, 10.2F, 4.4F, 1.4F, CubeDeformation.NONE)
            .texOffs(73, 83).addBox(0.8F, -7.2F, 5.2F, 5.8F, 1.6F, 0.3F, CubeDeformation.NONE)
            .texOffs(0, 44).addBox(3.4F, -6.8F, -4.2F, 9.0F, 1.6F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(100, 10).addBox(3.7F, -16.3F, -12.8F, 4.0F, 8.2F, 1.8F, CubeDeformation.NONE)
            .texOffs(112, 10).addBox(-7.7F, -16.3F, -12.8F, 4.0F, 8.2F, 1.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(110, 93).addBox(-1.4F, -1.0F, 0.0F, 2.8F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-3.42F, -9.2F, 2.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(12, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-3.3F, -7.56F, 11.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(12, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-3.3F, -7.96F, 11.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(12, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-3.3F, -8.43F, 10.55F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(12, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-3.3F, -8.83F, 10.55F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(12, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-3.3F, -9.3F, 10.1F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(12, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-3.3F, -9.7F, 10.1F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(12, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-3.3F, -10.17F, 9.65F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(12, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-3.3F, -10.57F, 9.65F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(12, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-3.3F, -11.04F, 9.2F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(12, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-3.3F, -11.44F, 9.2F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(117, 20).addBox(-1.8F, -2.6F, -0.35F, 3.6F, 5.2F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.8F, -4.35F, -6.8F, -1.6755F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(14, 20).addBox(-2.3F, -2.2F, -0.5F, 4.6F, 4.4F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -18.6F, 12.4F, -0.1309F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(60, 49).addBox(-2.6386F, -1.9112F, 0.0F, 4.6009F, 2.8886F, 0.0F, N), PartPose.offsetAndRotation(-1.225F, -12.275F, 0.5F, -1.8777F, 0.9003F, -0.223F));
        trim.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(70, 49).addBox(-1.9623F, -1.9112F, 0.0F, 4.6009F, 2.8886F, 0.0F, N), PartPose.offsetAndRotation(1.225F, -12.275F, 0.5F, -1.8777F, -0.9003F, 0.223F));
        trim.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(87, 31).addBox(-1.8089F, -1.7647F, 0.0F, 3.6011F, 3.4425F, 0.0F, N), PartPose.offsetAndRotation(-1.75F, -12.75F, 3.5F, -1.107F, 0.0222F, 0.0111F));
        trim.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(95, 31).addBox(-1.7922F, -1.7647F, 0.0F, 3.6011F, 3.4425F, 0.0F, N), PartPose.offsetAndRotation(1.75F, -12.75F, 3.5F, -1.107F, -0.0222F, -0.0111F));
        trim.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(81, 46).addBox(-2.7855F, -0.978F, 0.0F, 5.5628F, 2.1049F, 0.0F, N), PartPose.offsetAndRotation(-0.975F, -14.1F, 8.9F, -0.5504F, -1.4448F, -1.119F));
        trim.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(93, 46).addBox(-2.7773F, -0.978F, 0.0F, 5.5628F, 2.1049F, 0.0F, N), PartPose.offsetAndRotation(0.975F, -14.1F, 8.9F, -0.5504F, 1.4448F, 1.119F));
        trim.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(86, 20).addBox(-2.75F, -2.75F, 0.0F, 5.5F, 5.5F, 0.0F, N), PartPose.offsetAndRotation(-3.9F, -6.0F, -2.2F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(15, 32).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-4.1F, -6.0F, -2.2F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(22, 32).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(4.2F, -5.8F, -4.6F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(103, 31).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(4.2F, -5.8F, 0.8F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(27, 12).addBox(-2.3F, -13.0F, -4.9F, 4.6F, 4.6F, 3.8F, NSWE), PartPose.offsetAndRotation(0.0F, -1.9464F, 3.1572F, 0.4189F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(0, 20).addBox(-2.6F, 0.9F, -14.6F, 5.2F, 4.2F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -1.9464F, 3.1572F, -1.1519F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(44, 12).addBox(-2.3F, -13.0F, -2.9F, 4.6F, 4.6F, 3.8F, NSWE), PartPose.offsetAndRotation(0.0F, -0.3195F, -3.503F, -0.4189F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(61, 20).addBox(-2.6F, -1.1F, -14.6F, 5.2F, 4.2F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -0.3195F, -3.503F, -1.9897F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(18, 36).addBox(-0.5359F, -2.0F, -0.9F, 1.0718F, 2.0F, 1.8F, D), PartPose.offsetAndRotation(-3.5F, -10.8F, -2.0F, -1.5708F, -1.309F, 1.5708F));
        trim.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(24, 36).addBox(-0.5359F, -2.0F, -0.9F, 1.0718F, 2.0F, 1.8F, D), PartPose.offsetAndRotation(-3.5F, -10.8F, -2.0F, -1.5708F, -0.7854F, 1.5708F));
        trim.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(30, 36).addBox(-0.5359F, -2.0F, -0.9F, 1.0718F, 2.0F, 1.8F, D), PartPose.offsetAndRotation(-3.5F, -10.8F, -2.0F, -1.5708F, -0.2618F, 1.5708F));
        trim.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(36, 36).addBox(-0.5359F, -2.0F, -0.9F, 1.0718F, 2.0F, 1.8F, D), PartPose.offsetAndRotation(-3.5F, -10.8F, -2.0F, -1.5708F, 0.2618F, 1.5708F));
        trim.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(42, 36).addBox(-0.5359F, -2.0F, -0.9F, 1.0718F, 2.0F, 1.8F, D), PartPose.offsetAndRotation(-3.5F, -10.8F, -2.0F, -1.5708F, 0.7854F, 1.5708F));
        trim.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(48, 36).addBox(-0.5359F, -2.0F, -0.9F, 1.0718F, 2.0F, 1.8F, D), PartPose.offsetAndRotation(-3.5F, -10.8F, -2.0F, -1.5708F, 1.309F, 1.5708F));
        trim.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(54, 36).addBox(-0.5359F, -2.0F, -0.9F, 1.0718F, 2.0F, 1.8F, D), PartPose.offsetAndRotation(-3.5F, -10.8F, -2.0F, 1.5708F, 1.309F, -1.5708F));
        trim.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(60, 39).addBox(-0.5359F, -2.0F, -0.9F, 1.0718F, 2.0F, 1.8F, D), PartPose.offsetAndRotation(-3.5F, -10.8F, -2.0F, 1.5708F, 0.7854F, -1.5708F));
        trim.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(66, 39).addBox(-0.5359F, -2.0F, -0.9F, 1.0718F, 2.0F, 1.8F, D), PartPose.offsetAndRotation(-3.5F, -10.8F, -2.0F, 1.5708F, 0.2618F, -1.5708F));
        trim.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(72, 39).addBox(-0.5359F, -2.0F, -0.9F, 1.0718F, 2.0F, 1.8F, D), PartPose.offsetAndRotation(-3.5F, -10.8F, -2.0F, 1.5708F, -0.2618F, -1.5708F));
        trim.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(78, 39).addBox(-0.5359F, -2.0F, -0.9F, 1.0718F, 2.0F, 1.8F, D), PartPose.offsetAndRotation(-3.5F, -10.8F, -2.0F, 1.5708F, -0.7854F, -1.5708F));
        trim.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(84, 39).addBox(-0.5359F, -2.0F, -0.9F, 1.0718F, 2.0F, 1.8F, D), PartPose.offsetAndRotation(-3.5F, -10.8F, -2.0F, 1.5708F, -1.309F, -1.5708F));
        trim.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(104, 26).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(-2.6F, -10.8F, -2.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(113, 26).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(-4.4F, -10.8F, -2.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(36, 32).addBox(-1.6F, -1.6F, 0.0F, 3.2F, 3.2F, 0.0F, N), PartPose.offsetAndRotation(-4.45F, -10.8F, -2.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(28, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-4.6F, -6.4F, 19.4F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(36, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-4.6F, -4.0F, 19.4F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(27, 89).addBox(-2.0325F, -0.6965F, 0.0F, 4.1049F, 1.791F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, -18.5F, -11.7F, -2.8353F, 1.2495F, -2.8198F));
        trim.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(36, 89).addBox(-2.0724F, -0.6965F, 0.0F, 4.1049F, 1.791F, 0.0F, N), PartPose.offsetAndRotation(1.8F, -18.5F, -11.7F, -2.8353F, -1.2495F, 2.8198F));
        trim.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(45, 89).addBox(-2.0423F, -0.5763F, 0.0F, 4.163F, 1.5917F, 0.0F, N), PartPose.offsetAndRotation(-1.5F, -19.7F, -11.7F, -2.7147F, 1.2154F, -2.1495F));
        trim.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(54, 89).addBox(-2.1208F, -0.5763F, 0.0F, 4.163F, 1.5917F, 0.0F, N), PartPose.offsetAndRotation(1.5F, -19.7F, -11.7F, -2.7147F, -1.2154F, 2.1495F));
        trim.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(63, 89).addBox(-2.0568F, -1.0234F, 0.0F, 4.1629F, 1.6375F, 0.0F, N), PartPose.offsetAndRotation(-0.6F, -20.35F, -11.7F, 2.8193F, 1.2081F, -2.1588F));
        trim.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(72, 89).addBox(-2.1061F, -1.0234F, 0.0F, 4.1629F, 1.6375F, 0.0F, N), PartPose.offsetAndRotation(0.6F, -20.35F, -11.7F, 2.8193F, -1.2081F, 2.1588F));
        trim.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(119, 31).addBox(-1.9F, -1.7951F, 0.0F, 3.8F, 3.5903F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -17.0F, -11.65F, 1.7955F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(113, 55).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(4.4F, -15.0F, -11.4F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(50, 58).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-4.4F, -15.0F, -11.4F, 3.1416F, 0.0F, 3.1416F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(45, 27).addBox(7.4F, -11.6F, 9.5F, 0.35F, 3.6F, 1.0F, NSEDU)
            .texOffs(65, 58).addBox(7.4F, -9.9F, 9.3F, 0.4F, 1.1F, 1.4F, NSEDU)
            .texOffs(48, 27).addBox(7.4F, -11.6F, 13.1F, 0.35F, 3.6F, 1.0F, NSEDU)
            .texOffs(69, 58).addBox(7.4F, -9.9F, 12.9F, 0.4F, 1.1F, 1.4F, NSEDU)
            .texOffs(126, 102).addBox(7.55F, -12.4F, 8.8F, 0.2F, 0.4F, 0.4F, E)
            .texOffs(56, 103).addBox(7.55F, -12.4F, 10.1F, 0.2F, 0.4F, 0.4F, E)
            .texOffs(58, 103).addBox(7.55F, -12.4F, 11.4F, 0.2F, 0.4F, 0.4F, E)
            .texOffs(60, 103).addBox(7.55F, -12.4F, 12.7F, 0.2F, 0.4F, 0.4F, E)
            .texOffs(62, 103).addBox(7.55F, -12.4F, 14.0F, 0.2F, 0.4F, 0.4F, E)
            .texOffs(64, 103).addBox(7.55F, -12.4F, 15.3F, 0.2F, 0.4F, 0.4F, E)
            .texOffs(122, 49).addBox(3.0F, -12.15F, 18.8F, 1.5F, 1.1F, 1.2F, CubeDeformation.NONE)
            .texOffs(51, 27).addBox(-7.8F, -11.6F, 9.5F, 0.35F, 3.6F, 1.0F, NSWU)
            .texOffs(73, 58).addBox(-8.0F, -9.9F, 9.3F, 0.4F, 1.1F, 1.4F, NSWDU)
            .texOffs(54, 27).addBox(-7.8F, -11.6F, 13.1F, 0.35F, 3.6F, 1.0F, NSWU)
            .texOffs(77, 58).addBox(-8.0F, -9.9F, 12.9F, 0.4F, 1.1F, 1.4F, NSWDU)
            .texOffs(66, 103).addBox(-7.85F, -12.4F, 8.8F, 0.2F, 0.4F, 0.4F, NSWDU)
            .texOffs(68, 103).addBox(-7.85F, -12.4F, 10.1F, 0.2F, 0.4F, 0.4F, NSWDU)
            .texOffs(70, 103).addBox(-7.85F, -12.4F, 11.4F, 0.2F, 0.4F, 0.4F, NSWDU)
            .texOffs(72, 103).addBox(-7.85F, -12.4F, 12.7F, 0.2F, 0.4F, 0.4F, NSWDU)
            .texOffs(74, 103).addBox(-7.85F, -12.4F, 14.0F, 0.2F, 0.4F, 0.4F, NSWDU)
            .texOffs(76, 103).addBox(-7.85F, -12.4F, 15.3F, 0.2F, 0.4F, 0.4F, NSWDU)
            .texOffs(10, 103).addBox(-3.2F, -11.8F, 19.2F, 2.0F, 0.4F, 0.4F, NSDU)
            .texOffs(105, 52).addBox(-4.5F, -12.15F, 18.8F, 1.5F, 1.1F, 1.2F, CubeDeformation.NONE)
            .texOffs(86, 83).addBox(-2.6F, -21.95F, 13.05F, 5.2F, 0.7F, 0.7F, CubeDeformation.NONE)
            .texOffs(11, 101).addBox(-2.7F, -12.9F, 6.2F, 5.4F, 0.9F, 0.0F, N)
            .texOffs(22, 101).addBox(-2.7F, -13.7F, 6.2F, 5.4F, 0.8F, 0.0F, N)
            .texOffs(103, 101).addBox(-2.1F, -13.9F, 6.2F, 4.2F, 0.2F, 0.0F, N)
            .texOffs(23, 55).addBox(-5.2F, -7.0F, 18.6F, 1.2F, 1.2F, 0.9F, SWEDU)
            .texOffs(28, 55).addBox(-5.2F, -4.6F, 18.6F, 1.2F, 1.2F, 0.9F, SWEDU)
            .texOffs(75, 101).addBox(-2.4F, -17.6F, -13.6F, 4.8F, 1.0F, 0.0F, N)
            .texOffs(63, 85).addBox(-2.4F, -20.8F, -13.6F, 4.8F, 1.4F, 0.0F, N)
            .texOffs(101, 102).addBox(-1.6F, -21.2F, -13.6F, 3.2F, 0.4F, 0.0F, N)
            .texOffs(111, 52).addBox(3.4F, -18.15F, -12.8F, 1.5F, 1.1F, 1.2F, CubeDeformation.NONE)
            .texOffs(35, 103).addBox(-3.6F, -17.8F, -12.4F, 1.8F, 0.4F, 0.4F, NSEDU)
            .texOffs(117, 52).addBox(-4.9F, -18.15F, -12.8F, 1.5F, 1.1F, 1.2F, CubeDeformation.NONE), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(105, 95).addBox(-0.2899F, -0.7F, -0.6F, 0.5799F, 0.7F, 1.2F, D), PartPose.offsetAndRotation(-2.0F, -17.8F, -3.0F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(109, 95).addBox(-0.2899F, -0.7F, -0.6F, 0.5799F, 0.7F, 1.2F, D), PartPose.offsetAndRotation(-2.0F, -17.8F, -3.0F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(113, 95).addBox(-0.2899F, -0.7F, -0.6F, 0.5799F, 0.7F, 1.2F, D), PartPose.offsetAndRotation(-2.0F, -17.8F, -3.0F, 1.5708F, 1.1781F, 3.1416F));
        trim_detail.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(117, 95).addBox(-0.2899F, -0.7F, -0.6F, 0.5799F, 0.7F, 1.2F, D), PartPose.offsetAndRotation(-2.0F, -17.8F, -3.0F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(121, 95).addBox(-0.2899F, -0.7F, -0.6F, 0.5799F, 0.7F, 1.2F, D), PartPose.offsetAndRotation(-2.0F, -17.8F, -3.0F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(0, 96).addBox(-0.2899F, -0.7F, -0.6F, 0.5799F, 0.7F, 1.2F, D), PartPose.offsetAndRotation(-2.0F, -17.8F, -3.0F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(4, 96).addBox(-0.2899F, -0.7F, -0.6F, 0.5799F, 0.7F, 1.2F, D), PartPose.offsetAndRotation(-2.0F, -17.8F, -3.0F, -1.5708F, -1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(8, 97).addBox(-0.2899F, -0.7F, -0.6F, 0.5799F, 0.7F, 1.2F, D), PartPose.offsetAndRotation(-2.0F, -17.8F, -3.0F, -1.5708F, -0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(68, 91).addBox(-1.6353F, -0.6815F, 0.0F, 3.2673F, 1.2937F, 0.0F, N), PartPose.offsetAndRotation(2.623F, -13.7322F, -7.5478F, 0.3957F, -0.8659F, 0.0052F));
        trim_detail.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(75, 91).addBox(-1.632F, -0.6815F, 0.0F, 3.2673F, 1.2937F, 0.0F, N), PartPose.offsetAndRotation(-2.623F, -13.7322F, -7.5478F, 0.3957F, 0.8659F, -0.0052F));
        trim_detail.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(82, 91).addBox(-1.6448F, -0.6653F, 0.0F, 3.2854F, 1.22F, 0.0F, N), PartPose.offsetAndRotation(3.7214F, -13.6317F, -4.8085F, 0.5172F, -1.4478F, 0.0311F));
        trim_detail.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(89, 91).addBox(-1.6406F, -0.6653F, 0.0F, 3.2854F, 1.22F, 0.0F, N), PartPose.offsetAndRotation(-3.7214F, -13.6317F, -4.8085F, 0.5172F, 1.4478F, -0.0311F));
        trim_detail.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(8, 102).addBox(-1.9558F, -0.136F, 0.0F, 3.8717F, 0.3377F, 0.0F, N), PartPose.offsetAndRotation(3.432F, -13.7673F, -1.3748F, -2.7055F, -1.2158F, 2.9456F));
        trim_detail.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(16, 102).addBox(-1.9159F, -0.136F, 0.0F, 3.8717F, 0.3377F, 0.0F, N), PartPose.offsetAndRotation(-3.432F, -13.7673F, -1.3748F, -2.7055F, 1.2158F, -2.9456F));
        trim_detail.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(110, 91).addBox(-1.7275F, -0.6266F, 0.0F, 3.4346F, 1.3918F, 0.0F, N), PartPose.offsetAndRotation(3.954F, -14.7866F, -4.8061F, -1.1269F, -1.3915F, 1.0225F));
        trim_detail.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(117, 91).addBox(-1.7071F, -0.6266F, 0.0F, 3.4346F, 1.3918F, 0.0F, N), PartPose.offsetAndRotation(-3.954F, -14.7866F, -4.8061F, -1.1269F, 1.3915F, -1.0225F));
        trim_detail.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(114, 89).addBox(-1.9914F, -0.4831F, 0.0F, 3.9639F, 1.1252F, 0.0F, N), PartPose.offsetAndRotation(3.3979F, -14.4108F, -1.3704F, -2.9167F, -1.1821F, 2.7535F));
        trim_detail.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(0, 90).addBox(-1.9725F, -0.4831F, 0.0F, 3.9639F, 1.1252F, 0.0F, N), PartPose.offsetAndRotation(-3.3979F, -14.4108F, -1.3704F, -2.9167F, 1.1821F, -2.7535F));
        trim_detail.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(104, 61).addBox(-5.5082F, -0.35F, -0.35F, 11.0164F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(2.9F, -11.1F, 11.7F, -1.5708F, 1.295F, -1.5708F));
        trim_detail.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(19, 78).addBox(-3.2665F, -0.4F, -0.4F, 6.533F, 0.8F, 0.8F, SWEDU), PartPose.offsetAndRotation(3.3F, -9.5F, 10.1F, -1.4958F, -0.4771F, 1.5363F));
        trim_detail.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(3.3F, -7.76F, 11.0F, -1.5708F, 0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(3.3F, -7.76F, 11.0F, 1.5708F, 0.5236F, 3.1416F));
        trim_detail.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(3.3F, -7.76F, 11.0F, 1.5708F, -0.5236F, -3.1416F));
        trim_detail.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(3.3F, -7.76F, 11.0F, -1.5708F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(3.3F, -7.76F, 11.0F, -1.5708F, -0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(3.3F, -8.63F, 10.55F, -1.5708F, 0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(3.3F, -8.63F, 10.55F, 1.5708F, 0.5236F, 3.1416F));
        trim_detail.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(3.3F, -8.63F, 10.55F, 1.5708F, -0.5236F, -3.1416F));
        trim_detail.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(3.3F, -8.63F, 10.55F, -1.5708F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(3.3F, -8.63F, 10.55F, -1.5708F, -0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(3.3F, -9.5F, 10.1F, -1.5708F, 0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(3.3F, -9.5F, 10.1F, 1.5708F, 0.5236F, 3.1416F));
        trim_detail.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(3.3F, -9.5F, 10.1F, 1.5708F, -0.5236F, -3.1416F));
        trim_detail.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(3.3F, -9.5F, 10.1F, -1.5708F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(3.3F, -9.5F, 10.1F, -1.5708F, -0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(3.3F, -10.37F, 9.65F, -1.5708F, 0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(3.3F, -10.37F, 9.65F, 1.5708F, 0.5236F, 3.1416F));
        trim_detail.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(3.3F, -10.37F, 9.65F, 1.5708F, -0.5236F, -3.1416F));
        trim_detail.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(3.3F, -10.37F, 9.65F, -1.5708F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(3.3F, -10.37F, 9.65F, -1.5708F, -0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(3.3F, -11.24F, 9.2F, -1.5708F, 0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(3.3F, -11.24F, 9.2F, 1.5708F, 0.5236F, 3.1416F));
        trim_detail.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(3.3F, -11.24F, 9.2F, 1.5708F, -0.5236F, -3.1416F));
        trim_detail.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(3.3F, -11.24F, 9.2F, -1.5708F, -0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(46, 43).addBox(-5.2086F, -0.55F, -0.55F, 10.4173F, 1.1F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.9F, -6.3F, 8.4F, -1.5708F, 1.5132F, -1.5708F));
        trim_detail.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(0, 92).addBox(-1.241F, -0.3F, -0.3F, 2.4819F, 0.6F, 0.6F, NSD), PartPose.offsetAndRotation(3.8F, -4.7F, -5.7F, 3.1214F, -0.0807F, -2.8966F));
        trim_detail.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(7, 92).addBox(-1.3153F, -0.3F, -0.3F, 2.6306F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(3.9F, -8.6F, 6.6F, -3.1416F, 0.1526F, 3.1416F));
        trim_detail.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(104, 65).addBox(-5.346F, -0.35F, -0.35F, 10.6921F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(2.6F, -16.3F, 12.7F, -1.5708F, 0.1313F, 1.5708F));
        trim_detail.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(5, 103).addBox(-1.0F, -0.2F, -0.2F, 2.0F, 0.4F, 0.4F, NSDU), PartPose.offsetAndRotation(2.2F, -11.6F, 19.4F, -3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(104, 63).addBox(-5.5082F, -0.35F, -0.35F, 11.0164F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(-2.9F, -11.1F, 11.7F, -1.5708F, 1.295F, -1.5708F));
        trim_detail.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(34, 79).addBox(-3.2665F, -0.4F, -0.4F, 6.533F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.3F, -9.5F, 10.1F, -1.6457F, -0.4771F, 1.6053F));
        trim_detail.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(-3.3F, -7.76F, 11.0F, -1.5708F, 0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(-3.3F, -7.76F, 11.0F, -1.5708F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(-3.3F, -7.76F, 11.0F, 1.5708F, 0.5236F, 3.1416F));
        trim_detail.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(-3.3F, -7.76F, 11.0F, 1.5708F, -0.5236F, -3.1416F));
        trim_detail.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(-3.3F, -7.76F, 11.0F, -1.5708F, -0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(-3.3F, -8.63F, 10.55F, -1.5708F, 0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(-3.3F, -8.63F, 10.55F, -1.5708F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(-3.3F, -8.63F, 10.55F, 1.5708F, 0.5236F, 3.1416F));
        trim_detail.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(-3.3F, -8.63F, 10.55F, 1.5708F, -0.5236F, -3.1416F));
        trim_detail.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(-3.3F, -8.63F, 10.55F, -1.5708F, -0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(-3.3F, -9.5F, 10.1F, -1.5708F, 0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(-3.3F, -9.5F, 10.1F, -1.5708F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(-3.3F, -9.5F, 10.1F, 1.5708F, 0.5236F, 3.1416F));
        trim_detail.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(-3.3F, -9.5F, 10.1F, 1.5708F, -0.5236F, -3.1416F));
        trim_detail.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(-3.3F, -9.5F, 10.1F, -1.5708F, -0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(-3.3F, -10.37F, 9.65F, -1.5708F, 0.5236F, 0.0F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(-3.3F, -10.37F, 9.65F, -1.5708F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(-3.3F, -10.37F, 9.65F, 1.5708F, 0.5236F, 3.1416F));
        trim_detail.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(-3.3F, -10.37F, 9.65F, 1.5708F, -0.5236F, -3.1416F));
        trim_detail.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(-3.3F, -10.37F, 9.65F, -1.5708F, -0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(-3.3F, -11.24F, 9.2F, -1.5708F, 0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(-3.3F, -11.24F, 9.2F, 1.5708F, 0.5236F, 3.1416F));
        trim_detail.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(-3.3F, -11.24F, 9.2F, 1.5708F, -0.5236F, -3.1416F));
        trim_detail.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-0.433F, -0.75F, -0.2F, 0.866F, 0.75F, 0.4F, D), PartPose.offsetAndRotation(-3.3F, -11.24F, 9.2F, -1.5708F, -0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(70, 43).addBox(-5.2086F, -0.55F, -0.55F, 10.4173F, 1.1F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(-2.9F, -6.3F, 8.4F, -1.5708F, 1.5132F, -1.5708F));
        trim_detail.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(14, 93).addBox(-1.241F, -0.3F, -0.3F, 2.4819F, 0.6F, 0.6F, NSDU), PartPose.offsetAndRotation(-3.8F, -4.7F, -5.7F, 0.0201F, -0.0807F, -0.245F));
        trim_detail.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(21, 93).addBox(-1.3153F, -0.3F, -0.3F, 2.6306F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.9F, -8.6F, 6.6F, 0.0F, 0.1526F, 0.0F));
        trim_detail.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(104, 67).addBox(-5.346F, -0.35F, -0.35F, 10.6921F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(-2.6F, -16.3F, 12.7F, -1.5708F, 0.1313F, 1.5708F));
        trim_detail.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(73, 85).addBox(-2.1799F, -0.4801F, 0.0F, 4.1767F, 1.149F, 0.0F, N), PartPose.offsetAndRotation(-2.75F, -11.275F, 0.5F, 0.4747F, 0.8818F, -0.1636F));
        trim_detail.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(82, 85).addBox(-1.9969F, -0.4801F, 0.0F, 4.1767F, 1.149F, 0.0F, N), PartPose.offsetAndRotation(2.75F, -11.275F, 0.5F, 0.4747F, -0.8818F, 0.1636F));
        trim_detail.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(85, 101).addBox(-2.2522F, -0.4863F, 0.0F, 4.4017F, 0.8708F, 0.0F, N), PartPose.offsetAndRotation(-2.775F, -11.975F, 0.5F, -0.8603F, 0.8582F, -0.2083F));
        trim_detail.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(94, 101).addBox(-2.1495F, -0.4863F, 0.0F, 4.4017F, 0.8708F, 0.0F, N), PartPose.offsetAndRotation(2.775F, -11.975F, 0.5F, -0.8603F, -0.8582F, 0.2083F));
        trim_detail.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(28, 93).addBox(-1.6781F, -0.6602F, 0.0F, 3.3183F, 1.3963F, 0.0F, N), PartPose.offsetAndRotation(-3.95F, -11.3F, 3.5F, 2.0873F, 1.3496F, 1.344F));
        trim_detail.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(35, 93).addBox(-1.6403F, -0.6602F, 0.0F, 3.3183F, 1.3963F, 0.0F, N), PartPose.offsetAndRotation(3.95F, -11.3F, 3.5F, 2.0873F, -1.3496F, -1.344F));
        trim_detail.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(8, 90).addBox(-1.8532F, -0.6176F, 0.0F, 3.6039F, 1.4645F, 0.0F, N), PartPose.offsetAndRotation(-3.95F, -12.275F, 3.5F, 0.9905F, 1.1746F, 1.7852F));
        trim_detail.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(16, 91).addBox(-1.7507F, -0.6176F, 0.0F, 3.6039F, 1.4645F, 0.0F, N), PartPose.offsetAndRotation(3.95F, -12.275F, 3.5F, 0.9905F, -1.1746F, -1.7852F));
        trim_detail.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(16, 97).addBox(-0.7741F, -0.6946F, 0.0F, 1.5351F, 1.4402F, 0.0F, N), PartPose.offsetAndRotation(-3.55F, -11.9F, 5.5F, 3.1329F, 0.747F, 2.6007F));
        trim_detail.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(20, 97).addBox(-0.761F, -0.6946F, 0.0F, 1.5351F, 1.4402F, 0.0F, N), PartPose.offsetAndRotation(3.55F, -11.9F, 5.5F, 3.1329F, -0.747F, -2.6007F));
        trim_detail.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(116, 93).addBox(-1.2336F, -0.5563F, 0.0F, 2.5287F, 1.089F, 0.0F, N), PartPose.offsetAndRotation(-3.45F, -13.1F, 5.5F, 2.0436F, 0.732F, 2.5437F));
        trim_detail.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(122, 93).addBox(-1.2951F, -0.5563F, 0.0F, 2.5287F, 1.089F, 0.0F, N), PartPose.offsetAndRotation(3.45F, -13.1F, 5.5F, 2.0436F, -0.732F, -2.5437F));
        trim_detail.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(42, 93).addBox(-1.9202F, -0.5885F, 0.0F, 3.4412F, 1.1654F, 0.0F, N), PartPose.offsetAndRotation(-1.5F, -13.8F, 5.5F, -1.0512F, 0.0034F, -0.0646F));
        trim_detail.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(49, 93).addBox(-1.521F, -0.5885F, 0.0F, 3.4412F, 1.1654F, 0.0F, N), PartPose.offsetAndRotation(1.5F, -13.8F, 5.5F, -1.0512F, -0.0034F, 0.0646F));
        trim_detail.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(45, 83).addBox(-3.4F, -0.6F, 0.0F, 6.8F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -12.2F, 6.0F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(59, 83).addBox(-3.4F, -0.6F, 0.0F, 6.8F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -13.4F, 6.0F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(0, 101).addBox(-2.6F, -0.1333F, 0.0F, 5.2F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -14.0667F, 6.0F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(98, 83).addBox(-2.7799F, -0.5452F, 0.0F, 5.5652F, 1.0231F, 0.0F, N), PartPose.offsetAndRotation(-2.325F, -12.825F, 8.9F, 2.3269F, 1.4167F, 1.834F));
        trim_detail.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(110, 83).addBox(-2.7853F, -0.5452F, 0.0F, 5.5652F, 1.0231F, 0.0F, N), PartPose.offsetAndRotation(2.325F, -12.825F, 8.9F, 2.3269F, -1.4167F, -1.834F));
        trim_detail.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(115, 99).addBox(-2.7851F, -0.5144F, 0.0F, 5.5764F, 0.9903F, 0.0F, N), PartPose.offsetAndRotation(-2.25F, -13.625F, 8.9F, 1.3387F, 1.4321F, 2.0156F));
        trim_detail.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(115, 100).addBox(-2.7913F, -0.5144F, 0.0F, 5.5764F, 0.9903F, 0.0F, N), PartPose.offsetAndRotation(2.25F, -13.625F, 8.9F, 1.3387F, -1.4321F, -2.0156F));
        trim_detail.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(55, 101).addBox(-2.4F, -0.4F, 0.0F, 4.8F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -13.2F, 11.6F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(65, 101).addBox(-2.4F, -0.35F, 0.0F, 4.8F, 0.7F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -13.95F, 11.6F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(40, 102).addBox(-1.8F, -0.1333F, 0.0F, 3.6F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -14.3667F, 11.6F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(71, 35).addBox(-0.6967F, -2.6F, -0.65F, 1.3933F, 2.6F, 1.3F, D), PartPose.offsetAndRotation(-3.25F, -6.0F, -2.2F, -1.5708F, -1.309F, 1.5708F));
        trim_detail.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(77, 35).addBox(-0.6967F, -2.6F, -0.65F, 1.3933F, 2.6F, 1.3F, D), PartPose.offsetAndRotation(-3.25F, -6.0F, -2.2F, -1.5708F, -0.7854F, 1.5708F));
        trim_detail.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(83, 35).addBox(-0.6967F, -2.6F, -0.65F, 1.3933F, 2.6F, 1.3F, D), PartPose.offsetAndRotation(-3.25F, -6.0F, -2.2F, -1.5708F, -0.2618F, 1.5708F));
        trim_detail.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(89, 35).addBox(-0.6967F, -2.6F, -0.65F, 1.3933F, 2.6F, 1.3F, D), PartPose.offsetAndRotation(-3.25F, -6.0F, -2.2F, -1.5708F, 0.2618F, 1.5708F));
        trim_detail.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(95, 35).addBox(-0.6967F, -2.6F, -0.65F, 1.3933F, 2.6F, 1.3F, D), PartPose.offsetAndRotation(-3.25F, -6.0F, -2.2F, -1.5708F, 0.7854F, 1.5708F));
        trim_detail.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(101, 35).addBox(-0.6967F, -2.6F, -0.65F, 1.3933F, 2.6F, 1.3F, D), PartPose.offsetAndRotation(-3.25F, -6.0F, -2.2F, -1.5708F, 1.309F, 1.5708F));
        trim_detail.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(107, 35).addBox(-0.6967F, -2.6F, -0.65F, 1.3933F, 2.6F, 1.3F, D), PartPose.offsetAndRotation(-3.25F, -6.0F, -2.2F, 1.5708F, 1.309F, -1.5708F));
        trim_detail.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(113, 35).addBox(-0.6967F, -2.6F, -0.65F, 1.3933F, 2.6F, 1.3F, D), PartPose.offsetAndRotation(-3.25F, -6.0F, -2.2F, 1.5708F, 0.7854F, -1.5708F));
        trim_detail.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(119, 35).addBox(-0.6967F, -2.6F, -0.65F, 1.3933F, 2.6F, 1.3F, D), PartPose.offsetAndRotation(-3.25F, -6.0F, -2.2F, 1.5708F, 0.2618F, -1.5708F));
        trim_detail.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(0, 36).addBox(-0.6967F, -2.6F, -0.65F, 1.3933F, 2.6F, 1.3F, D), PartPose.offsetAndRotation(-3.25F, -6.0F, -2.2F, 1.5708F, -0.2618F, -1.5708F));
        trim_detail.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(6, 36).addBox(-0.6967F, -2.6F, -0.65F, 1.3933F, 2.6F, 1.3F, D), PartPose.offsetAndRotation(-3.25F, -6.0F, -2.2F, 1.5708F, -0.7854F, -1.5708F));
        trim_detail.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(12, 36).addBox(-0.6967F, -2.6F, -0.65F, 1.3933F, 2.6F, 1.3F, D), PartPose.offsetAndRotation(-3.25F, -6.0F, -2.2F, 1.5708F, -1.309F, -1.5708F));
        trim_detail.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(90, 97).addBox(-0.5199F, -1.6F, -0.15F, 1.0397F, 1.6F, 0.3F, D), PartPose.offsetAndRotation(-3.95F, -6.0F, -2.2F, -1.5708F, -1.2566F, 1.5708F));
        trim_detail.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(93, 97).addBox(-0.5199F, -1.6F, -0.15F, 1.0397F, 1.6F, 0.3F, D), PartPose.offsetAndRotation(-3.95F, -6.0F, -2.2F, -1.5708F, -0.6283F, 1.5708F));
        trim_detail.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(96, 97).addBox(-0.5199F, -1.6F, -0.15F, 1.0397F, 1.6F, 0.3F, D), PartPose.offsetAndRotation(-3.95F, -6.0F, -2.2F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(99, 97).addBox(-0.5199F, -1.6F, -0.15F, 1.0397F, 1.6F, 0.3F, D), PartPose.offsetAndRotation(-3.95F, -6.0F, -2.2F, -1.5708F, 0.6283F, 1.5708F));
        trim_detail.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(102, 97).addBox(-0.5199F, -1.6F, -0.15F, 1.0397F, 1.6F, 0.3F, D), PartPose.offsetAndRotation(-3.95F, -6.0F, -2.2F, -1.5708F, 1.2566F, 1.5708F));
        trim_detail.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(105, 97).addBox(-0.5199F, -1.6F, -0.15F, 1.0397F, 1.6F, 0.3F, D), PartPose.offsetAndRotation(-3.95F, -6.0F, -2.2F, 1.5708F, 1.2566F, -1.5708F));
        trim_detail.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(108, 97).addBox(-0.5199F, -1.6F, -0.15F, 1.0397F, 1.6F, 0.3F, D), PartPose.offsetAndRotation(-3.95F, -6.0F, -2.2F, 1.5708F, 0.6283F, -1.5708F));
        trim_detail.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(111, 97).addBox(-0.5199F, -1.6F, -0.15F, 1.0397F, 1.6F, 0.3F, D), PartPose.offsetAndRotation(-3.95F, -6.0F, -2.2F, 1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(117, 97).addBox(-0.5199F, -1.6F, -0.15F, 1.0397F, 1.6F, 0.3F, D), PartPose.offsetAndRotation(-3.95F, -6.0F, -2.2F, 1.5708F, -1.2566F, -1.5708F));
        trim_detail.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(120, 97).addBox(-0.4874F, -1.5F, -0.2F, 0.9748F, 1.5F, 0.4F, D), PartPose.offsetAndRotation(4.0F, -5.8F, -4.6F, -1.5708F, -1.2566F, 1.5708F));
        trim_detail.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(123, 97).addBox(-0.4874F, -1.5F, -0.2F, 0.9748F, 1.5F, 0.4F, D), PartPose.offsetAndRotation(4.0F, -5.8F, -4.6F, -1.5708F, -0.6283F, 1.5708F));
        trim_detail.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(0, 98).addBox(-0.4874F, -1.5F, -0.2F, 0.9748F, 1.5F, 0.4F, D), PartPose.offsetAndRotation(4.0F, -5.8F, -4.6F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(3, 98).addBox(-0.4874F, -1.5F, -0.2F, 0.9748F, 1.5F, 0.4F, D), PartPose.offsetAndRotation(4.0F, -5.8F, -4.6F, -1.5708F, 0.6283F, 1.5708F));
        trim_detail.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(6, 99).addBox(-0.4874F, -1.5F, -0.2F, 0.9748F, 1.5F, 0.4F, D), PartPose.offsetAndRotation(4.0F, -5.8F, -4.6F, -1.5708F, 1.2566F, 1.5708F));
        trim_detail.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(12, 99).addBox(-0.4874F, -1.5F, -0.2F, 0.9748F, 1.5F, 0.4F, D), PartPose.offsetAndRotation(4.0F, -5.8F, -4.6F, 1.5708F, 0.6283F, -1.5708F));
        trim_detail.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(15, 99).addBox(-0.4874F, -1.5F, -0.2F, 0.9748F, 1.5F, 0.4F, D), PartPose.offsetAndRotation(4.0F, -5.8F, -4.6F, 1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(18, 99).addBox(-0.4874F, -1.5F, -0.2F, 0.9748F, 1.5F, 0.4F, D), PartPose.offsetAndRotation(4.0F, -5.8F, -4.6F, 1.5708F, -0.6283F, -1.5708F));
        trim_detail.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(21, 99).addBox(-0.4874F, -1.5F, -0.2F, 0.9748F, 1.5F, 0.4F, D), PartPose.offsetAndRotation(4.0F, -5.8F, -4.6F, 1.5708F, -1.2566F, -1.5708F));
        trim_detail.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(81, 58).addBox(-0.6173F, -1.9F, -0.2F, 1.2347F, 1.9F, 0.4F, D), PartPose.offsetAndRotation(4.0F, -5.8F, 0.8F, -1.5708F, -1.2566F, 1.5708F));
        trim_detail.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(85, 58).addBox(-0.6173F, -1.9F, -0.2F, 1.2347F, 1.9F, 0.4F, D), PartPose.offsetAndRotation(4.0F, -5.8F, 0.8F, -1.5708F, -0.6283F, 1.5708F));
        trim_detail.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(89, 58).addBox(-0.6173F, -1.9F, -0.2F, 1.2347F, 1.9F, 0.4F, D), PartPose.offsetAndRotation(4.0F, -5.8F, 0.8F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(93, 58).addBox(-0.6173F, -1.9F, -0.2F, 1.2347F, 1.9F, 0.4F, D), PartPose.offsetAndRotation(4.0F, -5.8F, 0.8F, -1.5708F, 0.6283F, 1.5708F));
        trim_detail.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(97, 58).addBox(-0.6173F, -1.9F, -0.2F, 1.2347F, 1.9F, 0.4F, D), PartPose.offsetAndRotation(4.0F, -5.8F, 0.8F, -1.5708F, 1.2566F, 1.5708F));
        trim_detail.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(101, 58).addBox(-0.6173F, -1.9F, -0.2F, 1.2347F, 1.9F, 0.4F, D), PartPose.offsetAndRotation(4.0F, -5.8F, 0.8F, 1.5708F, 1.2566F, -1.5708F));
        trim_detail.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(105, 58).addBox(-0.6173F, -1.9F, -0.2F, 1.2347F, 1.9F, 0.4F, D), PartPose.offsetAndRotation(4.0F, -5.8F, 0.8F, 1.5708F, 0.6283F, -1.5708F));
        trim_detail.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(109, 58).addBox(-0.6173F, -1.9F, -0.2F, 1.2347F, 1.9F, 0.4F, D), PartPose.offsetAndRotation(4.0F, -5.8F, 0.8F, 1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(113, 58).addBox(-0.6173F, -1.9F, -0.2F, 1.2347F, 1.9F, 0.4F, D), PartPose.offsetAndRotation(4.0F, -5.8F, 0.8F, 1.5708F, -0.6283F, -1.5708F));
        trim_detail.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(117, 58).addBox(-0.6173F, -1.9F, -0.2F, 1.2347F, 1.9F, 0.4F, D), PartPose.offsetAndRotation(4.0F, -5.8F, 0.8F, 1.5708F, -1.2566F, -1.5708F));
        trim_detail.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(33, 101).addBox(-2.5F, -0.25F, -0.25F, 5.0F, 0.5F, 0.5F, SDU), PartPose.offsetAndRotation(-2.5F, -10.6839F, -4.0168F, -1.5708F, -0.4189F, 1.5708F));
        trim_detail.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(44, 101).addBox(-2.5F, -0.25F, -0.25F, 5.0F, 0.5F, 0.5F, SWDU), PartPose.offsetAndRotation(-2.5F, -10.6839F, 0.0168F, -1.5708F, 0.4189F, 1.5708F));
        trim_detail.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(76, 61).addBox(-6.2137F, -0.42F, -0.42F, 12.4274F, 0.84F, 0.84F, CubeDeformation.NONE), PartPose.offsetAndRotation(1.2F, -9.4F, -9.3F, -1.5708F, 0.2438F, -1.6705F));
        trim_detail.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(0, 64).addBox(-5.9042F, -0.42F, -0.42F, 11.8085F, 0.84F, 0.84F, NSWEU), PartPose.offsetAndRotation(2.0F, -3.3F, -1.9F, -2.6782F, 1.5329F, -2.6779F));
        trim_detail.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(105, 77).addBox(-4.1437F, -0.42F, -0.42F, 8.2873F, 0.84F, 0.84F, CubeDeformation.NONE), PartPose.offsetAndRotation(2.2F, -7.3F, 4.6F, -1.5708F, 0.1453F, 1.5708F));
        trim_detail.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(76, 63).addBox(-6.2137F, -0.42F, -0.42F, 12.4274F, 0.84F, 0.84F, CubeDeformation.NONE), PartPose.offsetAndRotation(-1.2F, -9.4F, -9.3F, -1.5708F, 0.2438F, -1.4711F));
        trim_detail.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(26, 64).addBox(-5.9042F, -0.42F, -0.42F, 11.8085F, 0.84F, 0.84F, NSWEU), PartPose.offsetAndRotation(-2.0F, -3.3F, -1.9F, -0.4634F, 1.5329F, -0.4636F));
        trim_detail.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(0, 78).addBox(-4.1437F, -0.42F, -0.42F, 8.2873F, 0.84F, 0.84F, CubeDeformation.NONE), PartPose.offsetAndRotation(-2.2F, -7.3F, 4.6F, -1.5708F, 0.1453F, 1.5708F));
        trim_detail.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(21, 40).addBox(-7.6158F, -0.6F, -0.6F, 15.2315F, 1.2F, 1.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -13.8F, -3.4F, -1.5708F, 1.3322F, -1.5708F));
        trim_detail.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(63, 52).addBox(-1.0344F, -0.62F, -0.62F, 2.0688F, 1.24F, 1.24F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.3F, -9.5F, -5.3F, -0.0537F, 0.0968F, -0.5071F));
        trim_detail.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(70, 52).addBox(-0.9944F, -0.62F, -0.62F, 1.9888F, 1.24F, 1.24F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.3F, -9.5F, -5.3F, -0.8391F, 0.0968F, -0.5071F));
        trim_detail.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(80, 49).addBox(-1.7804F, -0.62F, -0.62F, 3.5609F, 1.24F, 1.24F, NWEDU), PartPose.offsetAndRotation(-4.4F, -7.7F, -4.0F, -1.3464F, 0.7396F, -1.4181F));
        trim_detail.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(90, 49).addBox(-1.7404F, -0.62F, -0.62F, 3.4809F, 1.24F, 1.24F, CubeDeformation.NONE), PartPose.offsetAndRotation(-4.4F, -7.7F, -4.0F, -2.1318F, 0.7396F, -1.4181F));
        trim_detail.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(21, 43).addBox(-5.4F, -0.62F, -0.62F, 10.8F, 1.24F, 1.24F, NSEDU), PartPose.offsetAndRotation(-4.6F, -6.4F, 2.6F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(94, 43).addBox(-5.36F, -0.62F, -0.62F, 10.72F, 1.24F, 1.24F, NSEDU), PartPose.offsetAndRotation(-4.6F, -6.4F, 2.6F, -0.7854F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(52, 65).addBox(-5.9F, -0.95F, -0.3935F, 11.8F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-4.6F, -6.4F, 13.5F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(78, 65).addBox(-5.9F, -0.95F, -0.3935F, 11.8F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-4.6F, -6.4F, 13.5F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(0, 66).addBox(-5.9F, -0.95F, -0.3935F, 11.8F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-4.6F, -6.4F, 13.5F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(26, 66).addBox(-5.9F, -0.95F, -0.3935F, 11.8F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-4.6F, -6.4F, 13.5F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(52, 67).addBox(-5.9F, -0.95F, -0.3935F, 11.8F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-4.6F, -6.4F, 13.5F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(78, 67).addBox(-5.9F, -0.95F, -0.3935F, 11.8F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-4.6F, -6.4F, 13.5F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(0, 68).addBox(-5.9F, -0.95F, -0.3935F, 11.8F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-4.6F, -6.4F, 13.5F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(26, 68).addBox(-5.9F, -0.95F, -0.3935F, 11.8F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-4.6F, -6.4F, 13.5F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(77, 52).addBox(-1.0344F, -0.62F, -0.62F, 2.0688F, 1.24F, 1.24F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.3F, -9.5F, 1.3F, -0.0537F, 0.0968F, -0.5071F));
        trim_detail.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(84, 52).addBox(-0.9944F, -0.62F, -0.62F, 1.9888F, 1.24F, 1.24F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.3F, -9.5F, 1.3F, -0.8391F, 0.0968F, -0.5071F));
        trim_detail.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(53, 46).addBox(-2.7803F, -0.62F, -0.62F, 5.5606F, 1.24F, 1.24F, CubeDeformation.NONE), PartPose.offsetAndRotation(-4.4F, -6.5F, 2.6F, -1.3875F, 0.4463F, -1.491F));
        trim_detail.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(67, 46).addBox(-2.7403F, -0.62F, -0.62F, 5.4806F, 1.24F, 1.24F, CubeDeformation.NONE), PartPose.offsetAndRotation(-4.4F, -6.5F, 2.6F, -2.1729F, 0.4463F, -1.491F));
        trim_detail.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(105, 46).addBox(-2.1F, -0.62F, -0.62F, 4.2F, 1.24F, 1.24F, NSEDU), PartPose.offsetAndRotation(-4.6F, -4.0F, 5.9F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(116, 46).addBox(-2.06F, -0.62F, -0.62F, 4.12F, 1.24F, 1.24F, CubeDeformation.NONE), PartPose.offsetAndRotation(-4.6F, -4.0F, 5.9F, -0.7854F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(52, 69).addBox(-5.9F, -0.95F, -0.3935F, 11.8F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-4.6F, -4.0F, 13.5F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(78, 69).addBox(-5.9F, -0.95F, -0.3935F, 11.8F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-4.6F, -4.0F, 13.5F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(0, 70).addBox(-5.9F, -0.95F, -0.3935F, 11.8F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-4.6F, -4.0F, 13.5F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(26, 70).addBox(-5.9F, -0.95F, -0.3935F, 11.8F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-4.6F, -4.0F, 13.5F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(52, 71).addBox(-5.9F, -0.95F, -0.3935F, 11.8F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-4.6F, -4.0F, 13.5F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(78, 71).addBox(-5.9F, -0.95F, -0.3935F, 11.8F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-4.6F, -4.0F, 13.5F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(0, 72).addBox(-5.9F, -0.95F, -0.3935F, 11.8F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-4.6F, -4.0F, 13.5F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(26, 72).addBox(-5.9F, -0.95F, -0.3935F, 11.8F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-4.6F, -4.0F, 13.5F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(0, 84).addBox(-2.4207F, -0.3F, -0.3F, 4.8415F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(3.6F, -2.3F, 3.5F, -2.6096F, 0.9025F, -2.4981F));
        trim_detail.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(91, 85).addBox(-1.7263F, -0.4F, -0.4F, 3.4525F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -9.1F, 19.7F, -1.5708F, 0.1747F, -1.5708F));
        trim_detail.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-2.0225F, -0.4468F, 0.0F, 4.035F, 1.1169F, 0.0F, N), PartPose.offsetAndRotation(-1.6F, -17.4F, -11.7F, -0.1347F, -1.2495F, -0.3217F));
        trim_detail.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(18, 89).addBox(-2.0125F, -0.4468F, 0.0F, 4.035F, 1.1169F, 0.0F, N), PartPose.offsetAndRotation(1.6F, -17.4F, -11.7F, -0.1347F, 1.2495F, 0.3217F));
        trim_detail.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(15, 103).addBox(-1.2F, -0.3F, 0.0F, 2.4F, 0.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -17.7F, -9.8F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(20, 103).addBox(-1.2F, -0.5F, 0.0F, 2.4F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -18.5F, -9.8F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(25, 103).addBox(-1.2F, -0.3F, 0.0F, 2.4F, 0.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -19.3F, -9.8F, -3.1416F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(49, 103).addBox(-0.8F, -0.1333F, 0.0F, 1.6F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -19.6667F, -9.8F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(100, 95).addBox(-0.6163F, -2.3F, -0.4F, 1.2326F, 0.5F, 0.8F, NSDU), PartPose.offsetAndRotation(0.0F, -18.9F, -13.8F, 0.0F, 0.0F, 0.2618F));
        trim_detail.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(100, 95).addBox(-0.6163F, -2.3F, -0.4F, 1.2326F, 0.5F, 0.8F, NDU), PartPose.offsetAndRotation(0.0F, -18.9F, -13.8F, 0.0F, 0.0F, 0.7854F));
        trim_detail.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(100, 95).addBox(-0.6163F, -2.3F, -0.4F, 1.2326F, 0.5F, 0.8F, NSDU), PartPose.offsetAndRotation(0.0F, -18.9F, -13.8F, 0.0F, 0.0F, 1.309F));
        trim_detail.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(100, 95).addBox(-0.6163F, -2.3F, -0.4F, 1.2326F, 0.5F, 0.8F, NSDU), PartPose.offsetAndRotation(0.0F, -18.9F, -13.8F, 0.0F, 0.0F, 1.8326F));
        trim_detail.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(100, 95).addBox(-0.6163F, -2.3F, -0.4F, 1.2326F, 0.5F, 0.8F, NSDU), PartPose.offsetAndRotation(0.0F, -18.9F, -13.8F, 0.0F, 0.0F, 2.3562F));
        trim_detail.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(100, 95).addBox(-0.6163F, -2.3F, -0.4F, 1.2326F, 0.5F, 0.8F, NSDU), PartPose.offsetAndRotation(0.0F, -18.9F, -13.8F, 0.0F, 0.0F, 2.8798F));
        trim_detail.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(100, 95).addBox(-0.6163F, -2.3F, -0.4F, 1.2326F, 0.5F, 0.8F, NSDU), PartPose.offsetAndRotation(0.0F, -18.9F, -13.8F, 0.0F, 0.0F, -2.8798F));
        trim_detail.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(100, 95).addBox(-0.6163F, -2.3F, -0.4F, 1.2326F, 0.5F, 0.8F, NSDU), PartPose.offsetAndRotation(0.0F, -18.9F, -13.8F, 0.0F, 0.0F, -2.3562F));
        trim_detail.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(100, 95).addBox(-0.6163F, -2.3F, -0.4F, 1.2326F, 0.5F, 0.8F, NSDU), PartPose.offsetAndRotation(0.0F, -18.9F, -13.8F, 0.0F, 0.0F, -1.8326F));
        trim_detail.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(100, 95).addBox(-0.6163F, -2.3F, -0.4F, 1.2326F, 0.5F, 0.8F, NSDU), PartPose.offsetAndRotation(0.0F, -18.9F, -13.8F, 0.0F, 0.0F, -1.309F));
        trim_detail.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(100, 95).addBox(-0.6163F, -2.3F, -0.4F, 1.2326F, 0.5F, 0.8F, NSDU), PartPose.offsetAndRotation(0.0F, -18.9F, -13.8F, 0.0F, 0.0F, -0.7854F));
        trim_detail.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(100, 95).addBox(-0.6163F, -2.3F, -0.4F, 1.2326F, 0.5F, 0.8F, NSDU), PartPose.offsetAndRotation(0.0F, -18.9F, -13.8F, 0.0F, 0.0F, -0.2618F));
        trim_detail.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(30, 103).addBox(-0.9F, -0.2F, -0.2F, 1.8F, 0.4F, 0.4F, NSEDU), PartPose.offsetAndRotation(2.7F, -17.6F, -12.2F, -3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(58, 55).addBox(-0.3574F, -1.1F, -0.8F, 0.7148F, 1.1F, 1.6F, D), PartPose.offsetAndRotation(4.4F, -15.0F, -12.2F, 0.0F, 0.0F, 0.3142F));
        trim_detail.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(63, 55).addBox(-0.3574F, -1.1F, -0.8F, 0.7148F, 1.1F, 1.6F, D), PartPose.offsetAndRotation(4.4F, -15.0F, -12.2F, 0.0F, 0.0F, 0.9425F));
        trim_detail.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(68, 55).addBox(-0.3574F, -1.1F, -0.8F, 0.7148F, 1.1F, 1.6F, D), PartPose.offsetAndRotation(4.4F, -15.0F, -12.2F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(73, 55).addBox(-0.3574F, -1.1F, -0.8F, 0.7148F, 1.1F, 1.6F, D), PartPose.offsetAndRotation(4.4F, -15.0F, -12.2F, 0.0F, 0.0F, 2.1991F));
        trim_detail.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(78, 55).addBox(-0.3574F, -1.1F, -0.8F, 0.7148F, 1.1F, 1.6F, D), PartPose.offsetAndRotation(4.4F, -15.0F, -12.2F, 0.0F, 0.0F, 2.8274F));
        trim_detail.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(83, 55).addBox(-0.3574F, -1.1F, -0.8F, 0.7148F, 1.1F, 1.6F, D), PartPose.offsetAndRotation(4.4F, -15.0F, -12.2F, 0.0F, 0.0F, -2.8274F));
        trim_detail.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(88, 55).addBox(-0.3574F, -1.1F, -0.8F, 0.7148F, 1.1F, 1.6F, D), PartPose.offsetAndRotation(4.4F, -15.0F, -12.2F, 0.0F, 0.0F, -2.1991F));
        trim_detail.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(93, 55).addBox(-0.3574F, -1.1F, -0.8F, 0.7148F, 1.1F, 1.6F, D), PartPose.offsetAndRotation(4.4F, -15.0F, -12.2F, 0.0F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(98, 55).addBox(-0.3574F, -1.1F, -0.8F, 0.7148F, 1.1F, 1.6F, D), PartPose.offsetAndRotation(4.4F, -15.0F, -12.2F, 0.0F, 0.0F, -0.9425F));
        trim_detail.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(103, 55).addBox(-0.3574F, -1.1F, -0.8F, 0.7148F, 1.1F, 1.6F, D), PartPose.offsetAndRotation(4.4F, -15.0F, -12.2F, 0.0F, 0.0F, -0.3142F));
        trim_detail.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(64, 102).addBox(-1.631F, -0.22F, -0.22F, 3.2619F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(2.4F, -15.1F, -11.7F, 3.1301F, -0.185F, -3.0792F));
        trim_detail.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(123, 55).addBox(-0.3574F, -1.1F, -0.8F, 0.7148F, 1.1F, 1.6F, D), PartPose.offsetAndRotation(-4.4F, -15.0F, -12.2F, 0.0F, 0.0F, 0.3142F));
        trim_detail.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(0, 56).addBox(-0.3574F, -1.1F, -0.8F, 0.7148F, 1.1F, 1.6F, D), PartPose.offsetAndRotation(-4.4F, -15.0F, -12.2F, 0.0F, 0.0F, 0.9425F));
        trim_detail.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(5, 58).addBox(-0.3574F, -1.1F, -0.8F, 0.7148F, 1.1F, 1.6F, D), PartPose.offsetAndRotation(-4.4F, -15.0F, -12.2F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(10, 58).addBox(-0.3574F, -1.1F, -0.8F, 0.7148F, 1.1F, 1.6F, D), PartPose.offsetAndRotation(-4.4F, -15.0F, -12.2F, 0.0F, 0.0F, 2.1991F));
        trim_detail.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(15, 58).addBox(-0.3574F, -1.1F, -0.8F, 0.7148F, 1.1F, 1.6F, D), PartPose.offsetAndRotation(-4.4F, -15.0F, -12.2F, 0.0F, 0.0F, 2.8274F));
        trim_detail.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(20, 58).addBox(-0.3574F, -1.1F, -0.8F, 0.7148F, 1.1F, 1.6F, D), PartPose.offsetAndRotation(-4.4F, -15.0F, -12.2F, 0.0F, 0.0F, -2.8274F));
        trim_detail.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(25, 58).addBox(-0.3574F, -1.1F, -0.8F, 0.7148F, 1.1F, 1.6F, D), PartPose.offsetAndRotation(-4.4F, -15.0F, -12.2F, 0.0F, 0.0F, -2.1991F));
        trim_detail.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(30, 58).addBox(-0.3574F, -1.1F, -0.8F, 0.7148F, 1.1F, 1.6F, D), PartPose.offsetAndRotation(-4.4F, -15.0F, -12.2F, 0.0F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(35, 58).addBox(-0.3574F, -1.1F, -0.8F, 0.7148F, 1.1F, 1.6F, D), PartPose.offsetAndRotation(-4.4F, -15.0F, -12.2F, 0.0F, 0.0F, -0.9425F));
        trim_detail.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(40, 58).addBox(-0.3574F, -1.1F, -0.8F, 0.7148F, 1.1F, 1.6F, D), PartPose.offsetAndRotation(-4.4F, -15.0F, -12.2F, 0.0F, 0.0F, -0.3142F));
        trim_detail.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(72, 102).addBox(-1.631F, -0.22F, -0.22F, 3.2619F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(-2.4F, -15.1F, -11.7F, 0.0115F, -0.185F, -0.0624F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(91, 52).addBox(-1.3F, -12.6F, 19.9F, 2.6F, 1.6F, 0.8F, SWEDU)
            .texOffs(0, 32).addBox(-2.0F, -20.9F, -14.0F, 4.0F, 4.0F, 0.0F, N)
            .texOffs(72, 97).addBox(3.4F, -16.0F, -13.1F, 2.0F, 2.0F, 0.0F, N)
            .texOffs(76, 97).addBox(-5.4F, -16.0F, -13.1F, 2.0F, 2.0F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(56, 52).addBox(-0.85F, -0.65F, -1.5F, 1.7F, 0.35F, 1.7F, NSWED), PartPose.offsetAndRotation(0.0F, -18.2F, -4.1F, -0.0873F, 0.0F, 0.0F));
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(123, 52).addBox(2.97F, -12.18F, 19.27F, 1.56F, 1.16F, 0.88F, CubeDeformation.NONE)
            .texOffs(53, 55).addBox(3.37F, -18.18F, -12.95F, 1.56F, 1.16F, 0.88F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(18, 55).addBox(-4.53F, -12.18F, 19.27F, 1.56F, 1.16F, 0.88F, CubeDeformation.NONE)
            .texOffs(118, 55).addBox(-4.93F, -18.18F, -12.95F, 1.56F, 1.16F, 0.88F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void fork(PartDefinition root) {
        PartDefinition fork = root.addOrReplaceChild("fork", CubeListBuilder.create(), PartPose.offset(0.0F, 17.0F, -13.0F));
        fork.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(40, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(2.3F, 0.866F, -2.5F, 1.0472F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(44, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(2.3F, -4.6765F, 0.7F, -2.0944F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(48, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(2.3F, -6.5818F, 1.8F, 1.0472F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(43, 32).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(6.6F, -18.6061F, 8.9732F, -0.5236F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(50, 32).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(6.6F, -18.2561F, 9.5794F, -2.618F, 0.0F, 3.1416F));
        fork.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(33, 55).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(6.6F, -18.2261F, 9.6314F, -2.618F, 0.0F, 3.1416F));
        fork.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(102, 39).addBox(1.4F, -10.0F, -13.9F, 1.0F, 2.4F, 1.5F, NSEDU)
            .texOffs(107, 39).addBox(-2.4F, -10.0F, -13.9F, 1.0F, 2.4F, 1.5F, NSWDU)
            .texOffs(19, 46).addBox(-3.2F, -18.8F, -16.0F, 6.4F, 1.0F, 2.0F, CubeDeformation.NONE)
            .texOffs(36, 46).addBox(-3.2F, -21.9F, -16.0F, 6.4F, 0.9F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 13.5622F, 7.4904F, -0.5236F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(56, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-2.3F, 0.866F, -2.5F, 1.0472F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(60, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-2.3F, -4.6765F, 0.7F, -2.0944F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(64, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-2.3F, -6.5818F, 1.8F, 1.0472F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(57, 32).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-6.6F, -18.6061F, 8.9732F, -0.5236F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(64, 35).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-6.6F, -18.2561F, 9.5794F, -2.618F, 0.0F, 3.1416F));
        fork.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(38, 55).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-6.6F, -18.2261F, 9.6314F, -2.618F, 0.0F, 3.1416F));
        fork.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(36, 99).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(8.0F, -14.2019F, 9.2017F, -1.5708F, 1.0472F, -1.5708F));
        fork.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(39, 99).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(10.6F, -14.2019F, 9.2017F, -1.5708F, -1.0472F, 1.5708F));
        fork.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(60, 99).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(10.6F, -14.2019F, 9.2017F, -1.5708F, 1.0472F, -1.5708F));
        fork.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(63, 99).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(11.0F, -14.2019F, 9.2017F, -1.5708F, -1.0472F, 1.5708F));
        fork.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(66, 99).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-8.0F, -14.2019F, 9.2017F, -1.5708F, -1.0472F, 1.5708F));
        fork.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(69, 99).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-10.6F, -14.2019F, 9.2017F, -1.5708F, 1.0472F, -1.5708F));
        fork.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(90, 99).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-10.6F, -14.2019F, 9.2017F, -1.5708F, -1.0472F, 1.5708F));
        fork.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(93, 99).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-11.0F, -14.2019F, 9.2017F, -1.5708F, 1.0472F, -1.5708F));
        fork.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(40, 27).addBox(-0.9539F, -1.9F, -8.0F, 1.9079F, 3.8F, 0.4F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.3979F, -1.5708F));
        fork.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(40, 27).addBox(-0.9539F, -1.9F, -8.0F, 1.9079F, 3.8F, 0.4F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.6353F, -1.5708F));
        fork.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(40, 27).addBox(-0.9539F, -1.9F, -8.0F, 1.9079F, 3.8F, 0.4F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.8727F, -1.5708F));
        fork.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(40, 27).addBox(-0.9539F, -1.9F, -8.0F, 1.9079F, 3.8F, 0.4F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.11F, -1.5708F));
        fork.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(40, 27).addBox(-0.9539F, -1.9F, -8.0F, 1.9079F, 3.8F, 0.4F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3474F, -1.5708F));
        fork.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(40, 27).addBox(-0.9539F, -1.9F, -8.0F, 1.9079F, 3.8F, 0.4F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.5568F, 1.5708F));
        fork.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(40, 27).addBox(-0.9539F, -1.9F, -8.0F, 1.9079F, 3.8F, 0.4F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3195F, 1.5708F));
        fork.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(40, 27).addBox(-0.9539F, -1.9F, -8.0F, 1.9079F, 3.8F, 0.4F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0821F, 1.5708F));
        fork.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(40, 27).addBox(-0.9539F, -1.9F, -8.0F, 1.9079F, 3.8F, 0.4F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.8447F, 1.5708F));
        fork.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(40, 27).addBox(-0.9539F, -1.9F, -8.0F, 1.9079F, 3.8F, 0.4F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.6074F, 1.5708F));
        PartDefinition fork_detail = fork.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        fork_detail.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(49, 79).addBox(-3.2F, -0.95F, -0.3935F, 6.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(2.3F, -1.9053F, -0.9F, -1.1781F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(64, 79).addBox(-3.2F, -0.95F, -0.3935F, 6.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(2.3F, -1.9053F, -0.9F, -0.3927F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(79, 79).addBox(-3.2F, -0.95F, -0.3935F, 6.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(2.3F, -1.9053F, -0.9F, 0.3927F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(94, 79).addBox(-3.2F, -0.95F, -0.3935F, 6.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(2.3F, -1.9053F, -0.9F, 1.1781F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(109, 79).addBox(-3.2F, -0.95F, -0.3935F, 6.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(2.3F, -1.9053F, -0.9F, 1.9635F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(0, 80).addBox(-3.2F, -0.95F, -0.3935F, 6.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(2.3F, -1.9053F, -0.9F, 2.7489F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(15, 80).addBox(-3.2F, -0.95F, -0.3935F, 6.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(2.3F, -1.9053F, -0.9F, -2.7489F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(30, 81).addBox(-3.2F, -0.95F, -0.3935F, 6.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(2.3F, -1.9053F, -0.9F, -1.9635F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(104, 69).addBox(-4.8F, -0.65F, -0.2692F, 9.6F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(2.3F, -8.487F, 2.9F, -1.1781F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(104, 71).addBox(-4.8F, -0.65F, -0.2692F, 9.6F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(2.3F, -8.487F, 2.9F, -0.3927F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(52, 73).addBox(-4.8F, -0.65F, -0.2692F, 9.6F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(2.3F, -8.487F, 2.9F, 0.3927F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(73, 73).addBox(-4.8F, -0.65F, -0.2692F, 9.6F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(2.3F, -8.487F, 2.9F, 1.1781F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(94, 73).addBox(-4.8F, -0.65F, -0.2692F, 9.6F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(2.3F, -8.487F, 2.9F, 1.9635F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(0, 74).addBox(-4.8F, -0.65F, -0.2692F, 9.6F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(2.3F, -8.487F, 2.9F, 2.7489F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(21, 74).addBox(-4.8F, -0.65F, -0.2692F, 9.6F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(2.3F, -8.487F, 2.9F, -2.7489F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(42, 75).addBox(-4.8F, -0.65F, -0.2692F, 9.6F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(2.3F, -8.487F, 2.9F, -1.9635F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(100, 85).addBox(-1.7F, -0.95F, -0.3935F, 3.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(2.3F, -8.054F, 2.65F, -1.1781F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(109, 85).addBox(-1.7F, -0.95F, -0.3935F, 3.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(2.3F, -8.054F, 2.65F, -0.3927F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(118, 85).addBox(-1.7F, -0.95F, -0.3935F, 3.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(2.3F, -8.054F, 2.65F, 0.3927F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(0, 86).addBox(-1.7F, -0.95F, -0.3935F, 3.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(2.3F, -8.054F, 2.65F, 1.1781F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(9, 86).addBox(-1.7F, -0.95F, -0.3935F, 3.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(2.3F, -8.054F, 2.65F, 1.9635F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(18, 87).addBox(-1.7F, -0.95F, -0.3935F, 3.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(2.3F, -8.054F, 2.65F, 2.7489F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(27, 87).addBox(-1.7F, -0.95F, -0.3935F, 3.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(2.3F, -8.054F, 2.65F, -2.7489F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(36, 87).addBox(-1.7F, -0.95F, -0.3935F, 3.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(2.3F, -8.054F, 2.65F, -1.9635F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(24, 91).addBox(-1.4142F, -0.4F, -0.4F, 2.8284F, 0.8F, 0.8F, NSWDU), PartPose.offsetAndRotation(1.3F, -13.9296F, 6.2732F, -1.5708F, 0.6655F, 1.5708F));
        fork_detail.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(11, 84).addBox(-2.2383F, -0.38F, -0.38F, 4.4766F, 0.76F, 0.76F, CubeDeformation.NONE), PartPose.offsetAndRotation(3.2F, -15.4385F, 7.2598F, -2.6184F, 0.0507F, 2.9633F));
        fork_detail.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(45, 87).addBox(-1.7146F, -0.38F, -0.38F, 3.4293F, 0.76F, 0.76F, CubeDeformation.NONE), PartPose.offsetAndRotation(6.7F, -15.1117F, 8.2258F, -2.4372F, 0.5204F, -2.6339F));
        fork_detail.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(87, 102).addBox(-1.3638F, -0.22F, -0.22F, 2.7276F, 0.44F, 0.44F, NSDU), PartPose.offsetAndRotation(6.0F, -16.8107F, 8.283F, -1.3952F, 0.5706F, 1.9268F));
        fork_detail.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(121, 58).addBox(-0.4874F, -1.5F, -0.35F, 0.9748F, 1.5F, 0.7F, D), PartPose.offsetAndRotation(6.6F, -18.4311F, 9.2763F, -0.5021F, 0.1551F, 0.2743F));
        fork_detail.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(0, 59).addBox(-0.4874F, -1.5F, -0.35F, 0.9748F, 1.5F, 0.7F, D), PartPose.offsetAndRotation(6.6F, -18.4311F, 9.2763F, -0.3272F, 0.4164F, 0.8728F));
        fork_detail.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(4, 61).addBox(-0.4874F, -1.5F, -0.35F, 0.9748F, 1.5F, 0.7F, D), PartPose.offsetAndRotation(6.6F, -18.4311F, 9.2763F, 0.0F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(8, 61).addBox(-0.4874F, -1.5F, -0.35F, 0.9748F, 1.5F, 0.7F, D), PartPose.offsetAndRotation(6.6F, -18.4311F, 9.2763F, 0.3272F, 0.4164F, 2.2688F));
        fork_detail.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(12, 61).addBox(-0.4874F, -1.5F, -0.35F, 0.9748F, 1.5F, 0.7F, D), PartPose.offsetAndRotation(6.6F, -18.4311F, 9.2763F, 0.5021F, 0.1551F, 2.8673F));
        fork_detail.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(16, 61).addBox(-0.4874F, -1.5F, -0.35F, 0.9748F, 1.5F, 0.7F, D), PartPose.offsetAndRotation(6.6F, -18.4311F, 9.2763F, 0.5021F, -0.1551F, -2.8673F));
        fork_detail.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(20, 61).addBox(-0.4874F, -1.5F, -0.35F, 0.9748F, 1.5F, 0.7F, D), PartPose.offsetAndRotation(6.6F, -18.4311F, 9.2763F, 0.3272F, -0.4164F, -2.2688F));
        fork_detail.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(24, 61).addBox(-0.4874F, -1.5F, -0.35F, 0.9748F, 1.5F, 0.7F, D), PartPose.offsetAndRotation(6.6F, -18.4311F, 9.2763F, 0.0F, -0.5236F, -1.5708F));
        fork_detail.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(28, 61).addBox(-0.4874F, -1.5F, -0.35F, 0.9748F, 1.5F, 0.7F, D), PartPose.offsetAndRotation(6.6F, -18.4311F, 9.2763F, -0.3272F, -0.4164F, -0.8728F));
        fork_detail.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(32, 61).addBox(-0.4874F, -1.5F, -0.35F, 0.9748F, 1.5F, 0.7F, D), PartPose.offsetAndRotation(6.6F, -18.4311F, 9.2763F, -0.5021F, -0.1551F, -0.2743F));
        fork_detail.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(45, 81).addBox(-3.2F, -0.95F, -0.3935F, 6.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-2.3F, -1.9053F, -0.9F, -1.1781F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(60, 81).addBox(-3.2F, -0.95F, -0.3935F, 6.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-2.3F, -1.9053F, -0.9F, -0.3927F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(75, 81).addBox(-3.2F, -0.95F, -0.3935F, 6.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-2.3F, -1.9053F, -0.9F, 0.3927F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(90, 81).addBox(-3.2F, -0.95F, -0.3935F, 6.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-2.3F, -1.9053F, -0.9F, 1.1781F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(105, 81).addBox(-3.2F, -0.95F, -0.3935F, 6.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-2.3F, -1.9053F, -0.9F, 1.9635F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(0, 82).addBox(-3.2F, -0.95F, -0.3935F, 6.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-2.3F, -1.9053F, -0.9F, 2.7489F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(15, 82).addBox(-3.2F, -0.95F, -0.3935F, 6.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-2.3F, -1.9053F, -0.9F, -2.7489F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(30, 83).addBox(-3.2F, -0.95F, -0.3935F, 6.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-2.3F, -1.9053F, -0.9F, -1.9635F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(63, 75).addBox(-4.8F, -0.65F, -0.2692F, 9.6F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(-2.3F, -8.487F, 2.9F, -1.1781F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(84, 75).addBox(-4.8F, -0.65F, -0.2692F, 9.6F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(-2.3F, -8.487F, 2.9F, -0.3927F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(105, 75).addBox(-4.8F, -0.65F, -0.2692F, 9.6F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(-2.3F, -8.487F, 2.9F, 0.3927F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(0, 76).addBox(-4.8F, -0.65F, -0.2692F, 9.6F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(-2.3F, -8.487F, 2.9F, 1.1781F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(21, 76).addBox(-4.8F, -0.65F, -0.2692F, 9.6F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(-2.3F, -8.487F, 2.9F, 1.9635F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(42, 77).addBox(-4.8F, -0.65F, -0.2692F, 9.6F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(-2.3F, -8.487F, 2.9F, 2.7489F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(63, 77).addBox(-4.8F, -0.65F, -0.2692F, 9.6F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(-2.3F, -8.487F, 2.9F, -2.7489F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(84, 77).addBox(-4.8F, -0.65F, -0.2692F, 9.6F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(-2.3F, -8.487F, 2.9F, -1.9635F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(54, 87).addBox(-1.7F, -0.95F, -0.3935F, 3.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-2.3F, -8.054F, 2.65F, -1.1781F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(63, 87).addBox(-1.7F, -0.95F, -0.3935F, 3.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-2.3F, -8.054F, 2.65F, -0.3927F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(72, 87).addBox(-1.7F, -0.95F, -0.3935F, 3.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-2.3F, -8.054F, 2.65F, 0.3927F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(81, 87).addBox(-1.7F, -0.95F, -0.3935F, 3.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-2.3F, -8.054F, 2.65F, 1.1781F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(90, 87).addBox(-1.7F, -0.95F, -0.3935F, 3.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-2.3F, -8.054F, 2.65F, 1.9635F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(99, 87).addBox(-1.7F, -0.95F, -0.3935F, 3.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-2.3F, -8.054F, 2.65F, 2.7489F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(108, 87).addBox(-1.7F, -0.95F, -0.3935F, 3.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-2.3F, -8.054F, 2.65F, -2.7489F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(117, 87).addBox(-1.7F, -0.95F, -0.3935F, 3.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-2.3F, -8.054F, 2.65F, -1.9635F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(32, 91).addBox(-1.4142F, -0.4F, -0.4F, 2.8284F, 0.8F, 0.8F, NSWDU), PartPose.offsetAndRotation(-1.3F, -13.9296F, 6.2732F, -1.5708F, 0.6655F, 1.5708F));
        fork_detail.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(22, 85).addBox(-2.2383F, -0.38F, -0.38F, 4.4766F, 0.76F, 0.76F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.2F, -15.4385F, 7.2598F, -0.5232F, 0.0507F, 0.1783F));
        fork_detail.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(0, 88).addBox(-1.7146F, -0.38F, -0.38F, 3.4293F, 0.76F, 0.76F, CubeDeformation.NONE), PartPose.offsetAndRotation(-6.7F, -15.1117F, 8.2258F, -0.7044F, 0.5204F, -0.5077F));
        fork_detail.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(94, 102).addBox(-1.3638F, -0.22F, -0.22F, 2.7276F, 0.44F, 0.44F, NSDU), PartPose.offsetAndRotation(-6.0F, -16.8107F, 8.283F, -1.7464F, 0.5706F, 1.2148F));
        fork_detail.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(36, 61).addBox(-0.4874F, -1.5F, -0.35F, 0.9748F, 1.5F, 0.7F, D), PartPose.offsetAndRotation(-6.6F, -18.4311F, 9.2763F, -0.5021F, 0.1551F, 0.2743F));
        fork_detail.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(40, 61).addBox(-0.4874F, -1.5F, -0.35F, 0.9748F, 1.5F, 0.7F, D), PartPose.offsetAndRotation(-6.6F, -18.4311F, 9.2763F, -0.3272F, 0.4164F, 0.8728F));
        fork_detail.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(44, 61).addBox(-0.4874F, -1.5F, -0.35F, 0.9748F, 1.5F, 0.7F, D), PartPose.offsetAndRotation(-6.6F, -18.4311F, 9.2763F, 0.0F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(48, 61).addBox(-0.4874F, -1.5F, -0.35F, 0.9748F, 1.5F, 0.7F, D), PartPose.offsetAndRotation(-6.6F, -18.4311F, 9.2763F, 0.3272F, 0.4164F, 2.2688F));
        fork_detail.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(52, 61).addBox(-0.4874F, -1.5F, -0.35F, 0.9748F, 1.5F, 0.7F, D), PartPose.offsetAndRotation(-6.6F, -18.4311F, 9.2763F, 0.5021F, 0.1551F, 2.8673F));
        fork_detail.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(56, 61).addBox(-0.4874F, -1.5F, -0.35F, 0.9748F, 1.5F, 0.7F, D), PartPose.offsetAndRotation(-6.6F, -18.4311F, 9.2763F, 0.5021F, -0.1551F, -2.8673F));
        fork_detail.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(60, 61).addBox(-0.4874F, -1.5F, -0.35F, 0.9748F, 1.5F, 0.7F, D), PartPose.offsetAndRotation(-6.6F, -18.4311F, 9.2763F, 0.3272F, -0.4164F, -2.2688F));
        fork_detail.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(64, 61).addBox(-0.4874F, -1.5F, -0.35F, 0.9748F, 1.5F, 0.7F, D), PartPose.offsetAndRotation(-6.6F, -18.4311F, 9.2763F, 0.0F, -0.5236F, -1.5708F));
        fork_detail.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(68, 61).addBox(-0.4874F, -1.5F, -0.35F, 0.9748F, 1.5F, 0.7F, D), PartPose.offsetAndRotation(-6.6F, -18.4311F, 9.2763F, -0.3272F, -0.4164F, -0.8728F));
        fork_detail.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(72, 61).addBox(-0.4874F, -1.5F, -0.35F, 0.9748F, 1.5F, 0.7F, D), PartPose.offsetAndRotation(-6.6F, -18.4311F, 9.2763F, -0.5021F, -0.1551F, -0.2743F));
        fork_detail.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(125, 35).addBox(-0.3753F, -1.3F, -0.65F, 0.7506F, 2.6F, 0.65F, N), PartPose.offsetAndRotation(9.3F, -14.2019F, 9.2017F, -3.1416F, -0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(112, 39).addBox(-0.3753F, -1.3F, -0.65F, 0.7506F, 2.6F, 0.65F, N), PartPose.offsetAndRotation(9.3F, -14.2019F, 9.2017F, -3.1416F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(115, 39).addBox(-0.3753F, -1.3F, -0.65F, 0.7506F, 2.6F, 0.65F, N), PartPose.offsetAndRotation(9.3F, -14.2019F, 9.2017F, 1.5708F, 1.5708F, 0.0F));
        fork_detail.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(118, 39).addBox(-0.3753F, -1.3F, -0.65F, 0.7506F, 2.6F, 0.65F, N), PartPose.offsetAndRotation(9.3F, -14.2019F, 9.2017F, 0.0F, 0.5236F, -1.5708F));
        fork_detail.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(121, 39).addBox(-0.3753F, -1.3F, -0.65F, 0.7506F, 2.6F, 0.65F, N), PartPose.offsetAndRotation(9.3F, -14.2019F, 9.2017F, 0.0F, -0.5236F, -1.5708F));
        fork_detail.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(124, 39).addBox(-0.3753F, -1.3F, -0.65F, 0.7506F, 2.6F, 0.65F, N), PartPose.offsetAndRotation(9.3F, -14.2019F, 9.2017F, -1.5708F, -1.5708F, 0.0F));
        fork_detail.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(42, 99).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(10.8F, -14.2019F, 9.2017F, -1.5708F, -0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(45, 99).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(10.8F, -14.2019F, 9.2017F, -1.5708F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(48, 99).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(10.8F, -14.2019F, 9.2017F, -3.1416F, 1.5708F, 0.0F));
        fork_detail.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(51, 99).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(10.8F, -14.2019F, 9.2017F, 1.5708F, 0.5236F, -1.5708F));
        fork_detail.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(54, 99).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(10.8F, -14.2019F, 9.2017F, 1.5708F, -0.5236F, -1.5708F));
        fork_detail.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(57, 99).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(10.8F, -14.2019F, 9.2017F, 0.0F, -1.5708F, 0.0F));
        fork_detail.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(43, 55).addBox(6.8F, -25.5F, -13.1F, 1.2F, 1.2F, 1.3F, CubeDeformation.NONE)
            .texOffs(48, 55).addBox(-8.0F, -25.5F, -13.1F, 1.2F, 1.2F, 1.3F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 13.5622F, 7.4904F, -0.5236F, 0.0F, 0.0F));
        fork_detail.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(48, 102).addBox(-1.6386F, -0.2F, -0.2F, 3.2772F, 0.4F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(8.8F, -14.647F, 8.1307F, -2.613F, -0.2016F, 3.0595F));
        fork_detail.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(0, 40).addBox(-0.3753F, -1.3F, -0.65F, 0.7506F, 2.6F, 0.65F, N), PartPose.offsetAndRotation(-9.3F, -14.2019F, 9.2017F, -3.1416F, -0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(3, 40).addBox(-0.3753F, -1.3F, -0.65F, 0.7506F, 2.6F, 0.65F, N), PartPose.offsetAndRotation(-9.3F, -14.2019F, 9.2017F, -3.1416F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(6, 40).addBox(-0.3753F, -1.3F, -0.65F, 0.7506F, 2.6F, 0.65F, N), PartPose.offsetAndRotation(-9.3F, -14.2019F, 9.2017F, 1.5708F, 1.5708F, 0.0F));
        fork_detail.addOrReplaceChild("r485", CubeListBuilder.create()
            .texOffs(9, 40).addBox(-0.3753F, -1.3F, -0.65F, 0.7506F, 2.6F, 0.65F, N), PartPose.offsetAndRotation(-9.3F, -14.2019F, 9.2017F, 0.0F, 0.5236F, -1.5708F));
        fork_detail.addOrReplaceChild("r486", CubeListBuilder.create()
            .texOffs(12, 40).addBox(-0.3753F, -1.3F, -0.65F, 0.7506F, 2.6F, 0.65F, N), PartPose.offsetAndRotation(-9.3F, -14.2019F, 9.2017F, 0.0F, -0.5236F, -1.5708F));
        fork_detail.addOrReplaceChild("r487", CubeListBuilder.create()
            .texOffs(15, 40).addBox(-0.3753F, -1.3F, -0.65F, 0.7506F, 2.6F, 0.65F, N), PartPose.offsetAndRotation(-9.3F, -14.2019F, 9.2017F, -1.5708F, -1.5708F, 0.0F));
        fork_detail.addOrReplaceChild("r488", CubeListBuilder.create()
            .texOffs(72, 99).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-10.8F, -14.2019F, 9.2017F, -1.5708F, -0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r489", CubeListBuilder.create()
            .texOffs(75, 99).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-10.8F, -14.2019F, 9.2017F, -1.5708F, 0.5236F, 1.5708F));
        fork_detail.addOrReplaceChild("r490", CubeListBuilder.create()
            .texOffs(78, 99).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-10.8F, -14.2019F, 9.2017F, -3.1416F, 1.5708F, 0.0F));
        fork_detail.addOrReplaceChild("r491", CubeListBuilder.create()
            .texOffs(81, 99).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-10.8F, -14.2019F, 9.2017F, 1.5708F, 0.5236F, -1.5708F));
        fork_detail.addOrReplaceChild("r492", CubeListBuilder.create()
            .texOffs(84, 99).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-10.8F, -14.2019F, 9.2017F, 1.5708F, -0.5236F, -1.5708F));
        fork_detail.addOrReplaceChild("r493", CubeListBuilder.create()
            .texOffs(87, 99).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-10.8F, -14.2019F, 9.2017F, 0.0F, -1.5708F, 0.0F));
        fork_detail.addOrReplaceChild("r494", CubeListBuilder.create()
            .texOffs(56, 102).addBox(-1.6386F, -0.2F, -0.2F, 3.2772F, 0.4F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-8.8F, -14.647F, 8.1307F, -0.5286F, -0.2016F, 0.0821F));
        fork_detail.addOrReplaceChild("r495", CubeListBuilder.create()
            .texOffs(40, 103).addBox(-0.9182F, -7.7F, -0.15F, 1.8363F, 0.7F, 0.3F, NSWDU), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 1.5708F, -0.3979F, -1.5708F));
        fork_detail.addOrReplaceChild("r496", CubeListBuilder.create()
            .texOffs(40, 103).addBox(-0.9182F, -7.7F, -0.15F, 1.8363F, 0.7F, 0.3F, NSDU), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 1.5708F, -0.6353F, -1.5708F));
        fork_detail.addOrReplaceChild("r497", CubeListBuilder.create()
            .texOffs(40, 103).addBox(-0.9182F, -7.7F, -0.15F, 1.8363F, 0.7F, 0.3F, NSDU), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 1.5708F, -0.8727F, -1.5708F));
        fork_detail.addOrReplaceChild("r498", CubeListBuilder.create()
            .texOffs(40, 103).addBox(-0.9182F, -7.7F, -0.15F, 1.8363F, 0.7F, 0.3F, NSDU), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 1.5708F, -1.11F, -1.5708F));
        fork_detail.addOrReplaceChild("r499", CubeListBuilder.create()
            .texOffs(40, 103).addBox(-0.9182F, -7.7F, -0.15F, 1.8363F, 0.7F, 0.3F, NSDU), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 1.5708F, -1.3474F, -1.5708F));
        fork_detail.addOrReplaceChild("r500", CubeListBuilder.create()
            .texOffs(40, 103).addBox(-0.9182F, -7.7F, -0.15F, 1.8363F, 0.7F, 0.3F, NSDU), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, -1.5708F, -1.5568F, 1.5708F));
        fork_detail.addOrReplaceChild("r501", CubeListBuilder.create()
            .texOffs(40, 103).addBox(-0.9182F, -7.7F, -0.15F, 1.8363F, 0.7F, 0.3F, NSDU), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, -1.5708F, -1.3195F, 1.5708F));
        fork_detail.addOrReplaceChild("r502", CubeListBuilder.create()
            .texOffs(40, 103).addBox(-0.9182F, -7.7F, -0.15F, 1.8363F, 0.7F, 0.3F, NSDU), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, -1.5708F, -1.0821F, 1.5708F));
        fork_detail.addOrReplaceChild("r503", CubeListBuilder.create()
            .texOffs(40, 103).addBox(-0.9182F, -7.7F, -0.15F, 1.8363F, 0.7F, 0.3F, NSDU), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, -1.5708F, -0.8447F, 1.5708F));
        fork_detail.addOrReplaceChild("r504", CubeListBuilder.create()
            .texOffs(40, 103).addBox(-0.9182F, -7.7F, -0.15F, 1.8363F, 0.7F, 0.3F, NSEDU), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, -1.5708F, -0.6074F, 1.5708F));
        fork_detail.addOrReplaceChild("r505", CubeListBuilder.create()
            .texOffs(99, 99).addBox(-3.6895F, -0.25F, -0.25F, 7.379F, 0.5F, 0.5F, NSWDU), PartPose.offsetAndRotation(1.95F, -3.3F, 2.0F, 1.5411F, 0.5729F, 1.5547F));
        fork_detail.addOrReplaceChild("r506", CubeListBuilder.create()
            .texOffs(40, 103).addBox(-0.9182F, -7.7F, -0.15F, 1.8363F, 0.7F, 0.3F, NSWU), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 1.5708F, -0.3979F, -1.5708F));
        fork_detail.addOrReplaceChild("r507", CubeListBuilder.create()
            .texOffs(40, 103).addBox(-0.9182F, -7.7F, -0.15F, 1.8363F, 0.7F, 0.3F, NSU), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 1.5708F, -0.6353F, -1.5708F));
        fork_detail.addOrReplaceChild("r508", CubeListBuilder.create()
            .texOffs(40, 103).addBox(-0.9182F, -7.7F, -0.15F, 1.8363F, 0.7F, 0.3F, NSU), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 1.5708F, -0.8727F, -1.5708F));
        fork_detail.addOrReplaceChild("r509", CubeListBuilder.create()
            .texOffs(40, 103).addBox(-0.9182F, -7.7F, -0.15F, 1.8363F, 0.7F, 0.3F, NSU), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 1.5708F, -1.11F, -1.5708F));
        fork_detail.addOrReplaceChild("r510", CubeListBuilder.create()
            .texOffs(40, 103).addBox(-0.9182F, -7.7F, -0.15F, 1.8363F, 0.7F, 0.3F, NSU), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 1.5708F, -1.3474F, -1.5708F));
        fork_detail.addOrReplaceChild("r511", CubeListBuilder.create()
            .texOffs(40, 103).addBox(-0.9182F, -7.7F, -0.15F, 1.8363F, 0.7F, 0.3F, NSU), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, -1.5708F, -1.5568F, 1.5708F));
        fork_detail.addOrReplaceChild("r512", CubeListBuilder.create()
            .texOffs(40, 103).addBox(-0.9182F, -7.7F, -0.15F, 1.8363F, 0.7F, 0.3F, SU), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, -1.5708F, -1.3195F, 1.5708F));
        fork_detail.addOrReplaceChild("r513", CubeListBuilder.create()
            .texOffs(40, 103).addBox(-0.9182F, -7.7F, -0.15F, 1.8363F, 0.7F, 0.3F, NSU), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, -1.5708F, -1.0821F, 1.5708F));
        fork_detail.addOrReplaceChild("r514", CubeListBuilder.create()
            .texOffs(40, 103).addBox(-0.9182F, -7.7F, -0.15F, 1.8363F, 0.7F, 0.3F, NSU), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, -1.5708F, -0.8447F, 1.5708F));
        fork_detail.addOrReplaceChild("r515", CubeListBuilder.create()
            .texOffs(40, 103).addBox(-0.9182F, -7.7F, -0.15F, 1.8363F, 0.7F, 0.3F, NSEU), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, -1.5708F, -0.6074F, 1.5708F));
        fork_detail.addOrReplaceChild("r516", CubeListBuilder.create()
            .texOffs(99, 100).addBox(-3.6895F, -0.25F, -0.25F, 7.379F, 0.5F, 0.5F, NSWDU), PartPose.offsetAndRotation(-1.95F, -3.3F, 2.0F, 1.6005F, 0.5729F, 1.5869F));
        PartDefinition wheel_fl = fork.addOrReplaceChild("wheel_fl", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r517", CubeListBuilder.create()
            .texOffs(90, 39).addBox(-1.058F, -1.3F, -6.68F, 2.116F, 2.6F, 0.78F, NSWDU)
            .texOffs(0, 53).addBox(-1.1087F, -0.754F, -7.0F, 2.2174F, 1.508F, 0.5F, DU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r518", CubeListBuilder.create()
            .texOffs(90, 39).addBox(-1.058F, -1.3F, -6.68F, 2.116F, 2.6F, 0.78F, NSWDU)
            .texOffs(0, 53).addBox(-1.1087F, -0.754F, -7.0F, 2.2174F, 1.508F, 0.5F, DU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r519", CubeListBuilder.create()
            .texOffs(90, 39).addBox(-1.058F, -1.3F, -6.68F, 2.116F, 2.6F, 0.78F, NSDU)
            .texOffs(0, 53).addBox(-1.1087F, -0.754F, -7.0F, 2.2174F, 1.508F, 0.5F, DU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
    }

    private static void fork2(PartDefinition root) {
        PartDefinition wheel_fl = root.getChild("fork").getChild("wheel_fl");
        wheel_fl.addOrReplaceChild("r520", CubeListBuilder.create()
            .texOffs(90, 39).addBox(-1.058F, -1.3F, -6.68F, 2.116F, 2.6F, 0.78F, NSWDU)
            .texOffs(0, 53).addBox(-1.1087F, -0.754F, -7.0F, 2.2174F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r521", CubeListBuilder.create()
            .texOffs(90, 39).addBox(-1.058F, -1.3F, -6.68F, 2.116F, 2.6F, 0.78F, NSWDU)
            .texOffs(0, 53).addBox(-1.1087F, -0.754F, -7.0F, 2.2174F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r522", CubeListBuilder.create()
            .texOffs(90, 39).addBox(-1.058F, -1.3F, -6.68F, 2.116F, 2.6F, 0.78F, NSWDU)
            .texOffs(0, 53).addBox(-1.1087F, -0.754F, -7.0F, 2.2174F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r523", CubeListBuilder.create()
            .texOffs(90, 39).addBox(-1.058F, -1.3F, -6.68F, 2.116F, 2.6F, 0.78F, NSWDU)
            .texOffs(0, 53).addBox(-1.1087F, -0.754F, -7.0F, 2.2174F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r524", CubeListBuilder.create()
            .texOffs(90, 39).addBox(-1.058F, -1.3F, -6.68F, 2.116F, 2.6F, 0.78F, NSWDU)
            .texOffs(0, 53).addBox(-1.1087F, -0.754F, -7.0F, 2.2174F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r525", CubeListBuilder.create()
            .texOffs(90, 39).addBox(-1.058F, -1.3F, -6.68F, 2.116F, 2.6F, 0.78F, NSWDU)
            .texOffs(0, 53).addBox(-1.1087F, -0.754F, -7.0F, 2.2174F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r526", CubeListBuilder.create()
            .texOffs(90, 39).addBox(-1.058F, -1.3F, -6.68F, 2.116F, 2.6F, 0.78F, NSWDU)
            .texOffs(0, 53).addBox(-1.1087F, -0.754F, -7.0F, 2.2174F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r527", CubeListBuilder.create()
            .texOffs(90, 39).addBox(-1.058F, -1.3F, -6.68F, 2.116F, 2.6F, 0.78F, NSWDU)
            .texOffs(0, 53).addBox(-1.1087F, -0.754F, -7.0F, 2.2174F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r528", CubeListBuilder.create()
            .texOffs(90, 39).addBox(-1.058F, -1.3F, -6.68F, 2.116F, 2.6F, 0.78F, NSWDU)
            .texOffs(0, 53).addBox(-1.1087F, -0.754F, -7.0F, 2.2174F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r529", CubeListBuilder.create()
            .texOffs(90, 39).addBox(-1.058F, -1.3F, -6.68F, 2.116F, 2.6F, 0.78F, NSWDU)
            .texOffs(0, 53).addBox(-1.1087F, -0.754F, -7.0F, 2.2174F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r530", CubeListBuilder.create()
            .texOffs(90, 39).addBox(-1.058F, -1.3F, -6.68F, 2.116F, 2.6F, 0.78F, NSWDU)
            .texOffs(0, 53).addBox(-1.1087F, -0.754F, -7.0F, 2.2174F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r531", CubeListBuilder.create()
            .texOffs(90, 39).addBox(-1.058F, -1.3F, -6.68F, 2.116F, 2.6F, 0.78F, NSWDU)
            .texOffs(0, 53).addBox(-1.1087F, -0.754F, -7.0F, 2.2174F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r532", CubeListBuilder.create()
            .texOffs(90, 39).addBox(-1.058F, -1.3F, -6.68F, 2.116F, 2.6F, 0.78F, NSWDU)
            .texOffs(0, 53).addBox(-1.1087F, -0.754F, -7.0F, 2.2174F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r533", CubeListBuilder.create()
            .texOffs(90, 39).addBox(-1.058F, -1.3F, -6.68F, 2.116F, 2.6F, 0.78F, NSWDU)
            .texOffs(0, 53).addBox(-1.1087F, -0.754F, -7.0F, 2.2174F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r534", CubeListBuilder.create()
            .texOffs(90, 39).addBox(-1.058F, -1.3F, -6.68F, 2.116F, 2.6F, 0.78F, NSWDU)
            .texOffs(0, 53).addBox(-1.1087F, -0.754F, -7.0F, 2.2174F, 1.508F, 0.5F, DU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r535", CubeListBuilder.create()
            .texOffs(90, 39).addBox(-1.058F, -1.3F, -6.68F, 2.116F, 2.6F, 0.78F, NSWDU)
            .texOffs(0, 53).addBox(-1.1087F, -0.754F, -7.0F, 2.2174F, 1.508F, 0.5F, DU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r536", CubeListBuilder.create()
            .texOffs(90, 39).addBox(-1.058F, -1.3F, -6.68F, 2.116F, 2.6F, 0.78F, NSWDU)
            .texOffs(0, 53).addBox(-1.1087F, -0.754F, -7.0F, 2.2174F, 1.508F, 0.5F, DU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r537", CubeListBuilder.create()
            .texOffs(100, 49).addBox(-1.1412F, -5.0F, -0.806F, 2.2824F, 0.65F, 1.612F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -1.3464F, 1.5708F));
        wheel_fl.addOrReplaceChild("r538", CubeListBuilder.create()
            .texOffs(100, 49).addBox(-1.1412F, -5.0F, -0.806F, 2.2824F, 0.65F, 1.612F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.8976F, 1.5708F));
        wheel_fl.addOrReplaceChild("r539", CubeListBuilder.create()
            .texOffs(100, 49).addBox(-1.1412F, -5.0F, -0.806F, 2.2824F, 0.65F, 1.612F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.4488F, 1.5708F));
        wheel_fl.addOrReplaceChild("r540", CubeListBuilder.create()
            .texOffs(100, 49).addBox(-1.1412F, -5.0F, -0.806F, 2.2824F, 0.65F, 1.612F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 1.5708F));
        wheel_fl.addOrReplaceChild("r541", CubeListBuilder.create()
            .texOffs(100, 49).addBox(-1.1412F, -5.0F, -0.806F, 2.2824F, 0.65F, 1.612F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.4488F, 1.5708F));
        wheel_fl.addOrReplaceChild("r542", CubeListBuilder.create()
            .texOffs(100, 49).addBox(-1.1412F, -5.0F, -0.806F, 2.2824F, 0.65F, 1.612F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.8976F, 1.5708F));
        wheel_fl.addOrReplaceChild("r543", CubeListBuilder.create()
            .texOffs(100, 49).addBox(-1.1412F, -5.0F, -0.806F, 2.2824F, 0.65F, 1.612F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 1.3464F, 1.5708F));
        wheel_fl.addOrReplaceChild("r544", CubeListBuilder.create()
            .texOffs(100, 49).addBox(-1.1412F, -5.0F, -0.806F, 2.2824F, 0.65F, 1.612F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 1.3464F, -1.5708F));
        wheel_fl.addOrReplaceChild("r545", CubeListBuilder.create()
            .texOffs(100, 49).addBox(-1.1412F, -5.0F, -0.806F, 2.2824F, 0.65F, 1.612F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.8976F, -1.5708F));
        wheel_fl.addOrReplaceChild("r546", CubeListBuilder.create()
            .texOffs(100, 49).addBox(-1.1412F, -5.0F, -0.806F, 2.2824F, 0.65F, 1.612F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.4488F, -1.5708F));
        wheel_fl.addOrReplaceChild("r547", CubeListBuilder.create()
            .texOffs(100, 49).addBox(-1.1412F, -5.0F, -0.806F, 2.2824F, 0.65F, 1.612F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, -1.5708F));
        wheel_fl.addOrReplaceChild("r548", CubeListBuilder.create()
            .texOffs(100, 49).addBox(-1.1412F, -5.0F, -0.806F, 2.2824F, 0.65F, 1.612F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.4488F, -1.5708F));
        wheel_fl.addOrReplaceChild("r549", CubeListBuilder.create()
            .texOffs(100, 49).addBox(-1.1412F, -5.0F, -0.806F, 2.2824F, 0.65F, 1.612F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.8976F, -1.5708F));
        wheel_fl.addOrReplaceChild("r550", CubeListBuilder.create()
            .texOffs(100, 49).addBox(-1.1412F, -5.0F, -0.806F, 2.2824F, 0.65F, 1.612F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -1.3464F, -1.5708F));
        wheel_fl.addOrReplaceChild("r551", CubeListBuilder.create()
            .texOffs(55, 58).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(1.17F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r552", CubeListBuilder.create()
            .texOffs(55, 58).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-1.17F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r553", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-6.75F, -6.75F, 0.0F, 13.5F, 13.5F, 0.0F, N), PartPose.offsetAndRotation(1.32F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r554", CubeListBuilder.create()
            .texOffs(81, 10).addBox(-4.75F, -4.75F, 0.0F, 9.5F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(0.468F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r555", CubeListBuilder.create()
            .texOffs(97, 20).addBox(-2.75F, -2.75F, 0.0F, 5.5F, 5.5F, 0.0F, N), PartPose.offsetAndRotation(1.118F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r556", CubeListBuilder.create()
            .texOffs(6, 55).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(1.058F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r557", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-6.75F, -6.75F, 0.0F, 13.5F, 13.5F, 0.0F, N), PartPose.offsetAndRotation(-1.32F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r558", CubeListBuilder.create()
            .texOffs(81, 10).addBox(-4.75F, -4.75F, 0.0F, 9.5F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(-0.468F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r559", CubeListBuilder.create()
            .texOffs(97, 20).addBox(-2.75F, -2.75F, 0.0F, 5.5F, 5.5F, 0.0F, N), PartPose.offsetAndRotation(-1.118F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r560", CubeListBuilder.create()
            .texOffs(6, 55).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-1.058F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        PartDefinition wheel_fl_detail = wheel_fl.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        wheel_fl_detail.addOrReplaceChild("r561", CubeListBuilder.create()
            .texOffs(98, 52).addBox(-1.17F, -1.176F, -0.4871F, 2.34F, 1.176F, 0.9742F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        wheel_fl_detail.addOrReplaceChild("r562", CubeListBuilder.create()
            .texOffs(98, 52).addBox(-1.17F, -1.176F, -0.4871F, 2.34F, 1.176F, 0.9742F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        wheel_fl_detail.addOrReplaceChild("r563", CubeListBuilder.create()
            .texOffs(98, 52).addBox(-1.17F, -1.176F, -0.4871F, 2.34F, 1.176F, 0.9742F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        wheel_fl_detail.addOrReplaceChild("r564", CubeListBuilder.create()
            .texOffs(98, 52).addBox(-1.17F, -1.176F, -0.4871F, 2.34F, 1.176F, 0.9742F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        wheel_fl_detail.addOrReplaceChild("r565", CubeListBuilder.create()
            .texOffs(98, 52).addBox(-1.17F, -1.176F, -0.4871F, 2.34F, 1.176F, 0.9742F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        wheel_fl_detail.addOrReplaceChild("r566", CubeListBuilder.create()
            .texOffs(98, 52).addBox(-1.17F, -1.176F, -0.4871F, 2.34F, 1.176F, 0.9742F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        wheel_fl_detail.addOrReplaceChild("r567", CubeListBuilder.create()
            .texOffs(98, 52).addBox(-1.17F, -1.176F, -0.4871F, 2.34F, 1.176F, 0.9742F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        wheel_fl_detail.addOrReplaceChild("r568", CubeListBuilder.create()
            .texOffs(98, 52).addBox(-1.17F, -1.176F, -0.4871F, 2.34F, 1.176F, 0.9742F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        wheel_fl_detail.addOrReplaceChild("r569", CubeListBuilder.create()
            .texOffs(18, 40).addBox(-0.2829F, -1.65F, -0.49F, 0.5658F, 3.3F, 0.49F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0472F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r570", CubeListBuilder.create()
            .texOffs(18, 40).addBox(-0.2829F, -1.65F, -0.49F, 0.5658F, 3.3F, 0.49F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r571", CubeListBuilder.create()
            .texOffs(18, 40).addBox(-0.2829F, -1.65F, -0.49F, 0.5658F, 3.3F, 0.49F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0472F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r572", CubeListBuilder.create()
            .texOffs(18, 40).addBox(-0.2829F, -1.65F, -0.49F, 0.5658F, 3.3F, 0.49F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0472F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r573", CubeListBuilder.create()
            .texOffs(18, 40).addBox(-0.2829F, -1.65F, -0.49F, 0.5658F, 3.3F, 0.49F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5708F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create(), PartPose.offset(0.0F, 18.0F, 13.0F));
        wheel_rl.addOrReplaceChild("r574", CubeListBuilder.create()
            .texOffs(122, 26).addBox(-1.0015F, -2.0F, -5.68F, 2.0031F, 4.0F, 0.78F, NSWDU)
            .texOffs(12, 55).addBox(-1.058F, -1.16F, -6.0F, 2.1159F, 2.32F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r575", CubeListBuilder.create()
            .texOffs(122, 26).addBox(-1.0015F, -2.0F, -5.68F, 2.0031F, 4.0F, 0.78F, NSWDU)
            .texOffs(12, 55).addBox(-1.058F, -1.16F, -6.0F, 2.1159F, 2.32F, 0.5F, NDU)
            .texOffs(126, 10).addBox(-0.2286F, -2.35F, -0.396F, 0.4573F, 4.7F, 0.396F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0472F, 1.5708F));
        wheel_rl.addOrReplaceChild("r576", CubeListBuilder.create()
            .texOffs(122, 26).addBox(-1.0015F, -2.0F, -5.68F, 2.0031F, 4.0F, 0.78F, NSWDU)
            .texOffs(12, 55).addBox(-1.058F, -1.16F, -6.0F, 2.1159F, 2.32F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.6981F, 1.5708F));
        wheel_rl.addOrReplaceChild("r577", CubeListBuilder.create()
            .texOffs(122, 26).addBox(-1.0015F, -2.0F, -5.68F, 2.0031F, 4.0F, 0.78F, NSWDU)
            .texOffs(12, 55).addBox(-1.058F, -1.16F, -6.0F, 2.1159F, 2.32F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.3491F, 1.5708F));
        wheel_rl.addOrReplaceChild("r578", CubeListBuilder.create()
            .texOffs(122, 26).addBox(-1.0015F, -2.0F, -5.68F, 2.0031F, 4.0F, 0.78F, NSWDU)
            .texOffs(12, 55).addBox(-1.058F, -1.16F, -6.0F, 2.1159F, 2.32F, 0.5F, NDU)
            .texOffs(96, 39).addBox(-0.9267F, -1.24F, -4.06F, 1.8533F, 2.48F, 0.65F, SDU)
            .texOffs(126, 10).addBox(-0.2286F, -2.35F, -0.396F, 0.4573F, 4.7F, 0.396F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 1.5708F));
        wheel_rl.addOrReplaceChild("r579", CubeListBuilder.create()
            .texOffs(122, 26).addBox(-1.0015F, -2.0F, -5.68F, 2.0031F, 4.0F, 0.78F, NSWDU)
            .texOffs(12, 55).addBox(-1.058F, -1.16F, -6.0F, 2.1159F, 2.32F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.3491F, 1.5708F));
        wheel_rl.addOrReplaceChild("r580", CubeListBuilder.create()
            .texOffs(122, 26).addBox(-1.0015F, -2.0F, -5.68F, 2.0031F, 4.0F, 0.78F, NSWDU)
            .texOffs(12, 55).addBox(-1.058F, -1.16F, -6.0F, 2.1159F, 2.32F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.6981F, 1.5708F));
        wheel_rl.addOrReplaceChild("r581", CubeListBuilder.create()
            .texOffs(122, 26).addBox(-1.0015F, -2.0F, -5.68F, 2.0031F, 4.0F, 0.78F, NSWDU)
            .texOffs(12, 55).addBox(-1.058F, -1.16F, -6.0F, 2.1159F, 2.32F, 0.5F, NDU)
            .texOffs(126, 10).addBox(-0.2286F, -2.35F, -0.396F, 0.4573F, 4.7F, 0.396F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0472F, 1.5708F));
        wheel_rl.addOrReplaceChild("r582", CubeListBuilder.create()
            .texOffs(122, 26).addBox(-1.0015F, -2.0F, -5.68F, 2.0031F, 4.0F, 0.78F, NSWDU)
            .texOffs(12, 55).addBox(-1.058F, -1.16F, -6.0F, 2.1159F, 2.32F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r583", CubeListBuilder.create()
            .texOffs(122, 26).addBox(-1.0015F, -2.0F, -5.68F, 2.0031F, 4.0F, 0.78F, NSWDU)
            .texOffs(12, 55).addBox(-1.058F, -1.16F, -6.0F, 2.1159F, 2.32F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r584", CubeListBuilder.create()
            .texOffs(122, 26).addBox(-1.0015F, -2.0F, -5.68F, 2.0031F, 4.0F, 0.78F, NSWDU)
            .texOffs(12, 55).addBox(-1.058F, -1.16F, -6.0F, 2.1159F, 2.32F, 0.5F, NDU)
            .texOffs(126, 10).addBox(-0.2286F, -2.35F, -0.396F, 0.4573F, 4.7F, 0.396F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0472F, -1.5708F));
        wheel_rl.addOrReplaceChild("r585", CubeListBuilder.create()
            .texOffs(122, 26).addBox(-1.0015F, -2.0F, -5.68F, 2.0031F, 4.0F, 0.78F, NSWDU)
            .texOffs(12, 55).addBox(-1.058F, -1.16F, -6.0F, 2.1159F, 2.32F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.6981F, -1.5708F));
        wheel_rl.addOrReplaceChild("r586", CubeListBuilder.create()
            .texOffs(122, 26).addBox(-1.0015F, -2.0F, -5.68F, 2.0031F, 4.0F, 0.78F, NSWDU)
            .texOffs(12, 55).addBox(-1.058F, -1.16F, -6.0F, 2.1159F, 2.32F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.3491F, -1.5708F));
        wheel_rl.addOrReplaceChild("r587", CubeListBuilder.create()
            .texOffs(122, 26).addBox(-1.0015F, -2.0F, -5.68F, 2.0031F, 4.0F, 0.78F, NSWDU)
            .texOffs(12, 55).addBox(-1.058F, -1.16F, -6.0F, 2.1159F, 2.32F, 0.5F, NDU)
            .texOffs(96, 39).addBox(-0.9267F, -1.24F, -4.06F, 1.8533F, 2.48F, 0.65F, SDU)
            .texOffs(126, 10).addBox(-0.2286F, -2.35F, -0.396F, 0.4573F, 4.7F, 0.396F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5708F));
        wheel_rl.addOrReplaceChild("r588", CubeListBuilder.create()
            .texOffs(122, 26).addBox(-1.0015F, -2.0F, -5.68F, 2.0031F, 4.0F, 0.78F, NSWDU)
            .texOffs(12, 55).addBox(-1.058F, -1.16F, -6.0F, 2.1159F, 2.32F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.3491F, -1.5708F));
        wheel_rl.addOrReplaceChild("r589", CubeListBuilder.create()
            .texOffs(122, 26).addBox(-1.0015F, -2.0F, -5.68F, 2.0031F, 4.0F, 0.78F, NSWDU)
            .texOffs(12, 55).addBox(-1.058F, -1.16F, -6.0F, 2.1159F, 2.32F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.6981F, -1.5708F));
        wheel_rl.addOrReplaceChild("r590", CubeListBuilder.create()
            .texOffs(122, 26).addBox(-1.0015F, -2.0F, -5.68F, 2.0031F, 4.0F, 0.78F, NSWDU)
            .texOffs(12, 55).addBox(-1.058F, -1.16F, -6.0F, 2.1159F, 2.32F, 0.5F, NDU)
            .texOffs(126, 10).addBox(-0.2286F, -2.35F, -0.396F, 0.4573F, 4.7F, 0.396F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0472F, -1.5708F));
        wheel_rl.addOrReplaceChild("r591", CubeListBuilder.create()
            .texOffs(122, 26).addBox(-1.0015F, -2.0F, -5.68F, 2.0031F, 4.0F, 0.78F, NSWDU)
            .texOffs(12, 55).addBox(-1.058F, -1.16F, -6.0F, 2.1159F, 2.32F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r592", CubeListBuilder.create()
            .texOffs(96, 39).addBox(-0.9267F, -1.24F, -4.06F, 1.8533F, 2.48F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3464F, 1.5708F));
        wheel_rl.addOrReplaceChild("r593", CubeListBuilder.create()
            .texOffs(96, 39).addBox(-0.9267F, -1.24F, -4.06F, 1.8533F, 2.48F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.8976F, 1.5708F));
        wheel_rl.addOrReplaceChild("r594", CubeListBuilder.create()
            .texOffs(96, 39).addBox(-0.9267F, -1.24F, -4.06F, 1.8533F, 2.48F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4488F, 1.5708F));
        wheel_rl.addOrReplaceChild("r595", CubeListBuilder.create()
            .texOffs(96, 39).addBox(-0.9267F, -1.24F, -4.06F, 1.8533F, 2.48F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4488F, 1.5708F));
        wheel_rl.addOrReplaceChild("r596", CubeListBuilder.create()
            .texOffs(96, 39).addBox(-0.9267F, -1.24F, -4.06F, 1.8533F, 2.48F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.8976F, 1.5708F));
        wheel_rl.addOrReplaceChild("r597", CubeListBuilder.create()
            .texOffs(96, 39).addBox(-0.9267F, -1.24F, -4.06F, 1.8533F, 2.48F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3464F, 1.5708F));
        wheel_rl.addOrReplaceChild("r598", CubeListBuilder.create()
            .texOffs(96, 39).addBox(-0.9267F, -1.24F, -4.06F, 1.8533F, 2.48F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3464F, -1.5708F));
        wheel_rl.addOrReplaceChild("r599", CubeListBuilder.create()
            .texOffs(96, 39).addBox(-0.9267F, -1.24F, -4.06F, 1.8533F, 2.48F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.8976F, -1.5708F));
        wheel_rl.addOrReplaceChild("r600", CubeListBuilder.create()
            .texOffs(96, 39).addBox(-0.9267F, -1.24F, -4.06F, 1.8533F, 2.48F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4488F, -1.5708F));
        wheel_rl.addOrReplaceChild("r601", CubeListBuilder.create()
            .texOffs(96, 39).addBox(-0.9267F, -1.24F, -4.06F, 1.8533F, 2.48F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4488F, -1.5708F));
        wheel_rl.addOrReplaceChild("r602", CubeListBuilder.create()
            .texOffs(96, 39).addBox(-0.9267F, -1.24F, -4.06F, 1.8533F, 2.48F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.8976F, -1.5708F));
        wheel_rl.addOrReplaceChild("r603", CubeListBuilder.create()
            .texOffs(96, 39).addBox(-0.9267F, -1.24F, -4.06F, 1.8533F, 2.48F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3464F, -1.5708F));
        wheel_rl.addOrReplaceChild("r604", CubeListBuilder.create()
            .texOffs(81, 89).addBox(-1.8F, -0.9504F, -0.3937F, 3.6F, 0.9504F, 0.7873F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r605", CubeListBuilder.create()
            .texOffs(81, 89).addBox(-1.8F, -0.9504F, -0.3937F, 3.6F, 0.9504F, 0.7873F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r606", CubeListBuilder.create()
            .texOffs(81, 89).addBox(-1.8F, -0.9504F, -0.3937F, 3.6F, 0.9504F, 0.7873F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r607", CubeListBuilder.create()
            .texOffs(81, 89).addBox(-1.8F, -0.9504F, -0.3937F, 3.6F, 0.9504F, 0.7873F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r608", CubeListBuilder.create()
            .texOffs(81, 89).addBox(-1.8F, -0.9504F, -0.3937F, 3.6F, 0.9504F, 0.7873F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r609", CubeListBuilder.create()
            .texOffs(81, 89).addBox(-1.8F, -0.9504F, -0.3937F, 3.6F, 0.9504F, 0.7873F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r610", CubeListBuilder.create()
            .texOffs(81, 89).addBox(-1.8F, -0.9504F, -0.3937F, 3.6F, 0.9504F, 0.7873F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r611", CubeListBuilder.create()
            .texOffs(81, 89).addBox(-1.8F, -0.9504F, -0.3937F, 3.6F, 0.9504F, 0.7873F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r612", CubeListBuilder.create()
            .texOffs(80, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r613", CubeListBuilder.create()
            .texOffs(80, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r614", CubeListBuilder.create()
            .texOffs(78, 103).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(2.35F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r615", CubeListBuilder.create()
            .texOffs(78, 103).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(-2.35F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r616", CubeListBuilder.create()
            .texOffs(58, 0).addBox(-5.75F, -5.75F, 0.0F, 11.5F, 11.5F, 0.0F, N), PartPose.offsetAndRotation(2.02F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r617", CubeListBuilder.create()
            .texOffs(61, 12).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(0.72F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r618", CubeListBuilder.create()
            .texOffs(24, 27).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(1.72F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r619", CubeListBuilder.create()
            .texOffs(60, 58).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(1.66F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r620", CubeListBuilder.create()
            .texOffs(58, 0).addBox(-5.75F, -5.75F, 0.0F, 11.5F, 11.5F, 0.0F, N), PartPose.offsetAndRotation(-2.02F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r621", CubeListBuilder.create()
            .texOffs(61, 12).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-0.72F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
    }
}
