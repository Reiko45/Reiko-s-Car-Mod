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
 * Scooter: the same model as {@code blockbench/scooter.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/scooter.png}, by {@code tools/models/build.py scooter}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class ScooterModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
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

    private ScooterModel() {
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        body(root);
        trim(root);
        signalL(root);
        signalR(root);
        lights(root);
        fork(root);
        fork2(root);
        wheelRl(root);
        return LayerDefinition.create(mesh, 128, 64);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(39, 21).addBox(-3.0F, -9.0F, 0.8F, 6.0F, 3.0F, 0.0F, N)
            .texOffs(51, 21).addBox(-2.9F, -11.2F, 0.8F, 5.8F, 2.2F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(61, 15).addBox(-6.331F, -1.3039F, 0.0F, 13.0F, 2.6077F, 0.06F, NS), PartPose.offsetAndRotation(1.3F, -10.9624F, -7.6595F, 0.0768F, -0.1745F, -1.5708F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(88, 15).addBox(-6.331F, -1.3039F, 0.0F, 13.0F, 2.6077F, 0.06F, NS), PartPose.offsetAndRotation(-1.3F, -10.9624F, -7.6595F, -0.0768F, -0.1745F, -1.5708F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(0, 16).addBox(-5.802F, -1.118F, 0.0F, 12.324F, 2.2361F, 0.06F, NS), PartPose.offsetAndRotation(3.6F, -10.3373F, -7.1604F, 0.4636F, -0.1745F, -1.5708F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(25, 16).addBox(-5.802F, -1.118F, 0.0F, 12.324F, 2.2361F, 0.06F, NS), PartPose.offsetAndRotation(-3.6F, -10.3373F, -7.1604F, -0.4636F, -0.1745F, -1.5708F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(53, 33).addBox(-5.2688F, -0.7826F, 0.0F, 10.884F, 1.5652F, 0.06F, NS), PartPose.offsetAndRotation(4.95F, -9.6038F, -6.0713F, 1.1071F, -0.1745F, -1.5708F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(75, 33).addBox(-5.2687F, -0.7826F, 0.0F, 10.884F, 1.5652F, 0.06F, NS), PartPose.offsetAndRotation(-4.95F, -9.6038F, -6.0713F, -1.1071F, -0.1745F, -1.5708F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-1.5F, -15.4F, -9.8F, 3.0F, 8.4F, 1.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 1.3132F, -0.9898F, -0.1745F, 0.0F, 0.0F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(96, 6).addBox(-5.1F, -2.3005F, 0.0F, 10.2F, 4.6011F, 0.0F, N), PartPose.offsetAndRotation(-2.3F, -5.05F, -3.1F, 1.5925F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(59, 7).addBox(-5.1F, -2.3005F, 0.0F, 10.2F, 4.6011F, 0.0F, N), PartPose.offsetAndRotation(2.3F, -5.05F, -3.1F, 1.5491F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(26, 43).addBox(-1.9143F, -0.7701F, 0.0F, 3.7838F, 1.7081F, 0.0F, N), PartPose.offsetAndRotation(-2.9F, -5.7F, 2.4F, 1.3394F, 1.2625F, 0.8308F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(34, 43).addBox(-1.8695F, -0.7701F, 0.0F, 3.7838F, 1.7081F, 0.0F, N), PartPose.offsetAndRotation(2.9F, -5.7F, 2.4F, 1.3394F, -1.2625F, -0.8308F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(108, 24).addBox(-1.9768F, -1.5058F, 0.0F, 3.9855F, 2.9191F, 0.0F, N), PartPose.offsetAndRotation(-3.225F, -7.85F, 2.4F, 0.8969F, 1.2783F, 0.9697F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(116, 24).addBox(-2.0087F, -1.5058F, 0.0F, 3.9855F, 2.9191F, 0.0F, N), PartPose.offsetAndRotation(3.225F, -7.85F, 2.4F, 0.8969F, -1.2783F, -0.9697F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(0, 25).addBox(-1.7547F, -1.1373F, 0.0F, 3.5416F, 2.2273F, 0.0F, N), PartPose.offsetAndRotation(-2.825F, -10.35F, 2.4F, 0.7092F, 1.3732F, 1.0191F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(8, 25).addBox(-1.7869F, -1.1373F, 0.0F, 3.5416F, 2.2273F, 0.0F, N), PartPose.offsetAndRotation(2.825F, -10.35F, 2.4F, 0.7092F, -1.3732F, -1.0191F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(72, 27).addBox(-1.6805F, -1.3518F, 0.0F, 3.3549F, 2.6041F, 0.0F, N), PartPose.offsetAndRotation(-1.25F, -11.5F, 2.4F, -0.3872F, 1.4342F, 1.1005F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(79, 27).addBox(-1.6744F, -1.3518F, 0.0F, 3.3549F, 2.6041F, 0.0F, N), PartPose.offsetAndRotation(1.25F, -11.5F, 2.4F, -0.3872F, -1.4342F, -1.1005F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(115, 37).addBox(-3.184F, -0.9614F, 0.0F, 6.4118F, 1.7543F, 0.0F, N), PartPose.offsetAndRotation(-3.1F, -6.6F, 7.0F, 2.1867F, 1.3489F, 1.6559F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(90, 39).addBox(-3.2278F, -0.9614F, 0.0F, 6.4118F, 1.7543F, 0.0F, N), PartPose.offsetAndRotation(3.1F, -6.6F, 7.0F, 2.1867F, -1.3489F, -1.6559F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(115, 15).addBox(-3.1779F, -1.5806F, 0.0F, 6.4213F, 2.7679F, 0.0F, N), PartPose.offsetAndRotation(-3.4F, -8.5F, 7.0F, 1.7193F, 1.4017F, 1.8004F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(80, 18).addBox(-3.2434F, -1.5806F, 0.0F, 6.4213F, 2.7679F, 0.0F, N), PartPose.offsetAndRotation(3.4F, -8.5F, 7.0F, 1.7193F, -1.4017F, -1.8004F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(93, 18).addBox(-3.0141F, -0.9847F, 0.0F, 6.0339F, 2.1522F, 0.0F, N), PartPose.offsetAndRotation(-2.9F, -10.6F, 7.0F, -2.6349F, 1.536F, -2.2164F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(106, 18).addBox(-3.0197F, -0.9847F, 0.0F, 6.0339F, 2.1522F, 0.0F, N), PartPose.offsetAndRotation(2.9F, -10.6F, 7.0F, -2.6349F, -1.536F, 2.2164F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(0, 19).addBox(-3.0416F, -1.2534F, 0.0F, 6.0799F, 2.6064F, 0.0F, N), PartPose.offsetAndRotation(-1.25F, -11.6F, 7.0F, -2.4179F, -1.5247F, 0.7667F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(13, 19).addBox(-3.0383F, -1.2534F, 0.0F, 6.0799F, 2.6064F, 0.0F, N), PartPose.offsetAndRotation(1.25F, -11.6F, 7.0F, -2.4179F, 1.5247F, -0.7667F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(30, 41).addBox(-2.3179F, -1.2286F, 0.0F, 4.7407F, 1.9657F, 0.0F, N), PartPose.offsetAndRotation(-2.575F, -8.95F, 12.1F, 2.5865F, 1.1862F, 2.6516F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(40, 41).addBox(-2.4228F, -1.2286F, 0.0F, 4.7407F, 1.9657F, 0.0F, N), PartPose.offsetAndRotation(2.575F, -8.95F, 12.1F, 2.5865F, -1.1862F, -2.6516F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(50, 41).addBox(-2.2202F, -0.6935F, 0.0F, 4.5003F, 1.78F, 0.0F, N), PartPose.offsetAndRotation(-2.15F, -10.3F, 12.1F, -2.9728F, 1.2387F, -2.4351F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(60, 41).addBox(-2.2801F, -0.6935F, 0.0F, 4.5003F, 1.78F, 0.0F, N), PartPose.offsetAndRotation(2.15F, -10.3F, 12.1F, -2.9728F, -1.2387F, 2.4351F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(63, 21).addBox(-2.459F, -0.8787F, 0.0F, 4.7583F, 2.3322F, 0.0F, N), PartPose.offsetAndRotation(-0.9F, -11.0F, 12.1F, -2.3782F, -1.2252F, 0.6663F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(73, 21).addBox(-2.2993F, -0.8787F, 0.0F, 4.7583F, 2.3322F, 0.0F, N), PartPose.offsetAndRotation(0.9F, -11.0F, 12.1F, -2.3782F, 1.2252F, -0.6663F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(86, 27).addBox(-1.4349F, -1.6605F, 0.0F, 3.2263F, 2.6524F, 0.0F, N), PartPose.offsetAndRotation(3.7F, -6.575F, 2.5F, -0.1432F, -0.6712F, 0.7469F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(93, 27).addBox(-1.462F, -1.029F, 0.0F, 3.1166F, 2.7426F, 0.0F, N), PartPose.offsetAndRotation(3.65F, -8.325F, 2.5F, 0.08F, -0.7067F, -0.6839F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(42, 8).addBox(-1.955F, -1.7374F, 0.0F, 3.9485F, 3.2415F, 0.0F, N), PartPose.offsetAndRotation(5.05F, -5.925F, 5.2F, -0.3954F, -1.3403F, 0.7424F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(50, 8).addBox(-1.8692F, -1.5266F, 0.0F, 3.7634F, 3.2858F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -8.775F, 5.2F, 0.1657F, -1.3741F, -0.5372F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(80, 7).addBox(-2.0814F, -1.7491F, 0.0F, 4.1014F, 3.2215F, 0.0F, N), PartPose.offsetAndRotation(5.05F, -6.0F, 8.8F, 2.6007F, -1.3064F, -2.242F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(0, 10).addBox(-1.8913F, -1.5034F, 0.0F, 3.7531F, 3.2853F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -8.8F, 8.8F, -2.978F, -1.3794F, 2.6007F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(16, 25).addBox(-2.0066F, -1.6201F, 0.0F, 3.729F, 2.596F, 0.0F, N), PartPose.offsetAndRotation(3.7F, -6.75F, 11.9F, 2.9752F, -0.8496F, -2.3898F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(24, 25).addBox(-1.8003F, -1.0121F, 0.0F, 3.5499F, 2.689F, 0.0F, N), PartPose.offsetAndRotation(3.65F, -8.45F, 11.9F, -3.1091F, -0.9135F, 2.5263F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(100, 27).addBox(-1.7914F, -1.6605F, 0.0F, 3.2263F, 2.6524F, 0.0F, N), PartPose.offsetAndRotation(-3.7F, -6.575F, 2.5F, -0.1432F, 0.6712F, -0.7469F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(107, 27).addBox(-1.6545F, -1.029F, 0.0F, 3.1166F, 2.7426F, 0.0F, N), PartPose.offsetAndRotation(-3.65F, -8.325F, 2.5F, 0.08F, 0.7067F, 0.6839F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(8, 10).addBox(-1.9936F, -1.7374F, 0.0F, 3.9485F, 3.2415F, 0.0F, N), PartPose.offsetAndRotation(-5.05F, -5.925F, 5.2F, -0.3954F, 1.3403F, -0.7424F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(16, 10).addBox(-1.8942F, -1.5266F, 0.0F, 3.7634F, 3.2858F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -8.775F, 5.2F, 0.1657F, 1.3741F, 0.5372F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(24, 8).addBox(-2.02F, -1.7491F, 0.0F, 4.1014F, 3.2215F, 0.0F, N), PartPose.offsetAndRotation(-5.05F, -6.0F, 8.8F, 2.6007F, 1.3064F, 2.242F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(117, 10).addBox(-1.8619F, -1.5034F, 0.0F, 3.7531F, 3.2853F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -8.8F, 8.8F, -2.978F, 1.3794F, -2.6007F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(32, 27).addBox(-1.7224F, -1.6201F, 0.0F, 3.729F, 2.596F, 0.0F, N), PartPose.offsetAndRotation(-3.7F, -6.75F, 11.9F, 2.9752F, 0.8496F, 2.3898F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(40, 27).addBox(-1.7496F, -1.0121F, 0.0F, 3.5499F, 2.689F, 0.0F, N), PartPose.offsetAndRotation(-3.65F, -8.45F, 11.9F, -3.1091F, 0.9135F, -2.5263F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(63, 47).addBox(-4.6F, -4.2F, -8.2F, 9.2F, 0.6F, 0.0F, N)
            .texOffs(82, 47).addBox(-4.6F, -5.0F, -8.2F, 9.2F, 0.8F, 0.0F, N)
            .texOffs(101, 47).addBox(-4.6F, -5.1F, -8.2F, 9.2F, 0.1F, 0.0F, N)
            .texOffs(103, 39).addBox(-3.0F, -6.0F, 0.8F, 6.0F, 1.2F, 0.0F, N)
            .texOffs(107, 48).addBox(-2.4F, -11.4F, 0.8F, 4.8F, 0.2F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(0, 46).addBox(-5.1F, -0.4243F, 0.0F, 10.2F, 0.8485F, 0.0F, N), PartPose.offsetAndRotation(-4.3F, -3.9F, -3.1F, 0.7854F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(0, 47).addBox(-5.1F, -0.4243F, 0.0F, 10.2F, 0.8485F, 0.0F, N), PartPose.offsetAndRotation(4.3F, -3.9F, -3.1F, 0.7854F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(21, 47).addBox(-5.1F, -0.4F, 0.0F, 10.2F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(-4.6F, -4.6F, -3.1F, 0.0F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(42, 47).addBox(-5.1F, -0.4F, 0.0F, 10.2F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(4.6F, -4.6F, -3.1F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(0, 48).addBox(-4.6F, -0.3F, 0.0F, 9.2F, 0.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -3.9F, 2.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(19, 48).addBox(-4.6F, -0.4F, 0.0F, 9.2F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -4.6F, 2.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(38, 48).addBox(-4.6F, -0.0667F, 0.0F, 9.2F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -5.0333F, 2.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(10, 40).addBox(-2.2705F, -0.596F, 0.0F, 4.5553F, 1.4412F, 0.0F, N), PartPose.offsetAndRotation(-2.325F, -7.7F, 12.1F, -3.0607F, 1.1896F, 2.6524F));
        body_detail.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(20, 40).addBox(-2.2848F, -0.596F, 0.0F, 4.5553F, 1.4412F, 0.0F, N), PartPose.offsetAndRotation(2.325F, -7.7F, 12.1F, -3.0607F, -1.1896F, -2.6524F));
        body_detail.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(73, 49).addBox(-1.9F, -0.4F, 0.0F, 3.8F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -8.2F, 14.2F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(81, 49).addBox(-1.9F, -0.5F, 0.0F, 3.8F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -9.1F, 14.2F, -3.1416F, 0.0F, -3.1416F));
        body_detail.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(89, 49).addBox(-1.8F, -0.4F, 0.0F, 3.6F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -10.0F, 14.2F, -3.1416F, 0.0F, -3.1416F));
        body_detail.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(53, 50).addBox(-1.2F, -0.1333F, 0.0F, 2.4F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -10.4667F, 14.2F, 3.1416F, 0.0F, 3.1416F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(98, 30).addBox(1.75F, -4.65F, 5.0F, 2.5F, 2.5F, 0.0F, N)
            .texOffs(64, 27).addBox(-1.5F, -10.2F, 13.8F, 3.0F, 1.6F, 0.8F, CubeDeformation.NONE)
            .texOffs(117, 0).addBox(-2.4F, -8.6F, 14.3F, 4.8F, 3.8F, 0.3F, CubeDeformation.NONE)
            .texOffs(33, 8).addBox(-2.0F, -8.2F, 14.4F, 4.0F, 3.0F, 0.4F, SWEDU)
            .texOffs(96, 11).addBox(-2.0F, -19.2F, -9.4F, 4.0F, 4.0F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(114, 27).addBox(-1.1F, -14.8F, -10.0F, 2.2F, 2.2F, 0.4F, NWEDU)
            .texOffs(59, 0).addBox(-3.6F, -13.6F, -8.2F, 7.2F, 4.6F, 2.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 1.3132F, -0.9898F, -0.1745F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(24, 0).addBox(-5.0F, -4.0F, 0.0F, 10.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -3.6F, -3.0F, 1.5708F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(48, 27).addBox(-1.9147F, -1.4713F, 0.0F, 3.592F, 2.3973F, 0.0F, N), PartPose.offsetAndRotation(-1.0F, -12.925F, 1.6F, -1.3036F, 1.1639F, 0.1714F));
        trim.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(56, 27).addBox(-1.6773F, -1.4713F, 0.0F, 3.592F, 2.3973F, 0.0F, N), PartPose.offsetAndRotation(1.0F, -12.925F, 1.6F, -1.3036F, -1.1639F, -0.1714F));
        trim.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(119, 18).addBox(-2.2225F, -1.3021F, 0.0F, 4.4399F, 2.6071F, 0.0F, N), PartPose.offsetAndRotation(-1.3F, -13.275F, 5.2F, 0.0636F, 1.4688F, 1.5771F));
        trim.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(113, 21).addBox(-2.2225F, -1.305F, 0.0F, 4.4399F, 2.6071F, 0.0F, N), PartPose.offsetAndRotation(1.3F, -13.275F, 5.2F, -0.0636F, 1.4688F, 1.5645F));
        trim.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(83, 21).addBox(-2.2821F, -1.1432F, 0.0F, 4.522F, 2.5822F, 0.0F, N), PartPose.offsetAndRotation(-1.15F, -13.45F, 9.5F, -1.783F, -1.4284F, 0.1234F));
        trim.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(93, 21).addBox(-2.2398F, -1.1432F, 0.0F, 4.522F, 2.5822F, 0.0F, N), PartPose.offsetAndRotation(1.15F, -13.45F, 9.5F, -1.783F, 1.4284F, -0.1234F));
        trim.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(78, 0).addBox(3.6F, -6.4F, 1.2F, 6.4F, 4.0F, 2.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(80, 11).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-3.6F, -4.0F, 9.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(88, 11).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-4.2F, -4.0F, 9.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(103, 30).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(3.0F, -3.4F, 11.4F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(0, 22).addBox(-1.7F, -1.9F, -0.5091F, 3.4F, 1.9F, 1.0182F, D), PartPose.offsetAndRotation(0.0F, -17.2F, -7.7F, 0.2618F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(9, 22).addBox(-1.7F, -1.9F, -0.5091F, 3.4F, 1.9F, 1.0182F, D), PartPose.offsetAndRotation(0.0F, -17.2F, -7.7F, 0.7854F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(18, 22).addBox(-1.7F, -1.9F, -0.5091F, 3.4F, 1.9F, 1.0182F, D), PartPose.offsetAndRotation(0.0F, -17.2F, -7.7F, 1.309F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(27, 22).addBox(-1.7F, -1.9F, -0.5091F, 3.4F, 1.9F, 1.0182F, D), PartPose.offsetAndRotation(0.0F, -17.2F, -7.7F, 1.8326F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(36, 24).addBox(-1.7F, -1.9F, -0.5091F, 3.4F, 1.9F, 1.0182F, D), PartPose.offsetAndRotation(0.0F, -17.2F, -7.7F, 2.3562F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(45, 24).addBox(-1.7F, -1.9F, -0.5091F, 3.4F, 1.9F, 1.0182F, D), PartPose.offsetAndRotation(0.0F, -17.2F, -7.7F, 2.8798F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(54, 24).addBox(-1.7F, -1.9F, -0.5091F, 3.4F, 1.9F, 1.0182F, D), PartPose.offsetAndRotation(0.0F, -17.2F, -7.7F, -2.8798F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(63, 24).addBox(-1.7F, -1.9F, -0.5091F, 3.4F, 1.9F, 1.0182F, D), PartPose.offsetAndRotation(0.0F, -17.2F, -7.7F, -2.3562F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(72, 24).addBox(-1.7F, -1.9F, -0.5091F, 3.4F, 1.9F, 1.0182F, D), PartPose.offsetAndRotation(0.0F, -17.2F, -7.7F, -1.8326F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(81, 24).addBox(-1.7F, -1.9F, -0.5091F, 3.4F, 1.9F, 1.0182F, D), PartPose.offsetAndRotation(0.0F, -17.2F, -7.7F, -1.309F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(90, 24).addBox(-1.7F, -1.9F, -0.5091F, 3.4F, 1.9F, 1.0182F, D), PartPose.offsetAndRotation(0.0F, -17.2F, -7.7F, -0.7854F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(99, 24).addBox(-1.7F, -1.9F, -0.5091F, 3.4F, 1.9F, 1.0182F, D), PartPose.offsetAndRotation(0.0F, -17.2F, -7.7F, -0.2618F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(104, 11).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -17.2F, -6.0F, 3.1416F, 0.0F, 3.1416F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(126, 43).addBox(5.45F, -9.6F, 5.0F, 0.25F, 1.2F, 0.5F, CubeDeformation.NONE)
            .texOffs(108, 45).addBox(5.45F, -9.6F, 6.2F, 0.25F, 1.2F, 0.5F, CubeDeformation.NONE)
            .texOffs(110, 45).addBox(5.45F, -9.6F, 7.4F, 0.25F, 1.2F, 0.5F, CubeDeformation.NONE)
            .texOffs(112, 45).addBox(5.45F, -9.6F, 8.6F, 0.25F, 1.2F, 0.5F, CubeDeformation.NONE)
            .texOffs(120, 27).addBox(2.6F, -10.15F, 12.8F, 1.5F, 1.1F, 1.2F, CubeDeformation.NONE)
            .texOffs(114, 45).addBox(-5.65F, -9.6F, 5.0F, 0.25F, 1.2F, 0.5F, CubeDeformation.NONE)
            .texOffs(116, 45).addBox(-5.65F, -9.6F, 6.2F, 0.25F, 1.2F, 0.5F, CubeDeformation.NONE)
            .texOffs(118, 45).addBox(-5.65F, -9.6F, 7.4F, 0.25F, 1.2F, 0.5F, CubeDeformation.NONE)
            .texOffs(120, 45).addBox(-5.65F, -9.6F, 8.6F, 0.25F, 1.2F, 0.5F, CubeDeformation.NONE)
            .texOffs(62, 50).addBox(-2.8F, -9.8F, 13.2F, 1.2F, 0.4F, 0.4F, NSEDU)
            .texOffs(0, 28).addBox(-4.1F, -10.15F, 12.8F, 1.5F, 1.1F, 1.2F, CubeDeformation.NONE)
            .texOffs(97, 49).addBox(-1.8F, -12.0F, 0.2F, 3.6F, 0.6F, 0.0F, N)
            .texOffs(105, 49).addBox(-1.8F, -12.7F, 0.2F, 3.6F, 0.7F, 0.0F, N)
            .texOffs(35, 50).addBox(-1.4F, -12.9F, 0.2F, 2.8F, 0.2F, 0.0F, N)
            .texOffs(57, 48).addBox(-2.8F, -13.25F, 12.15F, 5.6F, 0.5F, 0.5F, CubeDeformation.NONE)
            .texOffs(70, 48).addBox(-2.8F, -13.25F, 16.15F, 5.6F, 0.5F, 0.5F, CubeDeformation.NONE)
            .texOffs(30, 30).addBox(3.4F, -15.55F, -10.2F, 1.5F, 1.1F, 1.2F, CubeDeformation.NONE)
            .texOffs(70, 50).addBox(-3.6F, -15.2F, -9.8F, 1.2F, 0.4F, 0.4F, NSEDU)
            .texOffs(36, 30).addBox(-4.9F, -15.55F, -10.2F, 1.5F, 1.1F, 1.2F, CubeDeformation.NONE), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(97, 33).addBox(-4.8F, -0.28F, -0.28F, 9.6F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.35F, -9.3971F, -5.2954F, -1.5708F, 0.1745F, 1.5708F));
        trim_detail.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(115, 39).addBox(-2.1842F, -0.28F, -0.28F, 4.3684F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(3.975F, -15.5144F, -5.4352F, -0.5938F, -0.4619F, 0.7909F));
        trim_detail.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(74, 43).addBox(-1.35F, -0.28F, -0.28F, 2.7F, 0.56F, 0.56F, NSEDU), PartPose.offsetAndRotation(1.3F, -17.2666F, -6.4463F, -0.1885F, -0.0279F, 0.2716F));
        trim_detail.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(0, 34).addBox(-4.8F, -0.28F, -0.28F, 9.6F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.35F, -9.3971F, -5.2954F, -1.5708F, 0.1745F, 1.5708F));
        trim_detail.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(0, 40).addBox(-2.1842F, -0.28F, -0.28F, 4.3684F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.975F, -15.5144F, -5.4352F, -2.5478F, -0.4619F, 2.3507F));
        trim_detail.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(81, 43).addBox(-1.35F, -0.28F, -0.28F, 2.7F, 0.56F, 0.56F, NSEDU), PartPose.offsetAndRotation(-1.3F, -17.2666F, -6.4463F, -2.9531F, -0.0279F, 2.87F));
        trim_detail.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(18, 42).addBox(-1.7F, -9.4F, -10.0F, 3.4F, 1.0F, 0.3F, CubeDeformation.NONE)
            .texOffs(124, 41).addBox(-0.6F, -13.6F, -6.1F, 1.2F, 0.6F, 0.4F, SWEDU), PartPose.offsetAndRotation(0.0F, 1.3132F, -0.9898F, -0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(9, 0).addBox(2.85F, -1.6F, -5.45F, 0.7F, 9.0F, 0.45F, NSWED)
            .texOffs(12, 0).addBox(1.25F, -1.6F, -5.45F, 0.7F, 9.0F, 0.45F, NSWED)
            .texOffs(15, 0).addBox(-0.35F, -1.6F, -5.45F, 0.7F, 9.0F, 0.45F, NSWED)
            .texOffs(18, 0).addBox(-1.95F, -1.6F, -5.45F, 0.7F, 9.0F, 0.45F, NSWED)
            .texOffs(21, 0).addBox(-3.55F, -1.6F, -5.45F, 0.7F, 9.0F, 0.45F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(83, 48).addBox(4.4F, -7.5F, -5.9F, 5.6F, 0.5F, 0.35F, CubeDeformation.NONE)
            .texOffs(95, 48).addBox(4.4F, -7.5F, 5.6F, 5.6F, 0.5F, 0.35F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(58, 50).addBox(-0.6F, -0.2F, -0.2F, 1.2F, 0.4F, 0.4F, NSEDU), PartPose.offsetAndRotation(2.2F, -9.6F, 13.4F, -3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(121, 49).addBox(-1.7023F, -0.4087F, 0.0F, 3.3537F, 0.9476F, 0.0F, N), PartPose.offsetAndRotation(-2.25F, -11.75F, 1.6F, 0.7171F, 1.1084F, 0.1521F));
        trim_detail.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(0, 50).addBox(-1.6514F, -0.4087F, 0.0F, 3.3537F, 0.9476F, 0.0F, N), PartPose.offsetAndRotation(2.25F, -11.75F, 1.6F, 0.7171F, -1.1084F, -0.1521F));
        trim_detail.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(7, 50).addBox(-1.6559F, -0.533F, 0.0F, 3.2712F, 0.9751F, 0.0F, N), PartPose.offsetAndRotation(-2.25F, -12.475F, 1.6F, -0.4198F, 1.1179F, 0.1272F));
        trim_detail.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(14, 50).addBox(-1.6153F, -0.533F, 0.0F, 3.2712F, 0.9751F, 0.0F, N), PartPose.offsetAndRotation(2.25F, -12.475F, 1.6F, -0.4198F, -1.1179F, -0.1272F));
        trim_detail.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(70, 41).addBox(-2.234F, -0.5194F, 0.0F, 4.4647F, 1.0796F, 0.0F, N), PartPose.offsetAndRotation(-2.9F, -11.925F, 5.2F, 2.1035F, 1.5063F, 1.488F));
        trim_detail.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(79, 41).addBox(-2.2308F, -0.5194F, 0.0F, 4.4647F, 1.0796F, 0.0F, N), PartPose.offsetAndRotation(2.9F, -11.925F, 5.2F, 2.1035F, -1.5063F, -1.488F));
        trim_detail.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(88, 41).addBox(-2.2475F, -0.5188F, 0.0F, 4.4907F, 1.0782F, 0.0F, N), PartPose.offsetAndRotation(-2.9F, -12.775F, 5.2F, 1.0157F, 1.4837F, 1.632F));
        trim_detail.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(97, 41).addBox(-2.2432F, -0.5188F, 0.0F, 4.4907F, 1.0782F, 0.0F, N), PartPose.offsetAndRotation(2.9F, -12.775F, 5.2F, 1.0157F, -1.4837F, -1.632F));
        trim_detail.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(106, 41).addBox(-2.1583F, -0.4917F, 0.0F, 4.3332F, 1.0762F, 0.0F, N), PartPose.offsetAndRotation(-2.55F, -12.125F, 9.5F, -2.709F, 1.394F, 3.0485F));
        trim_detail.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(115, 41).addBox(-2.175F, -0.4917F, 0.0F, 4.3332F, 1.0762F, 0.0F, N), PartPose.offsetAndRotation(2.55F, -12.125F, 9.5F, -2.709F, -1.394F, -3.0485F));
        trim_detail.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(0, 42).addBox(-2.1736F, -0.6046F, 0.0F, 4.368F, 1.073F, 0.0F, N), PartPose.offsetAndRotation(-2.55F, -12.95F, 9.5F, 2.4419F, 1.3868F, 2.9921F));
        trim_detail.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(9, 42).addBox(-2.1944F, -0.6046F, 0.0F, 4.368F, 1.073F, 0.0F, N), PartPose.offsetAndRotation(2.55F, -12.95F, 9.5F, 2.4419F, -1.3868F, -2.9921F));
        trim_detail.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(117, 48).addBox(-2.4F, -0.4F, 0.0F, 4.8F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -12.2F, 11.6F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(0, 49).addBox(-2.4F, -0.35F, 0.0F, 4.8F, 0.7F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -12.95F, 11.6F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(113, 49).addBox(-2.0F, -0.1333F, 0.0F, 4.0F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -13.3667F, 11.6F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(41, 50).addBox(-1.2083F, -0.25F, -0.25F, 2.4166F, 0.5F, 0.5F, NSEDU), PartPose.offsetAndRotation(2.5F, -12.2F, 11.5F, 1.7371F, 0.8403F, 1.6952F));
        trim_detail.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(10, 49).addBox(-2.0F, -0.25F, -0.25F, 4.0F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(2.6F, -13.0F, 14.4F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(47, 50).addBox(-1.2083F, -0.25F, -0.25F, 2.4166F, 0.5F, 0.5F, NSEDU), PartPose.offsetAndRotation(-2.5F, -12.2F, 11.5F, 1.4045F, 0.8403F, 1.4464F));
        trim_detail.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(19, 49).addBox(-2.0F, -0.25F, -0.25F, 4.0F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(-2.6F, -13.0F, 14.4F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(28, 49).addBox(-2.0F, -0.2F, -0.2F, 4.0F, 0.4F, 0.4F, NSDU), PartPose.offsetAndRotation(1.3F, -13.0F, 14.4F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(37, 49).addBox(-2.0F, -0.2F, -0.2F, 4.0F, 0.4F, 0.4F, NSDU), PartPose.offsetAndRotation(0.0F, -13.0F, 14.4F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(46, 49).addBox(-2.0F, -0.2F, -0.2F, 4.0F, 0.4F, 0.4F, NSDU), PartPose.offsetAndRotation(-1.3F, -13.0F, 14.4F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(58, 30).addBox(-0.7042F, -1.7F, -0.3F, 1.4083F, 1.7F, 0.6F, D), PartPose.offsetAndRotation(-3.9F, -4.0F, 9.0F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(63, 30).addBox(-0.7042F, -1.7F, -0.3F, 1.4083F, 1.7F, 0.6F, D), PartPose.offsetAndRotation(-3.9F, -4.0F, 9.0F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(68, 30).addBox(-0.7042F, -1.7F, -0.3F, 1.4083F, 1.7F, 0.6F, D), PartPose.offsetAndRotation(-3.9F, -4.0F, 9.0F, -1.5708F, 0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(73, 30).addBox(-0.7042F, -1.7F, -0.3F, 1.4083F, 1.7F, 0.6F, D), PartPose.offsetAndRotation(-3.9F, -4.0F, 9.0F, -1.5708F, 1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(78, 30).addBox(-0.7042F, -1.7F, -0.3F, 1.4083F, 1.7F, 0.6F, D), PartPose.offsetAndRotation(-3.9F, -4.0F, 9.0F, 1.5708F, 1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(83, 30).addBox(-0.7042F, -1.7F, -0.3F, 1.4083F, 1.7F, 0.6F, D), PartPose.offsetAndRotation(-3.9F, -4.0F, 9.0F, 1.5708F, 0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(88, 30).addBox(-0.7042F, -1.7F, -0.3F, 1.4083F, 1.7F, 0.6F, D), PartPose.offsetAndRotation(-3.9F, -4.0F, 9.0F, 1.5708F, -0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(93, 30).addBox(-0.7042F, -1.7F, -0.3F, 1.4083F, 1.7F, 0.6F, D), PartPose.offsetAndRotation(-3.9F, -4.0F, 9.0F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(113, 35).addBox(-3.2F, -1.05F, -0.4349F, 6.4F, 1.05F, 0.8698F, D), PartPose.offsetAndRotation(3.0F, -3.4F, 8.2F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(100, 37).addBox(-3.2F, -1.05F, -0.4349F, 6.4F, 1.05F, 0.8698F, D), PartPose.offsetAndRotation(3.0F, -3.4F, 8.2F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(0, 38).addBox(-3.2F, -1.05F, -0.4349F, 6.4F, 1.05F, 0.8698F, D), PartPose.offsetAndRotation(3.0F, -3.4F, 8.2F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(15, 38).addBox(-3.2F, -1.05F, -0.4349F, 6.4F, 1.05F, 0.8698F, D), PartPose.offsetAndRotation(3.0F, -3.4F, 8.2F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(30, 39).addBox(-3.2F, -1.05F, -0.4349F, 6.4F, 1.05F, 0.8698F, D), PartPose.offsetAndRotation(3.0F, -3.4F, 8.2F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(45, 39).addBox(-3.2F, -1.05F, -0.4349F, 6.4F, 1.05F, 0.8698F, D), PartPose.offsetAndRotation(3.0F, -3.4F, 8.2F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(60, 39).addBox(-3.2F, -1.05F, -0.4349F, 6.4F, 1.05F, 0.8698F, D), PartPose.offsetAndRotation(3.0F, -3.4F, 8.2F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(75, 39).addBox(-3.2F, -1.05F, -0.4349F, 6.4F, 1.05F, 0.8698F, D), PartPose.offsetAndRotation(3.0F, -3.4F, 8.2F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(108, 30).addBox(-0.2598F, -0.45F, -0.8F, 0.5196F, 0.45F, 1.6F, D), PartPose.offsetAndRotation(3.0F, -3.6F, 12.0F, 0.0F, 0.0F, 0.5236F));
        trim_detail.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(113, 30).addBox(-0.2598F, -0.45F, -0.8F, 0.5196F, 0.45F, 1.6F, D), PartPose.offsetAndRotation(3.0F, -3.6F, 12.0F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(118, 30).addBox(-0.2598F, -0.45F, -0.8F, 0.5196F, 0.45F, 1.6F, D), PartPose.offsetAndRotation(3.0F, -3.6F, 12.0F, 0.0F, 0.0F, 2.618F));
        trim_detail.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(123, 30).addBox(-0.2598F, -0.45F, -0.8F, 0.5196F, 0.45F, 1.6F, D), PartPose.offsetAndRotation(3.0F, -3.6F, 12.0F, 0.0F, 0.0F, -2.618F));
        trim_detail.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(0, 31).addBox(-0.2598F, -0.45F, -0.8F, 0.5196F, 0.45F, 1.6F, D), PartPose.offsetAndRotation(3.0F, -3.6F, 12.0F, 0.0F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(5, 31).addBox(-0.2598F, -0.45F, -0.8F, 0.5196F, 0.45F, 1.6F, D), PartPose.offsetAndRotation(3.0F, -3.6F, 12.0F, 0.0F, 0.0F, -0.5236F));
        trim_detail.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(76, 50).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(3.0F, -3.6F, 12.8F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(42, 43).addBox(-1.6186F, -0.3F, -0.3F, 3.2373F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(2.5F, -2.4F, 1.5F, -2.5882F, 0.5896F, -2.3036F));
        trim_detail.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(125, 5).addBox(-0.5771F, -1.4F, -4.7F, 1.1542F, 2.8F, 0.3F, NSWDU), PartPose.offsetAndRotation(0.0F, -4.0F, 9.0F, -3.1416F, -0.925F, 1.5708F));
        trim_detail.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(125, 5).addBox(-0.5771F, -1.4F, -4.7F, 1.1542F, 2.8F, 0.3F, NSDU), PartPose.offsetAndRotation(0.0F, -4.0F, 9.0F, -3.1416F, -0.6807F, 1.5708F));
        trim_detail.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(125, 5).addBox(-0.5771F, -1.4F, -4.7F, 1.1542F, 2.8F, 0.3F, NSWDU), PartPose.offsetAndRotation(0.0F, -4.0F, 9.0F, -3.1416F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(125, 5).addBox(-0.5771F, -1.4F, -4.7F, 1.1542F, 2.8F, 0.3F, NSWDU), PartPose.offsetAndRotation(0.0F, -4.0F, 9.0F, -3.1416F, -0.192F, 1.5708F));
        trim_detail.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(125, 5).addBox(-0.5771F, -1.4F, -4.7F, 1.1542F, 2.8F, 0.3F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -4.0F, 9.0F, -3.1416F, 0.0524F, 1.5708F));
        trim_detail.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(66, 50).addBox(-0.6F, -0.2F, -0.2F, 1.2F, 0.4F, 0.4F, NSEDU), PartPose.offsetAndRotation(3.0F, -15.0F, -9.6F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(48, 30).addBox(2.57F, -10.18F, 13.27F, 1.56F, 1.16F, 0.88F, CubeDeformation.NONE)
            .texOffs(30, 33).addBox(3.37F, -15.58F, -10.35F, 1.56F, 1.16F, 0.88F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(53, 30).addBox(-4.13F, -10.18F, 13.27F, 1.56F, 1.16F, 0.88F, CubeDeformation.NONE)
            .texOffs(35, 33).addBox(-4.93F, -15.58F, -10.35F, 1.56F, 1.16F, 0.88F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(24, 12).addBox(-1.6F, -18.8F, -9.5F, 3.2F, 3.2F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(88, 43).addBox(-1.2F, -10.0F, 14.3F, 2.4F, 1.2F, 0.7F, SWEDU), PartPose.ZERO);
    }

    private static void fork(PartDefinition root) {
        PartDefinition fork = root.addOrReplaceChild("fork", CubeListBuilder.create(), PartPose.offset(0.0F, 20.0F, -10.0F));
        fork.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(26, 19).addBox(-2.4F, -10.4F, -10.8F, 4.8F, 1.2F, 1.6F, CubeDeformation.NONE)
            .texOffs(96, 0).addBox(-2.2F, -21.4F, -11.6F, 4.4F, 2.6F, 2.8F, CubeDeformation.NONE)
            .texOffs(103, 21).addBox(-1.6F, -21.8F, -10.8F, 3.2F, 0.6F, 1.8F, NSWED), PartPose.offsetAndRotation(0.0F, 6.8944F, 8.2745F, -0.3142F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(6, 28).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(5.8F, -19.6536F, 6.1755F, -0.3142F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(12, 28).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(5.8F, -19.4682F, 6.7462F, -2.8274F, 0.0F, 3.1416F));
        fork.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(10, 31).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(5.8F, -19.4496F, 6.8032F, -2.8274F, 0.0F, 3.1416F));
        fork.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(18, 28).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-5.8F, -19.6536F, 6.1755F, -0.3142F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(24, 28).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-5.8F, -19.4682F, 6.7462F, -2.8274F, 0.0F, 3.1416F));
        fork.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(15, 31).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-5.8F, -19.4496F, 6.8032F, -2.8274F, 0.0F, 3.1416F));
        fork.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(45, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(4.9F, -15.5046F, 5.3532F, -1.5708F, 1.2566F, -1.5708F));
        fork.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(48, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(7.2F, -15.5046F, 5.3532F, -1.5708F, -1.2566F, 1.5708F));
        fork.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(69, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(7.2F, -15.5046F, 5.3532F, -1.5708F, 1.2566F, -1.5708F));
        fork.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(72, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(7.6F, -15.5046F, 5.3532F, -1.5708F, -1.2566F, 1.5708F));
        fork.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(75, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-4.9F, -15.5046F, 5.3532F, -1.5708F, -1.2566F, 1.5708F));
        fork.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(78, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-7.2F, -15.5046F, 5.3532F, -1.5708F, 1.2566F, -1.5708F));
        fork.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(99, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-7.2F, -15.5046F, 5.3532F, -1.5708F, -1.2566F, 1.5708F));
        fork.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(102, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-7.6F, -15.5046F, 5.3532F, -1.5708F, 1.2566F, -1.5708F));
        fork.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(117, 5).addBox(-0.8255F, -1.9F, -5.0F, 1.651F, 3.8F, 0.4F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.2334F, -1.5708F));
        fork.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(117, 5).addBox(-0.8255F, -1.9F, -5.0F, 1.651F, 3.8F, 0.4F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.5607F, -1.5708F));
        fork.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(117, 5).addBox(-0.8255F, -1.9F, -5.0F, 1.651F, 3.8F, 0.4F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.8879F, -1.5708F));
        fork.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(117, 5).addBox(-0.8255F, -1.9F, -5.0F, 1.651F, 3.8F, 0.4F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.2152F, -1.5708F));
        fork.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(117, 5).addBox(-0.8255F, -1.9F, -5.0F, 1.651F, 3.8F, 0.4F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5424F, -1.5708F));
        fork.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(117, 5).addBox(-0.8255F, -1.9F, -5.0F, 1.651F, 3.8F, 0.4F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.2719F, 1.5708F));
        fork.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(117, 5).addBox(-0.8255F, -1.9F, -5.0F, 1.651F, 3.8F, 0.4F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9447F, 1.5708F));
        fork.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(117, 5).addBox(-0.8255F, -1.9F, -5.0F, 1.651F, 3.8F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.6174F, 1.5708F));
        PartDefinition fork_detail = fork.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        fork_detail.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(50, 18).addBox(-3.0F, -0.55F, -0.55F, 6.0F, 1.1F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(1.9F, -2.4727F, 0.8034F, -1.5708F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(65, 18).addBox(-3.0F, -0.55F, -0.55F, 6.0F, 1.1F, 1.1F, NSEDU), PartPose.offsetAndRotation(-1.9F, -2.4727F, 0.8034F, -1.5708F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(53, 35).addBox(-4.7F, -0.7F, -0.29F, 9.4F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(0.0F, -10.1763F, 3.3065F, -1.1781F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(73, 35).addBox(-4.7F, -0.7F, -0.29F, 9.4F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(0.0F, -10.1763F, 3.3065F, -0.3927F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(93, 35).addBox(-4.7F, -0.7F, -0.29F, 9.4F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(0.0F, -10.1763F, 3.3065F, 0.3927F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(0, 36).addBox(-4.7F, -0.7F, -0.29F, 9.4F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(0.0F, -10.1763F, 3.3065F, 1.1781F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(20, 36).addBox(-4.7F, -0.7F, -0.29F, 9.4F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(0.0F, -10.1763F, 3.3065F, 1.9635F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(40, 37).addBox(-4.7F, -0.7F, -0.29F, 9.4F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(0.0F, -10.1763F, 3.3065F, 2.7489F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(60, 37).addBox(-4.7F, -0.7F, -0.29F, 9.4F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(0.0F, -10.1763F, 3.3065F, -2.7489F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(80, 37).addBox(-4.7F, -0.7F, -0.29F, 9.4F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(0.0F, -10.1763F, 3.3065F, -1.9635F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(50, 43).addBox(-1.3F, -22.0F, -10.4F, 2.6F, 0.5F, 1.2F, NSWED)
            .texOffs(20, 31).addBox(3.7F, -21.0F, -10.4F, 1.2F, 1.2F, 1.3F, CubeDeformation.NONE)
            .texOffs(25, 31).addBox(-4.9F, -21.0F, -10.4F, 1.2F, 1.2F, 1.3F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 6.8944F, 8.2745F, -0.3142F, 0.0F, 0.0F));
        fork_detail.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(58, 43).addBox(-1.3191F, -0.5F, -0.5F, 2.6382F, 1.0F, 1.0F, NSDU), PartPose.offsetAndRotation(3.3F, -15.5022F, 5.037F, -2.8354F, 0.1684F, 3.116F));
        fork_detail.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(55, 49).addBox(-1.8412F, -0.2F, -0.2F, 3.6824F, 0.4F, 0.4F, NSDU), PartPose.offsetAndRotation(4.7F, -17.3734F, 5.7501F, -1.4455F, 0.3437F, 1.9865F));
        fork_detail.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(111, 43).addBox(-0.4386F, -1.35F, -0.3F, 0.8773F, 1.35F, 0.6F, D), PartPose.offsetAndRotation(5.8F, -19.5609F, 6.4609F, -0.2997F, 0.0956F, 0.2997F));
        fork_detail.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(114, 43).addBox(-0.4386F, -1.35F, -0.3F, 0.8773F, 1.35F, 0.6F, D), PartPose.offsetAndRotation(5.8F, -19.5609F, 6.4609F, -0.1887F, 0.2527F, 0.9184F));
        fork_detail.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(117, 43).addBox(-0.4386F, -1.35F, -0.3F, 0.8773F, 1.35F, 0.6F, D), PartPose.offsetAndRotation(5.8F, -19.5609F, 6.4609F, 0.0F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(120, 43).addBox(-0.4386F, -1.35F, -0.3F, 0.8773F, 1.35F, 0.6F, D), PartPose.offsetAndRotation(5.8F, -19.5609F, 6.4609F, 0.1887F, 0.2527F, 2.2232F));
        fork_detail.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(123, 43).addBox(-0.4386F, -1.35F, -0.3F, 0.8773F, 1.35F, 0.6F, D), PartPose.offsetAndRotation(5.8F, -19.5609F, 6.4609F, 0.2997F, 0.0956F, 2.8419F));
        fork_detail.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(0, 44).addBox(-0.4386F, -1.35F, -0.3F, 0.8773F, 1.35F, 0.6F, D), PartPose.offsetAndRotation(5.8F, -19.5609F, 6.4609F, 0.2997F, -0.0956F, -2.8419F));
        fork_detail.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(3, 44).addBox(-0.4386F, -1.35F, -0.3F, 0.8773F, 1.35F, 0.6F, D), PartPose.offsetAndRotation(5.8F, -19.5609F, 6.4609F, 0.1887F, -0.2527F, -2.2232F));
        fork_detail.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(6, 44).addBox(-0.4386F, -1.35F, -0.3F, 0.8773F, 1.35F, 0.6F, D), PartPose.offsetAndRotation(5.8F, -19.5609F, 6.4609F, 0.0F, -0.3142F, -1.5708F));
        fork_detail.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(9, 44).addBox(-0.4386F, -1.35F, -0.3F, 0.8773F, 1.35F, 0.6F, D), PartPose.offsetAndRotation(5.8F, -19.5609F, 6.4609F, -0.1887F, -0.2527F, -0.9184F));
        fork_detail.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(12, 44).addBox(-0.4386F, -1.35F, -0.3F, 0.8773F, 1.35F, 0.6F, D), PartPose.offsetAndRotation(5.8F, -19.5609F, 6.4609F, -0.2997F, -0.0956F, -0.2997F));
        fork_detail.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(66, 43).addBox(-1.3191F, -0.5F, -0.5F, 2.6382F, 1.0F, 1.0F, NSDU), PartPose.offsetAndRotation(-3.3F, -15.5022F, 5.037F, -0.3062F, 0.1684F, 0.0256F));
        fork_detail.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(64, 49).addBox(-1.8412F, -0.2F, -0.2F, 3.6824F, 0.4F, 0.4F, NSDU), PartPose.offsetAndRotation(-4.7F, -17.3734F, 5.7501F, -1.6961F, 0.3437F, 1.1551F));
        fork_detail.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(15, 44).addBox(-0.4386F, -1.35F, -0.3F, 0.8773F, 1.35F, 0.6F, D), PartPose.offsetAndRotation(-5.8F, -19.5609F, 6.4609F, -0.2997F, 0.0956F, 0.2997F));
        fork_detail.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(18, 44).addBox(-0.4386F, -1.35F, -0.3F, 0.8773F, 1.35F, 0.6F, D), PartPose.offsetAndRotation(-5.8F, -19.5609F, 6.4609F, -0.1887F, 0.2527F, 0.9184F));
        fork_detail.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(21, 44).addBox(-0.4386F, -1.35F, -0.3F, 0.8773F, 1.35F, 0.6F, D), PartPose.offsetAndRotation(-5.8F, -19.5609F, 6.4609F, 0.0F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(24, 45).addBox(-0.4386F, -1.35F, -0.3F, 0.8773F, 1.35F, 0.6F, D), PartPose.offsetAndRotation(-5.8F, -19.5609F, 6.4609F, 0.1887F, 0.2527F, 2.2232F));
        fork_detail.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(27, 45).addBox(-0.4386F, -1.35F, -0.3F, 0.8773F, 1.35F, 0.6F, D), PartPose.offsetAndRotation(-5.8F, -19.5609F, 6.4609F, 0.2997F, 0.0956F, 2.8419F));
        fork_detail.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(30, 45).addBox(-0.4386F, -1.35F, -0.3F, 0.8773F, 1.35F, 0.6F, D), PartPose.offsetAndRotation(-5.8F, -19.5609F, 6.4609F, 0.2997F, -0.0956F, -2.8419F));
        fork_detail.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(33, 45).addBox(-0.4386F, -1.35F, -0.3F, 0.8773F, 1.35F, 0.6F, D), PartPose.offsetAndRotation(-5.8F, -19.5609F, 6.4609F, 0.1887F, -0.2527F, -2.2232F));
        fork_detail.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(36, 45).addBox(-0.4386F, -1.35F, -0.3F, 0.8773F, 1.35F, 0.6F, D), PartPose.offsetAndRotation(-5.8F, -19.5609F, 6.4609F, 0.0F, -0.3142F, -1.5708F));
        fork_detail.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(39, 45).addBox(-0.4386F, -1.35F, -0.3F, 0.8773F, 1.35F, 0.6F, D), PartPose.offsetAndRotation(-5.8F, -19.5609F, 6.4609F, -0.1887F, -0.2527F, -0.9184F));
        fork_detail.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(42, 45).addBox(-0.4386F, -1.35F, -0.3F, 0.8773F, 1.35F, 0.6F, D), PartPose.offsetAndRotation(-5.8F, -19.5609F, 6.4609F, -0.2997F, -0.0956F, -0.2997F));
        fork_detail.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(125, 9).addBox(-0.3753F, -1.15F, -0.65F, 0.7506F, 2.3F, 0.65F, N), PartPose.offsetAndRotation(6.05F, -15.5046F, 5.3532F, -3.1416F, -0.733F, 1.5708F));
        fork_detail.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(112, 11).addBox(-0.3753F, -1.15F, -0.65F, 0.7506F, 2.3F, 0.65F, N), PartPose.offsetAndRotation(6.05F, -15.5046F, 5.3532F, -3.1416F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(31, 12).addBox(-0.3753F, -1.15F, -0.65F, 0.7506F, 2.3F, 0.65F, N), PartPose.offsetAndRotation(6.05F, -15.5046F, 5.3532F, -3.1416F, 1.3614F, 1.5708F));
        fork_detail.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(34, 12).addBox(-0.3753F, -1.15F, -0.65F, 0.7506F, 2.3F, 0.65F, N), PartPose.offsetAndRotation(6.05F, -15.5046F, 5.3532F, 0.0F, 0.733F, -1.5708F));
        fork_detail.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(37, 12).addBox(-0.3753F, -1.15F, -0.65F, 0.7506F, 2.3F, 0.65F, N), PartPose.offsetAndRotation(6.05F, -15.5046F, 5.3532F, 0.0F, -0.3142F, -1.5708F));
        fork_detail.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(40, 12).addBox(-0.3753F, -1.15F, -0.65F, 0.7506F, 2.3F, 0.65F, N), PartPose.offsetAndRotation(6.05F, -15.5046F, 5.3532F, 0.0F, -1.3614F, -1.5708F));
        fork_detail.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(51, 45).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(7.4F, -15.5046F, 5.3532F, -1.5708F, -0.733F, 1.5708F));
        fork_detail.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(54, 45).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(7.4F, -15.5046F, 5.3532F, -1.5708F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(57, 45).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(7.4F, -15.5046F, 5.3532F, -1.5708F, 1.3614F, 1.5708F));
        fork_detail.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(60, 45).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(7.4F, -15.5046F, 5.3532F, 1.5708F, 0.733F, -1.5708F));
        fork_detail.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(63, 45).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(7.4F, -15.5046F, 5.3532F, 1.5708F, -0.3142F, -1.5708F));
        fork_detail.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(66, 45).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(7.4F, -15.5046F, 5.3532F, 1.5708F, -1.3614F, -1.5708F));
        fork_detail.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(21, 50).addBox(-1.4925F, -0.2F, -0.2F, 2.985F, 0.4F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.55F, -15.7173F, 4.2131F, -2.8265F, -0.2356F, 3.0998F));
        fork_detail.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(43, 12).addBox(-0.3753F, -1.15F, -0.65F, 0.7506F, 2.3F, 0.65F, N), PartPose.offsetAndRotation(-6.05F, -15.5046F, 5.3532F, -3.1416F, -0.733F, 1.5708F));
        fork_detail.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(46, 12).addBox(-0.3753F, -1.15F, -0.65F, 0.7506F, 2.3F, 0.65F, N), PartPose.offsetAndRotation(-6.05F, -15.5046F, 5.3532F, -3.1416F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(49, 12).addBox(-0.3753F, -1.15F, -0.65F, 0.7506F, 2.3F, 0.65F, N), PartPose.offsetAndRotation(-6.05F, -15.5046F, 5.3532F, -3.1416F, 1.3614F, 1.5708F));
        fork_detail.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(52, 12).addBox(-0.3753F, -1.15F, -0.65F, 0.7506F, 2.3F, 0.65F, N), PartPose.offsetAndRotation(-6.05F, -15.5046F, 5.3532F, 0.0F, 0.733F, -1.5708F));
        fork_detail.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(55, 12).addBox(-0.3753F, -1.15F, -0.65F, 0.7506F, 2.3F, 0.65F, N), PartPose.offsetAndRotation(-6.05F, -15.5046F, 5.3532F, 0.0F, -0.3142F, -1.5708F));
        fork_detail.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(58, 12).addBox(-0.3753F, -1.15F, -0.65F, 0.7506F, 2.3F, 0.65F, N), PartPose.offsetAndRotation(-6.05F, -15.5046F, 5.3532F, 0.0F, -1.3614F, -1.5708F));
        fork_detail.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(81, 45).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-7.4F, -15.5046F, 5.3532F, -1.5708F, -0.733F, 1.5708F));
        fork_detail.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(84, 45).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-7.4F, -15.5046F, 5.3532F, -1.5708F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(87, 45).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-7.4F, -15.5046F, 5.3532F, -1.5708F, 1.3614F, 1.5708F));
        fork_detail.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(90, 45).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-7.4F, -15.5046F, 5.3532F, 1.5708F, 0.733F, -1.5708F));
        fork_detail.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(93, 45).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-7.4F, -15.5046F, 5.3532F, 1.5708F, -0.3142F, -1.5708F));
        fork_detail.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(96, 45).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-7.4F, -15.5046F, 5.3532F, 1.5708F, -1.3614F, -1.5708F));
        fork_detail.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(28, 50).addBox(-1.4925F, -0.2F, -0.2F, 2.985F, 0.4F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.55F, -15.7173F, 4.2131F, -0.3151F, -0.2356F, 0.0418F));
        fork_detail.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(101, 43).addBox(-0.776F, -4.7F, -0.2F, 1.5519F, 1.1F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.75F, 0.0F, 0.0F, 1.5708F, -0.2334F, -1.5708F));
        fork_detail.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(101, 43).addBox(-0.776F, -4.7F, -0.2F, 1.5519F, 1.1F, 0.4F, NSDU), PartPose.offsetAndRotation(1.75F, 0.0F, 0.0F, 1.5708F, -0.5607F, -1.5708F));
        fork_detail.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(101, 43).addBox(-0.776F, -4.7F, -0.2F, 1.5519F, 1.1F, 0.4F, NSDU), PartPose.offsetAndRotation(1.75F, 0.0F, 0.0F, 1.5708F, -0.8879F, -1.5708F));
        fork_detail.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(101, 43).addBox(-0.776F, -4.7F, -0.2F, 1.5519F, 1.1F, 0.4F, NDU), PartPose.offsetAndRotation(1.75F, 0.0F, 0.0F, 1.5708F, -1.2152F, -1.5708F));
        fork_detail.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(101, 43).addBox(-0.776F, -4.7F, -0.2F, 1.5519F, 1.1F, 0.4F, NDU), PartPose.offsetAndRotation(1.75F, 0.0F, 0.0F, 1.5708F, -1.5424F, -1.5708F));
        fork_detail.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(101, 43).addBox(-0.776F, -4.7F, -0.2F, 1.5519F, 1.1F, 0.4F, NSDU), PartPose.offsetAndRotation(1.75F, 0.0F, 0.0F, -1.5708F, -1.2719F, 1.5708F));
        fork_detail.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(101, 43).addBox(-0.776F, -4.7F, -0.2F, 1.5519F, 1.1F, 0.4F, NSDU), PartPose.offsetAndRotation(1.75F, 0.0F, 0.0F, -1.5708F, -0.9447F, 1.5708F));
        fork_detail.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(101, 43).addBox(-0.776F, -4.7F, -0.2F, 1.5519F, 1.1F, 0.4F, NSEDU), PartPose.offsetAndRotation(1.75F, 0.0F, 0.0F, -1.5708F, -0.6174F, 1.5708F));
        fork_detail.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(101, 43).addBox(-0.776F, -4.7F, -0.2F, 1.5519F, 1.1F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.75F, 0.0F, 0.0F, 1.5708F, -0.2334F, -1.5708F));
        fork_detail.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(101, 43).addBox(-0.776F, -4.7F, -0.2F, 1.5519F, 1.1F, 0.4F, NSU), PartPose.offsetAndRotation(-1.75F, 0.0F, 0.0F, 1.5708F, -0.5607F, -1.5708F));
        fork_detail.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(101, 43).addBox(-0.776F, -4.7F, -0.2F, 1.5519F, 1.1F, 0.4F, NSU), PartPose.offsetAndRotation(-1.75F, 0.0F, 0.0F, 1.5708F, -0.8879F, -1.5708F));
        fork_detail.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(101, 43).addBox(-0.776F, -4.7F, -0.2F, 1.5519F, 1.1F, 0.4F, SU), PartPose.offsetAndRotation(-1.75F, 0.0F, 0.0F, 1.5708F, -1.2152F, -1.5708F));
        fork_detail.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(101, 43).addBox(-0.776F, -4.7F, -0.2F, 1.5519F, 1.1F, 0.4F, SU), PartPose.offsetAndRotation(-1.75F, 0.0F, 0.0F, 1.5708F, -1.5424F, -1.5708F));
        fork_detail.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(101, 43).addBox(-0.776F, -4.7F, -0.2F, 1.5519F, 1.1F, 0.4F, NSU), PartPose.offsetAndRotation(-1.75F, 0.0F, 0.0F, -1.5708F, -1.2719F, 1.5708F));
        fork_detail.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(101, 43).addBox(-0.776F, -4.7F, -0.2F, 1.5519F, 1.1F, 0.4F, NSU), PartPose.offsetAndRotation(-1.75F, 0.0F, 0.0F, -1.5708F, -0.9447F, 1.5708F));
        fork_detail.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(101, 43).addBox(-0.776F, -4.7F, -0.2F, 1.5519F, 1.1F, 0.4F, NSEU), PartPose.offsetAndRotation(-1.75F, 0.0F, 0.0F, -1.5708F, -0.6174F, 1.5708F));
        PartDefinition wheel_fl = fork.addOrReplaceChild("wheel_fl", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(105, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(0.99F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(105, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-0.99F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(44, 0).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(1.12F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(44, 0).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(-1.12F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        PartDefinition wheel_fl_detail = wheel_fl.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        wheel_fl_detail.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, SWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, SWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NS), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -1.3744F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NS), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.9817F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.589F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.1963F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.1963F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.589F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.9817F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 1.3744F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 1.3744F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.9817F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.589F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.1963F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.1963F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NS), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.589F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NS), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.9817F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NS), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -1.3744F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -1.3464F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.8976F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.4488F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.4488F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.8976F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 1.3464F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 1.3464F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.8976F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.4488F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.4488F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.8976F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -1.3464F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(45, 33).addBox(-0.2465F, -0.5952F, -0.99F, 0.4931F, 0.5952F, 1.98F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -1.1781F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(45, 33).addBox(-0.2465F, -0.5952F, -0.99F, 0.4931F, 0.5952F, 1.98F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.3927F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(45, 33).addBox(-0.2465F, -0.5952F, -0.99F, 0.4931F, 0.5952F, 1.98F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.3927F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(45, 33).addBox(-0.2465F, -0.5952F, -0.99F, 0.4931F, 0.5952F, 1.98F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 1.1781F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(45, 33).addBox(-0.2465F, -0.5952F, -0.99F, 0.4931F, 0.5952F, 1.98F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 1.1781F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(45, 33).addBox(-0.2465F, -0.5952F, -0.99F, 0.4931F, 0.5952F, 1.98F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.3927F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(45, 33).addBox(-0.2465F, -0.5952F, -0.99F, 0.4931F, 0.5952F, 1.98F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.3927F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(45, 33).addBox(-0.2465F, -0.5952F, -0.99F, 0.4931F, 0.5952F, 1.98F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -1.1781F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(115, 11).addBox(-0.1432F, -1.45F, -0.248F, 0.2864F, 2.9F, 0.248F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0472F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(115, 11).addBox(-0.1432F, -1.45F, -0.248F, 0.2864F, 2.9F, 0.248F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(115, 11).addBox(-0.1432F, -1.45F, -0.248F, 0.2864F, 2.9F, 0.248F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0472F, 1.5708F));
    }

    private static void fork2(PartDefinition root) {
        PartDefinition wheel_fl_detail = root.getChild("fork").getChild("wheel_fl").getChild("detail");
        wheel_fl_detail.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(115, 11).addBox(-0.1432F, -1.45F, -0.248F, 0.2864F, 2.9F, 0.248F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0472F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(115, 11).addBox(-0.1432F, -1.45F, -0.248F, 0.2864F, 2.9F, 0.248F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(115, 11).addBox(-0.1432F, -1.45F, -0.248F, 0.2864F, 2.9F, 0.248F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0472F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(50, 33).addBox(-0.374F, -1.932F, -0.186F, 0.748F, 1.7832F, 0.372F, NSWEU), PartPose.offsetAndRotation(0.0F, -0.248F, 0.0F, 0.2269F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(50, 33).addBox(-0.374F, -1.932F, -0.186F, 0.748F, 1.7832F, 0.372F, NSWE), PartPose.offsetAndRotation(0.0F, -0.248F, 0.0F, -0.2269F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(50, 33).addBox(-0.374F, -1.932F, -0.186F, 0.748F, 1.7832F, 0.372F, NSWEU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.248F, -1.3439F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(50, 33).addBox(-0.374F, -1.932F, -0.186F, 0.748F, 1.7832F, 0.372F, NSWEU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.248F, -1.7977F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(50, 33).addBox(-0.374F, -1.932F, -0.186F, 0.748F, 1.7832F, 0.372F, NSWEU), PartPose.offsetAndRotation(0.0F, 0.248F, 0.0F, -2.9147F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(50, 33).addBox(-0.374F, -1.932F, -0.186F, 0.748F, 1.7832F, 0.372F, NSWE), PartPose.offsetAndRotation(0.0F, 0.248F, 0.0F, 2.9147F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(50, 33).addBox(-0.374F, -1.932F, -0.186F, 0.748F, 1.7832F, 0.372F, NSWEU), PartPose.offsetAndRotation(0.0F, 0.0F, -0.248F, 1.7977F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(50, 33).addBox(-0.374F, -1.932F, -0.186F, 0.748F, 1.7832F, 0.372F, NSWE), PartPose.offsetAndRotation(0.0F, 0.0F, -0.248F, 1.3439F, 0.0F, 0.0F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create(), PartPose.offset(0.0F, 20.0F, 9.0F));
        wheel_rl.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(40, 33).addBox(-0.732F, -1.1F, -3.68F, 1.464F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-0.7956F, -4.0F, -0.638F, 1.5913F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -1.3464F, 1.5708F));
        wheel_rl.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.8976F, 1.5708F));
        wheel_rl.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.4488F, 1.5708F));
        wheel_rl.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 1.5708F));
        wheel_rl.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.4488F, 1.5708F));
        wheel_rl.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.8976F, 1.5708F));
        wheel_rl.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 1.3464F, 1.5708F));
        wheel_rl.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 1.3464F, -1.5708F));
        wheel_rl.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.8976F, -1.5708F));
        wheel_rl.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.4488F, -1.5708F));
        wheel_rl.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, -1.5708F));
        wheel_rl.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.4488F, -1.5708F));
        wheel_rl.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.8976F, -1.5708F));
        wheel_rl.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(42, 30).addBox(-0.5889F, -2.58F, -0.682F, 1.1777F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -1.3464F, -1.5708F));
        wheel_rl.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(45, 33).addBox(-0.2465F, -0.5952F, -0.99F, 0.4931F, 0.5952F, 1.98F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -1.1781F, 1.5708F));
        wheel_rl.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(45, 33).addBox(-0.2465F, -0.5952F, -0.99F, 0.4931F, 0.5952F, 1.98F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.3927F, 1.5708F));
        wheel_rl.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(45, 33).addBox(-0.2465F, -0.5952F, -0.99F, 0.4931F, 0.5952F, 1.98F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.3927F, 1.5708F));
        wheel_rl.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(45, 33).addBox(-0.2465F, -0.5952F, -0.99F, 0.4931F, 0.5952F, 1.98F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 1.1781F, 1.5708F));
        wheel_rl.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(45, 33).addBox(-0.2465F, -0.5952F, -0.99F, 0.4931F, 0.5952F, 1.98F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 1.1781F, -1.5708F));
        wheel_rl.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(45, 33).addBox(-0.2465F, -0.5952F, -0.99F, 0.4931F, 0.5952F, 1.98F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.3927F, -1.5708F));
        wheel_rl.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(45, 33).addBox(-0.2465F, -0.5952F, -0.99F, 0.4931F, 0.5952F, 1.98F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.3927F, -1.5708F));
        wheel_rl.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(45, 33).addBox(-0.2465F, -0.5952F, -0.99F, 0.4931F, 0.5952F, 1.98F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -1.1781F, -1.5708F));
        wheel_rl.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(105, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(0.99F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(105, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-0.99F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(115, 11).addBox(-0.1432F, -1.45F, -0.248F, 0.2864F, 2.9F, 0.248F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0472F, 1.5708F));
        wheel_rl.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(115, 11).addBox(-0.1432F, -1.45F, -0.248F, 0.2864F, 2.9F, 0.248F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 1.5708F));
        wheel_rl.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(115, 11).addBox(-0.1432F, -1.45F, -0.248F, 0.2864F, 2.9F, 0.248F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0472F, 1.5708F));
        wheel_rl.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(115, 11).addBox(-0.1432F, -1.45F, -0.248F, 0.2864F, 2.9F, 0.248F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0472F, -1.5708F));
        wheel_rl.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(115, 11).addBox(-0.1432F, -1.45F, -0.248F, 0.2864F, 2.9F, 0.248F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5708F));
        wheel_rl.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(115, 11).addBox(-0.1432F, -1.45F, -0.248F, 0.2864F, 2.9F, 0.248F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0472F, -1.5708F));
        wheel_rl.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(78, 50).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(1.45F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(78, 50).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(-1.45F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(50, 33).addBox(-0.374F, -1.932F, -0.186F, 0.748F, 1.7832F, 0.372F, NSWEU), PartPose.offsetAndRotation(0.0F, -0.248F, 0.0F, 0.2269F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(50, 33).addBox(-0.374F, -1.932F, -0.186F, 0.748F, 1.7832F, 0.372F, NSWE), PartPose.offsetAndRotation(0.0F, -0.248F, 0.0F, -0.2269F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(50, 33).addBox(-0.374F, -1.932F, -0.186F, 0.748F, 1.7832F, 0.372F, NSWEU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.248F, -1.3439F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(50, 33).addBox(-0.374F, -1.932F, -0.186F, 0.748F, 1.7832F, 0.372F, NSWEU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.248F, -1.7977F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(50, 33).addBox(-0.374F, -1.932F, -0.186F, 0.748F, 1.7832F, 0.372F, NSWEU), PartPose.offsetAndRotation(0.0F, 0.248F, 0.0F, -2.9147F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(50, 33).addBox(-0.374F, -1.932F, -0.186F, 0.748F, 1.7832F, 0.372F, NSWE), PartPose.offsetAndRotation(0.0F, 0.248F, 0.0F, 2.9147F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(50, 33).addBox(-0.374F, -1.932F, -0.186F, 0.748F, 1.7832F, 0.372F, NSWEU), PartPose.offsetAndRotation(0.0F, 0.0F, -0.248F, 1.7977F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(50, 33).addBox(-0.374F, -1.932F, -0.186F, 0.748F, 1.7832F, 0.372F, NSWE), PartPose.offsetAndRotation(0.0F, 0.0F, -0.248F, 1.3439F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(44, 0).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(1.12F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(44, 0).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(-1.12F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
    }
}
