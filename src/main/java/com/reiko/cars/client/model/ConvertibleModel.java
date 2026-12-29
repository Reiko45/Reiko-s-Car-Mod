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
 * Convertible: the same model as {@code blockbench/convertible.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/convertible.png}, by {@code tools/models/build.py convertible}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class ConvertibleModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> DU = EnumSet.of(Direction.DOWN, Direction.UP);
    private static final Set<Direction> EDU = EnumSet.of(Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> NDU = EnumSet.of(Direction.NORTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NED = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NEDU = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN, Direction.UP);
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
    private static final Set<Direction> NWD = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWED = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> S = EnumSet.of(Direction.SOUTH);
    private static final Set<Direction> SD = EnumSet.of(Direction.SOUTH, Direction.DOWN);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SE = EnumSet.of(Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> SED = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SEU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.UP);
    private static final Set<Direction> SWDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWED = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> SWU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> WDU = EnumSet.of(Direction.WEST, Direction.DOWN, Direction.UP);

    private ConvertibleModel() {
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
        return LayerDefinition.create(mesh, 256, 128);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(126, 58).addBox(-9.2F, -6.6F, -28.6F, 18.4F, 2.0F, 0.0F, N)
            .texOffs(219, 48).addBox(-9.2F, -8.8F, -28.6F, 18.4F, 2.2F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(104, 66).addBox(-2.0081F, -0.8631F, 0.0F, 4.1142F, 1.5852F, 0.0F, N), PartPose.offsetAndRotation(-9.35F, -4.0F, -27.6F, 0.4097F, 0.6535F, -0.1217F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(113, 66).addBox(-2.1062F, -0.8631F, 0.0F, 4.1142F, 1.5852F, 0.0F, N), PartPose.offsetAndRotation(9.35F, -4.0F, -27.6F, 0.4097F, -0.6535F, 0.1217F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(64, 55).addBox(-1.7615F, -1.4489F, 0.0F, 3.5991F, 2.6089F, 0.0F, N), PartPose.offsetAndRotation(-10.15F, -5.75F, -27.6F, 0.1407F, 0.6871F, 0.0056F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(72, 55).addBox(-1.8376F, -1.4489F, 0.0F, 3.5991F, 2.6089F, 0.0F, N), PartPose.offsetAndRotation(10.15F, -5.75F, -27.6F, 0.1407F, -0.6871F, -0.0056F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(80, 55).addBox(-1.9781F, -1.2287F, 0.0F, 3.8488F, 2.7359F, 0.0F, N), PartPose.offsetAndRotation(-10.2F, -8.15F, -27.6F, 0.1894F, 0.6492F, 0.4657F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(88, 55).addBox(-1.8707F, -1.2287F, 0.0F, 3.8488F, 2.7359F, 0.0F, N), PartPose.offsetAndRotation(10.2F, -8.15F, -27.6F, 0.1894F, -0.6492F, -0.4657F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(122, 66).addBox(-2.0525F, -0.978F, 0.0F, 4.1121F, 1.871F, 0.0F, N), PartPose.offsetAndRotation(-11.4F, -3.8F, -24.8F, 0.3665F, 1.2049F, -0.198F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(131, 66).addBox(-2.0596F, -0.978F, 0.0F, 4.1121F, 1.871F, 0.0F, N), PartPose.offsetAndRotation(11.4F, -3.8F, -24.8F, 0.3665F, -1.2049F, 0.198F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(96, 55).addBox(-1.9129F, -1.5218F, 0.0F, 3.8629F, 2.9048F, 0.0F, N), PartPose.offsetAndRotation(-12.05F, -5.925F, -24.8F, 0.0379F, 1.2272F, -0.0684F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(104, 55).addBox(-1.95F, -1.5218F, 0.0F, 3.8629F, 2.9048F, 0.0F, N), PartPose.offsetAndRotation(12.05F, -5.925F, -24.8F, 0.0379F, -1.2272F, 0.0684F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(129, 48).addBox(-1.919F, -1.9278F, 0.0F, 3.7959F, 3.5113F, 0.0F, N), PartPose.offsetAndRotation(-11.875F, -8.85F, -24.8F, -0.0464F, 1.2912F, 0.1584F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(137, 48).addBox(-1.8769F, -1.9278F, 0.0F, 3.7959F, 3.5113F, 0.0F, N), PartPose.offsetAndRotation(11.875F, -8.85F, -24.8F, -0.0464F, -1.2912F, -0.1584F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(201, 66).addBox(-1.8803F, -0.9732F, 0.0F, 3.7671F, 1.7689F, 0.0F, N), PartPose.offsetAndRotation(-10.975F, -10.95F, -24.8F, 0.0438F, 1.2917F, 0.8532F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(209, 66).addBox(-1.8868F, -0.9732F, 0.0F, 3.7671F, 1.7689F, 0.0F, N), PartPose.offsetAndRotation(10.975F, -10.95F, -24.8F, 0.0438F, -1.2917F, -0.8532F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(240, 64).addBox(-3.0054F, -0.9434F, 0.0F, 6.0108F, 1.8868F, 0.0F, N), PartPose.offsetAndRotation(-12.2F, -3.65F, -20.0F, 0.0949F, 1.5335F, -0.4636F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(0, 66).addBox(-3.0054F, -0.9434F, 0.0F, 6.0108F, 1.8868F, 0.0F, N), PartPose.offsetAndRotation(12.2F, -3.65F, -20.0F, 0.0949F, -1.5335F, 0.4636F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(28, 48).addBox(-3.0574F, -1.5273F, 0.0F, 6.1099F, 3.2042F, 0.0F, N), PartPose.offsetAndRotation(-12.8F, -5.975F, -20.0F, 0.8248F, 1.5226F, 0.7599F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(199, 35).addBox(-3.271F, -1.9007F, 0.0F, 6.5025F, 4.1146F, 0.0F, N), PartPose.offsetAndRotation(-12.4F, -9.35F, -20.0F, 1.2825F, 1.4374F, 1.5489F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(213, 35).addBox(-3.2314F, -1.9007F, 0.0F, 6.5025F, 4.1146F, 0.0F, N), PartPose.offsetAndRotation(12.4F, -9.35F, -20.0F, 1.2825F, -1.4374F, -1.5489F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(13, 66).addBox(-3.1058F, -0.881F, 0.0F, 6.2117F, 1.7621F, 0.0F, N), PartPose.offsetAndRotation(-11.25F, -11.8F, -20.0F, 0.741F, 1.4382F, 1.5708F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(26, 66).addBox(-3.1058F, -0.881F, 0.0F, 6.2117F, 1.7621F, 0.0F, N), PartPose.offsetAndRotation(11.25F, -11.8F, -20.0F, 0.741F, -1.4382F, -1.5708F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(77, 62).addBox(-4.0137F, -0.9433F, 0.0F, 8.0275F, 1.8866F, 0.0F, N), PartPose.offsetAndRotation(-12.2F, -3.6F, -13.0F, -2.5831F, 1.5458F, 3.1416F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(94, 62).addBox(-4.0137F, -0.9433F, 0.0F, 8.0275F, 1.8866F, 0.0F, N), PartPose.offsetAndRotation(12.2F, -3.6F, -13.0F, -2.5831F, -1.5458F, -3.1416F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(0, 41).addBox(-4.0037F, -1.6031F, 0.0F, 8.0075F, 3.2062F, 0.0F, N), PartPose.offsetAndRotation(-12.8F, -6.0F, -13.0F, -3.0792F, 1.5458F, 3.1416F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(17, 41).addBox(-4.0037F, -1.6031F, 0.0F, 8.0075F, 3.2062F, 0.0F, N), PartPose.offsetAndRotation(12.8F, -6.0F, -13.0F, -3.0792F, -1.5458F, -3.1416F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(75, 35).addBox(-4.0117F, -2.1347F, 0.0F, 8.0253F, 4.1478F, 0.0F, N), PartPose.offsetAndRotation(-12.4F, -9.55F, -13.0F, 2.7542F, 1.5544F, 3.0051F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(92, 35).addBox(-4.0136F, -2.1347F, 0.0F, 8.0253F, 4.1478F, 0.0F, N), PartPose.offsetAndRotation(12.4F, -9.55F, -13.0F, 2.7542F, -1.5544F, -3.0051F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(111, 62).addBox(-4.0162F, -0.8845F, 0.0F, 8.0325F, 1.7689F, 0.0F, N), PartPose.offsetAndRotation(-11.25F, -12.1F, -13.0F, -2.3963F, 1.5458F, -1.5708F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(128, 62).addBox(-4.0162F, -0.8845F, 0.0F, 8.0325F, 1.7689F, 0.0F, N), PartPose.offsetAndRotation(11.25F, -12.1F, -13.0F, -2.3963F, -1.5458F, 1.5708F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(92, 60).addBox(-5.4548F, -0.9434F, 0.0F, 10.9096F, 1.8868F, 0.0F, N), PartPose.offsetAndRotation(-12.05F, -3.6F, -3.45F, -2.583F, 1.5616F, 3.1416F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(114, 60).addBox(-5.4548F, -0.9434F, 0.0F, 10.9096F, 1.8868F, 0.0F, N), PartPose.offsetAndRotation(12.05F, -3.6F, -3.45F, -2.583F, -1.5616F, -3.1416F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(203, 40).addBox(-5.4511F, -1.6031F, 0.0F, 10.9023F, 3.2062F, 0.0F, N), PartPose.offsetAndRotation(-12.65F, -6.0F, -3.45F, -3.0792F, 1.5616F, -3.1416F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(225, 40).addBox(-5.4511F, -1.6031F, 0.0F, 10.9023F, 3.2062F, 0.0F, N), PartPose.offsetAndRotation(12.65F, -6.0F, -3.45F, -3.0792F, -1.5616F, 3.1416F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(134, 40).addBox(-5.538F, -1.7983F, 0.0F, 11.0924F, 3.8995F, 0.0F, N), PartPose.offsetAndRotation(-12.325F, -9.35F, -3.45F, -1.7731F, 1.5163F, -1.5345F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(157, 40).addBox(-5.5544F, -1.7983F, 0.0F, 11.0924F, 3.8995F, 0.0F, N), PartPose.offsetAndRotation(12.325F, -9.35F, -3.45F, -1.7731F, -1.5163F, 1.5345F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(136, 60).addBox(-5.4912F, -0.884F, 0.0F, 10.9825F, 1.768F, 0.0F, N), PartPose.offsetAndRotation(-11.25F, -11.7F, -3.45F, -2.3969F, 1.5158F, -1.5708F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(158, 60).addBox(-5.4912F, -0.884F, 0.0F, 10.9825F, 1.768F, 0.0F, N), PartPose.offsetAndRotation(11.25F, -11.7F, -3.45F, -2.3969F, -1.5158F, 1.5708F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(66, 64).addBox(-3.5075F, -0.9434F, 0.0F, 7.015F, 1.8867F, 0.0F, N), PartPose.offsetAndRotation(-12.05F, -3.6F, 5.5F, 0.5586F, 1.5565F, 0.0F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(81, 64).addBox(-3.5075F, -0.9434F, 0.0F, 7.015F, 1.8867F, 0.0F, N), PartPose.offsetAndRotation(12.05F, -3.6F, 5.5F, 0.5586F, -1.5565F, 0.0F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(134, 44).addBox(-3.5018F, -1.6031F, 0.0F, 7.0036F, 3.2062F, 0.0F, N), PartPose.offsetAndRotation(-12.65F, -6.0F, 5.5F, 0.0624F, 1.5565F, 0.0F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(149, 44).addBox(-3.5018F, -1.6031F, 0.0F, 7.0036F, 3.2062F, 0.0F, N), PartPose.offsetAndRotation(12.65F, -6.0F, 5.5F, 0.0624F, -1.5565F, 0.0F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(164, 44).addBox(-3.6027F, -1.7496F, 0.0F, 7.194F, 3.7051F, 0.0F, N), PartPose.offsetAndRotation(-12.325F, -9.3F, 5.5F, 1.3254F, 1.5137F, 1.5708F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(179, 44).addBox(-3.5913F, -1.7496F, 0.0F, 7.194F, 3.7051F, 0.0F, N), PartPose.offsetAndRotation(12.325F, -9.3F, 5.5F, 1.3254F, -1.5137F, -1.5708F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(96, 64).addBox(-3.5399F, -0.8839F, 0.0F, 7.0799F, 1.7679F, 0.0F, N), PartPose.offsetAndRotation(-11.25F, -11.6F, 5.5F, 0.7446F, 1.5137F, 1.5708F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(111, 64).addBox(-3.5399F, -0.8839F, 0.0F, 7.0799F, 1.7679F, 0.0F, N), PartPose.offsetAndRotation(11.25F, -11.6F, 5.5F, 0.7446F, -1.5137F, -1.5708F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(145, 62).addBox(-4.0137F, -0.9433F, 0.0F, 8.0275F, 1.8866F, 0.0F, N), PartPose.offsetAndRotation(-12.2F, -3.6F, 13.0F, 0.5585F, 1.5458F, 0.0F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(162, 62).addBox(-4.0137F, -0.9433F, 0.0F, 8.0275F, 1.8866F, 0.0F, N), PartPose.offsetAndRotation(12.2F, -3.6F, 13.0F, 0.5585F, -1.5458F, 0.0F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(34, 44).addBox(-4.0462F, -1.6524F, 0.0F, 8.0899F, 3.4047F, 0.0F, N), PartPose.offsetAndRotation(-12.8F, -6.05F, 13.0F, 0.8298F, 1.535F, 0.7696F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(51, 44).addBox(-4.0437F, -1.6524F, 0.0F, 8.0899F, 3.4047F, 0.0F, N), PartPose.offsetAndRotation(12.8F, -6.05F, 13.0F, 0.8298F, -1.535F, -0.7696F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(109, 35).addBox(-4.214F, -2.0037F, 0.0F, 8.3981F, 4.3214F, 0.0F, N), PartPose.offsetAndRotation(-12.4F, -9.65F, 13.0F, 1.2916F, 1.4704F, 1.5439F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(148, 35).addBox(-4.1842F, -2.0037F, 0.0F, 8.3981F, 4.3214F, 0.0F, N), PartPose.offsetAndRotation(12.4F, -9.65F, 13.0F, 1.2916F, -1.4704F, -1.5439F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(179, 62).addBox(-4.0797F, -0.8826F, 0.0F, 8.1593F, 1.7651F, 0.0F, N), PartPose.offsetAndRotation(-11.25F, -12.2F, 13.0F, 0.7429F, 1.4711F, 1.5708F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(196, 62).addBox(-4.0797F, -0.8826F, 0.0F, 8.1593F, 1.7651F, 0.0F, N), PartPose.offsetAndRotation(11.25F, -12.2F, 13.0F, 0.7429F, -1.4711F, -1.5708F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(156, 64).addBox(-3.2565F, -0.9434F, 0.0F, 6.5131F, 1.8868F, 0.0F, N), PartPose.offsetAndRotation(-12.15F, -3.7F, 20.25F, 3.1122F, 1.5154F, 2.5536F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(170, 64).addBox(-3.2565F, -0.9434F, 0.0F, 6.5131F, 1.8868F, 0.0F, N), PartPose.offsetAndRotation(12.15F, -3.7F, 20.25F, 3.1122F, -1.5154F, -2.5536F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(194, 44).addBox(-3.3026F, -1.6022F, 0.0F, 6.6114F, 3.404F, 0.0F, N), PartPose.offsetAndRotation(-12.75F, -6.1F, 20.25F, -2.5123F, 1.5138F, -2.5739F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(208, 44).addBox(-3.3088F, -1.6022F, 0.0F, 6.6114F, 3.404F, 0.0F, N), PartPose.offsetAndRotation(12.75F, -6.1F, 20.25F, -2.5123F, -1.5138F, 2.5739F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(227, 35).addBox(-3.4304F, -2.0474F, 0.0F, 6.8777F, 4.3234F, 0.0F, N), PartPose.offsetAndRotation(-12.375F, -9.7F, 20.25F, -1.9599F, 1.474F, -1.7251F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(241, 35).addBox(-3.4473F, -2.0474F, 0.0F, 6.8777F, 4.3234F, 0.0F, N), PartPose.offsetAndRotation(12.375F, -9.7F, 20.25F, -1.9599F, -1.474F, 1.7251F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(184, 64).addBox(-3.319F, -0.8829F, 0.0F, 6.6379F, 1.7657F, 0.0F, N), PartPose.offsetAndRotation(-11.25F, -12.3F, 20.25F, -2.3983F, 1.4787F, -1.5708F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(198, 64).addBox(-3.319F, -0.8829F, 0.0F, 6.6379F, 1.7657F, 0.0F, N), PartPose.offsetAndRotation(11.25F, -12.3F, 20.25F, -2.3983F, -1.4787F, 1.5708F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(140, 66).addBox(-2.2404F, -0.8759F, 0.0F, 4.4951F, 1.8622F, 0.0F, N), PartPose.offsetAndRotation(-11.225F, -3.95F, 25.45F, -2.7338F, 1.1765F, 3.0146F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(149, 66).addBox(-2.2546F, -0.8759F, 0.0F, 4.4951F, 1.8622F, 0.0F, N), PartPose.offsetAndRotation(11.225F, -3.95F, 25.45F, -2.7338F, -1.1765F, -3.0146F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(111, 48).addBox(-2.0999F, -1.5959F, 0.0F, 4.2187F, 3.0039F, 0.0F, N), PartPose.offsetAndRotation(-11.85F, -6.1F, 25.45F, 3.124F, 1.2055F, 3.016F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(120, 48).addBox(-2.1188F, -1.5959F, 0.0F, 4.2187F, 3.0039F, 0.0F, N), PartPose.offsetAndRotation(11.85F, -6.1F, 25.45F, 3.124F, -1.2055F, -3.016F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(91, 48).addBox(-2.3531F, -1.7006F, 0.0F, 4.7614F, 3.8193F, 0.0F, N), PartPose.offsetAndRotation(-11.675F, -9.2F, 25.45F, -2.6459F, 1.1923F, -2.4256F));
        body.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(101, 48).addBox(-2.4083F, -1.7006F, 0.0F, 4.7614F, 3.8193F, 0.0F, N), PartPose.offsetAndRotation(11.675F, -9.2F, 25.45F, -2.6459F, -1.1923F, 2.4256F));
        body.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(158, 66).addBox(-2.0734F, -0.9894F, 0.0F, 4.1732F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(-10.8F, -11.45F, 25.45F, 3.0949F, 1.2225F, -2.4059F));
        body.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(167, 66).addBox(-2.0998F, -0.9894F, 0.0F, 4.1732F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(10.8F, -11.45F, 25.45F, 3.0949F, -1.2225F, 2.4059F));
        body.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(30, 70).addBox(-1.2669F, -0.9074F, 0.0F, 2.4824F, 1.6395F, 0.0F, N), PartPose.offsetAndRotation(-9.65F, -4.3F, 28.1F, -2.9439F, 0.7225F, 2.7922F));
        body.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(35, 70).addBox(-1.2155F, -0.9074F, 0.0F, 2.4824F, 1.6395F, 0.0F, N), PartPose.offsetAndRotation(9.65F, -4.3F, 28.1F, -2.9439F, -0.7225F, -2.7922F));
        body.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(151, 55).addBox(-1.1951F, -1.1016F, 0.0F, 2.6772F, 2.1336F, 0.0F, N), PartPose.offsetAndRotation(-10.325F, -6.05F, 28.1F, -2.3915F, -0.0202F, -1.7423F));
        body.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(157, 55).addBox(-1.4821F, -1.1016F, 0.0F, 2.6772F, 2.1336F, 0.0F, N), PartPose.offsetAndRotation(10.325F, -6.05F, 28.1F, -2.3915F, 0.0202F, 1.7423F));
        body.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(249, 54).addBox(-1.7918F, -1.0672F, 0.0F, 3.1898F, 2.1842F, 0.0F, N), PartPose.offsetAndRotation(-10.3F, -8.5F, 28.1F, 2.4302F, -0.0123F, 1.7465F));
        body.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(144, 55).addBox(-1.398F, -1.0672F, 0.0F, 3.1898F, 2.1842F, 0.0F, N), PartPose.offsetAndRotation(10.3F, -8.5F, 28.1F, 2.4302F, 0.0123F, -1.7465F));
        body.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(71, 52).addBox(-4.0235F, -1.1179F, 0.0F, 8.0622F, 2.2712F, 0.0F, N), PartPose.offsetAndRotation(-9.5F, -12.6F, 13.0F, 0.2368F, -1.495F, -1.6284F));
        body.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(88, 52).addBox(-4.0235F, -1.1534F, 0.0F, 8.0622F, 2.2712F, 0.0F, N), PartPose.offsetAndRotation(9.5F, -12.6F, 13.0F, -0.2368F, -1.495F, -1.5132F));
        body.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(164, 21).addBox(-4.2127F, -4.0094F, 0.0F, 8.4299F, 8.0291F, 0.0F, N), PartPose.offsetAndRotation(-4.2F, -12.525F, 13.0F, -1.5022F, -0.0012F, -0.0298F));
        body.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(181, 21).addBox(-4.2172F, -4.0094F, 0.0F, 8.4299F, 8.0291F, 0.0F, N), PartPose.offsetAndRotation(4.2F, -12.525F, 13.0F, -1.5022F, 0.0012F, 0.0298F));
        body.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(195, 54).addBox(-3.3169F, -1.1535F, 0.0F, 6.623F, 2.337F, 0.0F, N), PartPose.offsetAndRotation(-9.5F, -12.55F, 20.25F, 2.7952F, 1.462F, -1.611F));
        body.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(209, 54).addBox(-3.3169F, -1.1835F, 0.0F, 6.623F, 2.337F, 0.0F, N), PartPose.offsetAndRotation(9.5F, -12.55F, 20.25F, -2.7952F, 1.462F, -1.5306F));
        body.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(68, 22).addBox(-4.2238F, -3.2745F, 0.0F, 8.4476F, 6.5489F, 0.0F, N), PartPose.offsetAndRotation(-4.2F, -12.4F, 20.25F, -1.6931F, 0.0F, -0.0476F));
        body.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(85, 22).addBox(-4.2238F, -3.2745F, 0.0F, 8.4476F, 6.5489F, 0.0F, N), PartPose.offsetAndRotation(4.2F, -12.4F, 20.25F, -1.6931F, 0.0F, 0.0476F));
        body.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(44, 55).addBox(-2.4796F, -1.4F, 0.0F, 4.9886F, 2.595F, 0.0F, N), PartPose.offsetAndRotation(-9.025F, -11.675F, 25.45F, -2.1064F, -1.1809F, 0.7614F));
        body.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(54, 55).addBox(-2.509F, -1.4F, 0.0F, 4.9886F, 2.595F, 0.0F, N), PartPose.offsetAndRotation(9.025F, -11.675F, 25.45F, -2.1064F, 1.1809F, -0.7614F));
        body.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(165, 35).addBox(-4.4818F, -2.0155F, 0.0F, 8.4095F, 4.0258F, 0.0F, N), PartPose.offsetAndRotation(-3.9F, -11.525F, 25.45F, -1.816F, 0.0006F, -0.045F));
        body.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(182, 35).addBox(-3.9277F, -2.0155F, 0.0F, 8.4095F, 4.0258F, 0.0F, N), PartPose.offsetAndRotation(3.9F, -11.525F, 25.45F, -1.816F, -0.0006F, 0.045F));
        body.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(217, 66).addBox(-1.6715F, -0.8512F, 0.0F, 3.7184F, 1.782F, 0.0F, N), PartPose.offsetAndRotation(-7.975F, -10.55F, 28.1F, 2.2121F, 0.0269F, -2.9945F));
        body.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(225, 66).addBox(-2.0469F, -0.8512F, 0.0F, 3.7184F, 1.782F, 0.0F, N), PartPose.offsetAndRotation(7.975F, -10.55F, 28.1F, 2.2121F, -0.0269F, 2.9945F));
        body.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(126, 64).addBox(-3.426F, -0.8951F, 0.0F, 7.2059F, 1.842F, 0.0F, N), PartPose.offsetAndRotation(-3.4F, -10.5F, 28.1F, 2.2417F, -0.006F, 3.1075F));
        body.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(141, 64).addBox(-3.7799F, -0.8951F, 0.0F, 7.2059F, 1.842F, 0.0F, N), PartPose.offsetAndRotation(3.4F, -10.5F, 28.1F, 2.2417F, 0.006F, -3.1075F));
        body.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(86, 58).addBox(-9.8F, -1.0F, 0.0F, 19.6F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -6.0F, 28.8F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(178, 51).addBox(-9.8F, -1.1F, 0.0F, 19.6F, 2.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -8.1F, 28.8F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(245, 0).addBox(10.05F, 0.0F, -12.35F, 1.9F, 8.9F, 0.95F, NSEU)
            .texOffs(245, 10).addBox(10.05F, -9.0F, -12.35F, 1.9F, 9.0F, 0.95F, NSED)
            .texOffs(230, 11).addBox(-11.95F, 0.0F, -12.35F, 1.9F, 8.9F, 0.95F, NSWU)
            .texOffs(236, 11).addBox(-11.95F, -9.0F, -12.35F, 1.9F, 9.0F, 0.95F, NSWD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(155, 71).addBox(-8.6F, -4.6F, -28.6F, 17.2F, 1.0F, 0.0F, N)
            .texOffs(119, 71).addBox(-8.8F, -9.6F, -28.6F, 17.6F, 0.8F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(185, 66).addBox(-1.8347F, -0.7524F, 0.0F, 3.6335F, 1.368F, 0.0F, N), PartPose.offsetAndRotation(-9.55F, -9.85F, -27.6F, -0.1966F, 0.6405F, 0.4636F));
        body_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(193, 66).addBox(-1.7988F, -0.7524F, 0.0F, 3.6335F, 1.368F, 0.0F, N), PartPose.offsetAndRotation(9.55F, -9.85F, -27.6F, -0.1966F, -0.6405F, -0.4636F));
        body_detail.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(188, 72).addBox(-0.9434F, -0.05F, 0.0F, 1.8868F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(-12.1F, -3.6F, -8.95F, 1.5708F, 0.0F, 1.0122F));
        body_detail.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(192, 72).addBox(-0.9434F, -0.05F, 0.0F, 1.8868F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(12.1F, -3.6F, -8.95F, -1.5708F, 0.0F, 2.1294F));
        body_detail.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(140, 72).addBox(-1.6031F, -0.05F, 0.0F, 3.2062F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(-12.7F, -6.0F, -8.95F, 1.5708F, 0.0F, 1.5084F));
        body_detail.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(147, 72).addBox(-1.6031F, -0.05F, 0.0F, 3.2062F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(12.7F, -6.0F, -8.95F, -1.5708F, 0.0F, 1.6332F));
        body_detail.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(124, 72).addBox(-1.9526F, -0.05F, 0.0F, 3.9051F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(-12.35F, -9.5F, -8.95F, 1.5708F, 0.0F, 1.8034F));
        body_detail.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(132, 72).addBox(-1.9526F, -0.05F, 0.0F, 3.9051F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(12.35F, -9.5F, -8.95F, -1.5708F, 0.0F, 1.3382F));
        body_detail.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(196, 72).addBox(-0.8846F, -0.05F, 0.0F, 1.7692F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(-11.25F, -12.0F, -8.95F, 1.5708F, 0.0F, 2.3962F));
        body_detail.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(200, 72).addBox(-0.8846F, -0.05F, 0.0F, 1.7692F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(11.25F, -12.0F, -8.95F, -1.5708F, 0.0F, 0.7454F));
        body_detail.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(40, 70).addBox(-1.2599F, -0.6361F, 0.0F, 2.4836F, 1.3446F, 0.0F, N), PartPose.offsetAndRotation(-9.6F, -10.25F, 28.1F, 3.1215F, 0.6152F, -2.3911F));
        body_detail.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(45, 70).addBox(-1.2237F, -0.6361F, 0.0F, 2.4836F, 1.3446F, 0.0F, N), PartPose.offsetAndRotation(9.6F, -10.25F, 28.1F, 3.1215F, -0.6152F, 2.3911F));
        body_detail.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(161, 70).addBox(-9.3F, -0.5F, 0.0F, 18.6F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -4.5F, 28.8F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(199, 70).addBox(-9.3F, -0.4F, 0.0F, 18.6F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -9.6F, 28.8F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(190, 71).addBox(-6.4F, -0.0667F, 0.0F, 12.8F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -9.9333F, 28.8F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(240, 66).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSWDU), PartPose.offsetAndRotation(12.7F, -5.0F, -17.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(246, 66).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -17.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(0, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -17.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(6, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -17.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(12, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -17.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(18, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -17.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(24, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -17.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(30, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -17.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(36, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -17.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(42, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -17.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(48, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSEDU), PartPose.offsetAndRotation(12.7F, -5.0F, -17.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(54, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSWDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -17.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(60, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -17.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(66, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -17.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(72, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -17.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(78, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -17.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(84, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -17.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(90, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -17.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(96, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -17.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(102, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -17.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(108, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -17.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(114, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSEDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -17.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(120, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSWDU), PartPose.offsetAndRotation(12.7F, -5.0F, 17.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(126, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 17.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(132, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 17.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(138, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 17.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(144, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 17.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(150, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 17.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(156, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 17.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(162, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 17.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(168, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 17.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(174, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 17.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(180, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSEDU), PartPose.offsetAndRotation(12.7F, -5.0F, 17.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(186, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSWDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 17.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(192, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 17.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(198, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 17.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(204, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 17.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(210, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 17.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(216, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 17.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(222, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 17.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(228, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 17.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(234, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 17.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(240, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 17.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(246, 68).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.55F, 0.9F, NSEDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 17.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(170, 48).addBox(-0.6823F, -1.5F, -2.1F, 1.3647F, 3.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(9.4F, -9.4F, -26.6F, -1.5708F, 0.0F, 0.3142F));
        body_detail.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(170, 48).addBox(-0.6823F, -1.5F, -2.1F, 1.3647F, 3.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(9.4F, -9.4F, -26.6F, -1.5708F, 0.0F, 0.9425F));
        body_detail.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(170, 48).addBox(-0.6823F, -1.5F, -2.1F, 1.3647F, 3.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(9.4F, -9.4F, -26.6F, -1.5708F, 0.0F, 1.5708F));
        body_detail.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(170, 48).addBox(-0.6823F, -1.5F, -2.1F, 1.3647F, 3.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(9.4F, -9.4F, -26.6F, -1.5708F, 0.0F, 2.1991F));
        body_detail.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(170, 48).addBox(-0.6823F, -1.5F, -2.1F, 1.3647F, 3.0F, 0.6F, NDU), PartPose.offsetAndRotation(9.4F, -9.4F, -26.6F, -1.5708F, 0.0F, 2.8274F));
        body_detail.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(170, 48).addBox(-0.6823F, -1.5F, -2.1F, 1.3647F, 3.0F, 0.6F, NWD), PartPose.offsetAndRotation(9.4F, -9.4F, -26.6F, -1.5708F, 0.0F, -2.8274F));
        body_detail.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(170, 48).addBox(-0.6823F, -1.5F, -2.1F, 1.3647F, 3.0F, 0.6F, NWD), PartPose.offsetAndRotation(9.4F, -9.4F, -26.6F, -1.5708F, 0.0F, -2.1991F));
    }

    private static void body2(PartDefinition root) {
        PartDefinition body = root.getChild("body");
        PartDefinition body_detail = root.getChild("body").getChild("detail");
        body_detail.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(170, 48).addBox(-0.6823F, -1.5F, -2.1F, 1.3647F, 3.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(9.4F, -9.4F, -26.6F, -1.5708F, 0.0F, -1.5708F));
        body_detail.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(170, 48).addBox(-0.6823F, -1.5F, -2.1F, 1.3647F, 3.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(9.4F, -9.4F, -26.6F, -1.5708F, 0.0F, -0.9425F));
        body_detail.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(170, 48).addBox(-0.6823F, -1.5F, -2.1F, 1.3647F, 3.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(9.4F, -9.4F, -26.6F, -1.5708F, 0.0F, -0.3142F));
        body_detail.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(170, 48).addBox(-0.6823F, -1.5F, -2.1F, 1.3647F, 3.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(-9.4F, -9.4F, -26.6F, -1.5708F, 0.0F, 0.3142F));
        body_detail.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(170, 48).addBox(-0.6823F, -1.5F, -2.1F, 1.3647F, 3.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(-9.4F, -9.4F, -26.6F, -1.5708F, 0.0F, 0.9425F));
        body_detail.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(170, 48).addBox(-0.6823F, -1.5F, -2.1F, 1.3647F, 3.0F, 0.6F, NWDU), PartPose.offsetAndRotation(-9.4F, -9.4F, -26.6F, -1.5708F, 0.0F, 1.5708F));
        body_detail.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(170, 48).addBox(-0.6823F, -1.5F, -2.1F, 1.3647F, 3.0F, 0.6F, NSWD), PartPose.offsetAndRotation(-9.4F, -9.4F, -26.6F, -1.5708F, 0.0F, 2.1991F));
        body_detail.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(170, 48).addBox(-0.6823F, -1.5F, -2.1F, 1.3647F, 3.0F, 0.6F, NWD), PartPose.offsetAndRotation(-9.4F, -9.4F, -26.6F, -1.5708F, 0.0F, 2.8274F));
        body_detail.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(170, 48).addBox(-0.6823F, -1.5F, -2.1F, 1.3647F, 3.0F, 0.6F, NWDU), PartPose.offsetAndRotation(-9.4F, -9.4F, -26.6F, -1.5708F, 0.0F, -2.8274F));
        body_detail.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(170, 48).addBox(-0.6823F, -1.5F, -2.1F, 1.3647F, 3.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(-9.4F, -9.4F, -26.6F, -1.5708F, 0.0F, -2.1991F));
        body_detail.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(170, 48).addBox(-0.6823F, -1.5F, -2.1F, 1.3647F, 3.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(-9.4F, -9.4F, -26.6F, -1.5708F, 0.0F, -1.5708F));
        body_detail.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(170, 48).addBox(-0.6823F, -1.5F, -2.1F, 1.3647F, 3.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(-9.4F, -9.4F, -26.6F, -1.5708F, 0.0F, -0.9425F));
        body_detail.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(170, 48).addBox(-0.6823F, -1.5F, -2.1F, 1.3647F, 3.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(-9.4F, -9.4F, -26.6F, -1.5708F, 0.0F, -0.3142F));
        PartDefinition hood = body.addOrReplaceChild("hood", CubeListBuilder.create(), PartPose.offset(0.0F, -12.8412F, -8.9618F));
        hood.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(74, 66).addBox(-2.52F, -1.0776F, 0.0F, 4.6743F, 1.9129F, 0.0F, N), PartPose.offsetAndRotation(-7.9F, 2.7162F, -18.6382F, -1.0262F, 0.6825F, 0.5097F));
        hood.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(84, 66).addBox(-2.1544F, -1.0776F, 0.0F, 4.6743F, 1.9129F, 0.0F, N), PartPose.offsetAndRotation(7.9F, 2.7162F, -18.6382F, -1.0262F, -0.6825F, -0.5097F));
        hood.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(105, 52).addBox(-4.0365F, -1.1338F, 0.0F, 7.4016F, 2.3287F, 0.0F, N), PartPose.offsetAndRotation(-3.35F, 2.8662F, -18.6382F, -1.0853F, -0.0081F, -0.0117F));
        hood.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(120, 52).addBox(-3.3651F, -1.1338F, 0.0F, 7.4016F, 2.3287F, 0.0F, N), PartPose.offsetAndRotation(3.35F, 2.8662F, -18.6382F, -1.0853F, 0.0081F, 0.0117F));
        hood.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(24, 55).addBox(-2.2547F, -1.2516F, 0.0F, 4.5364F, 2.7304F, 0.0F, N), PartPose.offsetAndRotation(-9.15F, 1.7412F, -15.8382F, -1.1019F, 1.2309F, 0.7553F));
        hood.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(34, 55).addBox(-2.2818F, -1.2516F, 0.0F, 4.5364F, 2.7304F, 0.0F, N), PartPose.offsetAndRotation(9.15F, 1.7412F, -15.8382F, -1.1019F, -1.2309F, -0.7553F));
        hood.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(68, 44).addBox(-4.4308F, -1.8476F, 0.0F, 8.4197F, 3.7318F, 0.0F, N), PartPose.offsetAndRotation(-3.95F, 1.9412F, -15.8382F, -1.3457F, -0.0045F, -0.0516F));
        hood.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(85, 44).addBox(-3.9889F, -1.8476F, 0.0F, 8.4197F, 3.7318F, 0.0F, N), PartPose.offsetAndRotation(3.95F, 1.9412F, -15.8382F, -1.3457F, 0.0045F, 0.0516F));
        hood.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(223, 54).addBox(-3.0926F, -1.2065F, 0.0F, 6.1853F, 2.413F, 0.0F, N), PartPose.offsetAndRotation(-9.5F, 0.9412F, -11.0382F, 0.4233F, -1.4382F, -1.5708F));
        hood.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(236, 54).addBox(-3.0926F, -1.2065F, 0.0F, 6.1853F, 2.413F, 0.0F, N), PartPose.offsetAndRotation(9.5F, 0.9412F, -11.0382F, 0.4233F, 1.4382F, 1.5708F));
        hood.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(34, 22).addBox(-4.2392F, -3.0264F, 0.0F, 8.4784F, 6.0528F, 0.0F, N), PartPose.offsetAndRotation(-4.2F, 1.1412F, -11.0382F, -1.4386F, 0.0F, -0.0713F));
        hood.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(51, 22).addBox(-4.2392F, -3.0264F, 0.0F, 8.4784F, 6.0528F, 0.0F, N), PartPose.offsetAndRotation(4.2F, 1.1412F, -11.0382F, -1.4386F, 0.0F, 0.0713F));
        hood.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(37, 52).addBox(-4.0177F, -1.14F, 0.0F, 8.0467F, 2.385F, 0.0F, N), PartPose.offsetAndRotation(-9.5F, 0.4412F, -4.0382F, -0.6849F, 1.5397F, 1.1519F));
        hood.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(54, 52).addBox(-4.0177F, -1.245F, 0.0F, 8.0467F, 2.385F, 0.0F, N), PartPose.offsetAndRotation(9.5F, 0.4412F, -4.0382F, 0.6849F, 1.5397F, 1.9897F));
        hood.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(93, 13).addBox(-4.2302F, -4.0128F, 0.0F, 8.4572F, 8.0222F, 0.0F, N), PartPose.offsetAndRotation(-4.2F, 0.4662F, -4.0382F, -1.5023F, -0.0004F, -0.0654F));
        hood.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(147, 21).addBox(-4.227F, -4.0128F, 0.0F, 8.4572F, 8.0222F, 0.0F, N), PartPose.offsetAndRotation(4.2F, 0.4662F, -4.0382F, -1.5023F, 0.0004F, 0.0654F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(180, 40).addBox(-5.2F, -7.8F, -29.0F, 10.4F, 2.8F, 1.0F, CubeDeformation.NONE)
            .texOffs(0, 31).addBox(-3.4F, -8.3F, 28.8F, 6.8F, 3.8F, 0.3F, CubeDeformation.NONE)
            .texOffs(54, 48).addBox(-3.0F, -7.9F, 28.9F, 6.0F, 3.0F, 0.4F, SWEDU)
            .texOffs(67, 48).addBox(-3.1F, -5.4F, -30.0F, 6.2F, 2.8F, 0.3F, CubeDeformation.NONE)
            .texOffs(0, 55).addBox(-2.7F, -5.0F, -30.2F, 5.4F, 2.0F, 0.4F, NWEDU)
            .texOffs(85, 70).addBox(12.15F, -15.05F, -5.7F, 1.5F, 1.5F, 0.15F, SE)
            .texOffs(89, 70).addBox(-13.65F, -15.05F, -5.7F, 1.5F, 1.5F, 0.15F, SE)
            .texOffs(15, 13).addBox(-10.2F, -11.4F, -10.6F, 20.4F, 8.2F, 0.6F, NSWEU)
            .texOffs(57, 29).addBox(-10.2F, -13.0F, -10.8F, 20.4F, 1.2F, 4.4F, CubeDeformation.NONE)
            .texOffs(148, 30).addBox(-10.2F, -11.8F, -9.6F, 20.4F, 2.2F, 2.8F, SWU)
            .texOffs(37, 40).addBox(-10.2F, -9.6F, -9.6F, 20.4F, 1.6F, 2.0F, SWEU)
            .texOffs(57, 35).addBox(3.0F, -14.0F, -8.8F, 6.0F, 1.6F, 2.7F, NSWED)
            .texOffs(178, 48).addBox(-9.9F, -11.6F, -6.85F, 19.8F, 1.8F, 0.2F, SD)
            .texOffs(147, 11).addBox(-10.2F, -12.2F, 8.8F, 20.4F, 9.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(195, 30).addBox(0.0F, -13.9F, 10.0F, 10.4F, 1.7F, 2.4F, NSEDU)
            .texOffs(221, 30).addBox(-10.4F, -13.9F, 10.0F, 10.4F, 1.7F, 2.4F, NSWDU), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSWDU), PartPose.offsetAndRotation(11.15F, -5.0F, -17.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSD), PartPose.offsetAndRotation(11.15F, -5.0F, -17.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSD), PartPose.offsetAndRotation(11.15F, -5.0F, -17.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSD), PartPose.offsetAndRotation(11.15F, -5.0F, -17.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSD), PartPose.offsetAndRotation(11.15F, -5.0F, -17.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSD), PartPose.offsetAndRotation(11.15F, -5.0F, -17.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSD), PartPose.offsetAndRotation(11.15F, -5.0F, -17.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(11.15F, -5.0F, -17.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(15, 0).addBox(-6.2F, -6.2F, 0.0F, 12.4F, 12.4F, 0.0F, N), PartPose.offsetAndRotation(9.6F, -5.0F, -17.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSWDU), PartPose.offsetAndRotation(-11.15F, -5.0F, -17.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSU), PartPose.offsetAndRotation(-11.15F, -5.0F, -17.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSU), PartPose.offsetAndRotation(-11.15F, -5.0F, -17.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSU), PartPose.offsetAndRotation(-11.15F, -5.0F, -17.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSU), PartPose.offsetAndRotation(-11.15F, -5.0F, -17.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSU), PartPose.offsetAndRotation(-11.15F, -5.0F, -17.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSU), PartPose.offsetAndRotation(-11.15F, -5.0F, -17.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(-11.15F, -5.0F, -17.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(40, 0).addBox(-6.2F, -6.2F, 0.0F, 12.4F, 12.4F, 0.0F, N), PartPose.offsetAndRotation(-9.6F, -5.0F, -17.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSWDU), PartPose.offsetAndRotation(11.15F, -5.0F, 17.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSD), PartPose.offsetAndRotation(11.15F, -5.0F, 17.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSD), PartPose.offsetAndRotation(11.15F, -5.0F, 17.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSD), PartPose.offsetAndRotation(11.15F, -5.0F, 17.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSD), PartPose.offsetAndRotation(11.15F, -5.0F, 17.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSD), PartPose.offsetAndRotation(11.15F, -5.0F, 17.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSD), PartPose.offsetAndRotation(11.15F, -5.0F, 17.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(11.15F, -5.0F, 17.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(65, 0).addBox(-6.2F, -6.2F, 0.0F, 12.4F, 12.4F, 0.0F, N), PartPose.offsetAndRotation(9.6F, -5.0F, 17.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSWDU), PartPose.offsetAndRotation(-11.15F, -5.0F, 17.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSU), PartPose.offsetAndRotation(-11.15F, -5.0F, 17.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSU), PartPose.offsetAndRotation(-11.15F, -5.0F, 17.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSU), PartPose.offsetAndRotation(-11.15F, -5.0F, 17.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSU), PartPose.offsetAndRotation(-11.15F, -5.0F, 17.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSU), PartPose.offsetAndRotation(-11.15F, -5.0F, 17.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSU), PartPose.offsetAndRotation(-11.15F, -5.0F, 17.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(145, 48).addBox(-1.4188F, -1.55F, -6.4F, 2.8377F, 3.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(-11.15F, -5.0F, 17.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(90, 0).addBox(-6.2F, -6.2F, 0.0F, 12.4F, 12.4F, 0.0F, N), PartPose.offsetAndRotation(-9.6F, -5.0F, 17.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(115, 0).addBox(-10.4F, -5.012F, 0.0F, 20.8F, 10.024F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -17.2F, -7.2F, -0.4993F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(102, 44).addBox(-3.2664F, -1.2831F, 0.0F, 7.6557F, 3.8491F, 0.0F, N), PartPose.offsetAndRotation(10.2667F, -15.1333F, -6.0F, 1.5897F, -0.4602F, -1.7024F));
        trim.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(118, 44).addBox(-4.3893F, -1.2831F, 0.0F, 7.6557F, 3.8491F, 0.0F, N), PartPose.offsetAndRotation(-10.2667F, -15.1333F, -6.0F, 1.5897F, 0.4602F, 1.7024F));
        trim.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(157, 0).addBox(0.0F, 0.25F, -3.2F, 10.2F, 9.75F, 0.6F, NSEU)
            .texOffs(179, 0).addBox(0.0F, -9.4F, -3.2F, 10.2F, 9.65F, 0.6F, NSED)
            .texOffs(201, 0).addBox(-10.2F, 0.25F, -3.2F, 10.2F, 9.75F, 0.6F, NSWU)
            .texOffs(223, 0).addBox(-10.2F, -9.4F, -3.2F, 10.2F, 9.65F, 0.6F, NSWD)
            .texOffs(0, 0).addBox(-1.9F, -7.0F, -6.4F, 3.8F, 13.0F, 3.2F, NWED)
            .texOffs(47, 29).addBox(-1.7F, -7.0F, -7.7F, 3.4F, 5.5F, 1.3F, NWEDU)
            .texOffs(208, 57).addBox(-0.9F, 1.0F, -6.7F, 1.8F, 2.0F, 0.4F, NWEDU)
            .texOffs(107, 29).addBox(3.0F, -4.7F, -4.4F, 6.0F, 5.2F, 0.8F, EDU)
            .texOffs(121, 29).addBox(-9.0F, -4.7F, -4.4F, 6.0F, 5.2F, 0.8F, WDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(175, 57).addBox(5.0F, -12.8F, -4.75F, 2.0F, 1.6F, 0.75F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -2.9838F, 4.6592F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(232, 21).addBox(-3.2F, -3.35F, -0.7F, 6.4F, 6.7F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(6.0F, -5.1F, 1.85F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(222, 44).addBox(-1.2F, -6.55F, -9.3F, 5.9F, 2.35F, 1.0F, SWEDU)
            .texOffs(236, 44).addBox(-1.2F, -6.55F, -3.7F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(0, 45).addBox(-1.2F, -6.55F, 2.7F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(14, 45).addBox(-1.2F, -6.55F, 8.3F, 5.9F, 2.35F, 1.0F, NWEDU)
            .texOffs(198, 21).addBox(-8.0F, -11.8F, 9.75F, 8.0F, 8.0F, 0.5F, NSWU)
            .texOffs(57, 13).addBox(0.0F, -11.8F, 9.75F, 8.2F, 8.0F, 0.5F, NSEU)
            .texOffs(215, 21).addBox(-8.0F, -11.8F, -10.25F, 8.0F, 8.0F, 0.5F, NSWU)
            .texOffs(75, 13).addBox(0.0F, -11.8F, -10.25F, 8.2F, 8.0F, 0.5F, NSEU)
            .texOffs(181, 57).addBox(-6.8F, -7.0F, 9.55F, 2.4F, 2.4F, 0.3F, NED)
            .texOffs(187, 57).addBox(-6.8F, -7.0F, -9.85F, 2.4F, 2.4F, 0.3F, SED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(115, 11).addBox(2.9F, -14.5F, 4.3F, 6.2F, 9.1F, 1.4F, CubeDeformation.NONE)
            .texOffs(248, 20).addBox(8.3F, -12.5F, 3.5F, 1.0F, 5.9F, 2.0F, NWED)
            .texOffs(16, 22).addBox(2.7F, -12.5F, 3.5F, 1.0F, 5.9F, 2.0F, NSWED)
            .texOffs(0, 36).addBox(3.9F, -18.8F, 4.1F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE)
            .texOffs(131, 11).addBox(-9.1F, -14.5F, 4.3F, 6.2F, 9.1F, 1.4F, CubeDeformation.NONE)
            .texOffs(22, 22).addBox(-3.7F, -12.5F, 3.5F, 1.0F, 5.9F, 2.0F, NSWED)
            .texOffs(28, 22).addBox(-9.3F, -12.5F, 3.5F, 1.0F, 5.9F, 2.0F, NWED)
            .texOffs(12, 36).addBox(-8.1F, -18.8F, 4.1F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -1.3216F, -1.1638F, -0.2443F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(0, 22).addBox(-3.2F, -3.35F, -0.7F, 6.4F, 6.7F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-6.0F, -5.1F, 1.85F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(82, 40).addBox(0.0F, -0.6F, -1.2F, 10.1F, 1.2F, 2.4F, SEDU)
            .texOffs(108, 40).addBox(-10.1F, -0.6F, -1.2F, 10.1F, 1.2F, 2.4F, SWDU), PartPose.offsetAndRotation(0.0F, -13.0F, 13.4F, -0.1047F, 0.0F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(180, 60).addBox(-4.6F, -8.2F, -29.25F, 9.2F, 0.5F, 1.05F, CubeDeformation.NONE)
            .texOffs(201, 60).addBox(-4.6F, -5.1F, -29.25F, 9.2F, 0.5F, 1.05F, CubeDeformation.NONE)
            .texOffs(166, 48).addBox(4.85F, -7.8F, -29.25F, 0.5F, 2.8F, 1.05F, CubeDeformation.NONE)
            .texOffs(29, 30).addBox(4.7F, -6.4F, -30.5F, 1.0F, 3.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(29, 35).addBox(4.7F, -6.4F, 29.4F, 1.0F, 3.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(174, 48).addBox(-5.35F, -7.8F, -29.25F, 0.5F, 2.8F, 1.05F, NSWDU)
            .texOffs(24, 36).addBox(-5.7F, -6.4F, -30.5F, 1.0F, 3.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(33, 36).addBox(-5.7F, -6.4F, 29.4F, 1.0F, 3.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(50, 70).addBox(-10.4F, -6.8F, -28.2F, 1.4F, 1.2F, 0.8F, CubeDeformation.NONE)
            .texOffs(55, 70).addBox(9.0F, -6.8F, -28.2F, 1.4F, 1.2F, 0.8F, CubeDeformation.NONE)
            .texOffs(60, 70).addBox(-0.7F, -10.3F, -28.8F, 1.4F, 1.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(216, 71).addBox(-4.6F, -13.67F, 17.38F, 9.2F, 0.44F, 0.44F, CubeDeformation.NONE)
            .texOffs(236, 71).addBox(-4.6F, -13.07F, 20.98F, 9.2F, 0.44F, 0.44F, CubeDeformation.NONE)
            .texOffs(0, 72).addBox(-4.6F, -12.52F, 24.58F, 9.2F, 0.44F, 0.44F, CubeDeformation.NONE)
            .texOffs(250, 40).addBox(12.09F, -11.15F, 4.9F, 0.08F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(250, 44).addBox(-12.21F, -11.15F, 4.9F, 0.08F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(45, 58).addBox(-9.7F, -22.02F, -5.22F, 19.4F, 0.84F, 0.84F, CubeDeformation.NONE)
            .texOffs(0, 58).addBox(-10.8F, -13.22F, -10.02F, 21.6F, 0.84F, 0.84F, CubeDeformation.NONE)
            .texOffs(119, 70).addBox(-10.2F, -11.4F, -6.9F, 20.4F, 0.4F, 0.22F, S)
            .texOffs(12, 70).addBox(7.7F, -11.15F, -6.9F, 2.2F, 1.1F, 0.35F, S)
            .texOffs(18, 70).addBox(-9.9F, -11.15F, -6.9F, 2.2F, 1.1F, 0.35F, SE)
            .texOffs(24, 70).addBox(-4.7F, -11.15F, -6.9F, 2.2F, 1.1F, 0.35F, SE)
            .texOffs(63, 66).addBox(-8.6F, -9.5F, -7.7F, 5.2F, 1.2F, 0.3F, SEU)
            .texOffs(75, 70).addBox(0.2F, -6.52F, -0.6F, 1.2F, 0.14F, 1.2F, NSWED)
            .texOffs(80, 70).addBox(-1.4F, -6.52F, -0.6F, 1.2F, 0.14F, 1.2F, NSWED)
            .texOffs(212, 64).addBox(3.2F, -18.95F, 9.35F, 5.6F, 0.9F, 0.9F, CubeDeformation.NONE)
            .texOffs(226, 64).addBox(-8.8F, -18.95F, 9.35F, 5.6F, 0.9F, 0.9F, CubeDeformation.NONE)
            .texOffs(213, 57).addBox(-9.85F, -10.9F, -3.3F, 0.5F, 0.5F, 1.6F, NSED)
            .texOffs(218, 57).addBox(9.35F, -10.9F, -3.3F, 0.5F, 0.5F, 1.6F, NSWD)
            .texOffs(176, 66).addBox(-1.8F, -20.4F, -6.0F, 3.6F, 1.2F, 0.4F, CubeDeformation.NONE), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(252, 66).addBox(-0.6336F, -1.95F, -0.3F, 1.2672F, 0.45F, 0.6F, NDU), PartPose.offsetAndRotation(9.4F, -9.4F, -28.2F, 0.0F, 0.0F, 0.3142F));
        trim_detail.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(252, 66).addBox(-0.6336F, -1.95F, -0.3F, 1.2672F, 0.45F, 0.6F, NDU), PartPose.offsetAndRotation(9.4F, -9.4F, -28.2F, 0.0F, 0.0F, 0.9425F));
        trim_detail.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(252, 66).addBox(-0.6336F, -1.95F, -0.3F, 1.2672F, 0.45F, 0.6F, NDU), PartPose.offsetAndRotation(9.4F, -9.4F, -28.2F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(252, 66).addBox(-0.6336F, -1.95F, -0.3F, 1.2672F, 0.45F, 0.6F, NDU), PartPose.offsetAndRotation(9.4F, -9.4F, -28.2F, 0.0F, 0.0F, 2.1991F));
        trim_detail.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(252, 66).addBox(-0.6336F, -1.95F, -0.3F, 1.2672F, 0.45F, 0.6F, NDU), PartPose.offsetAndRotation(9.4F, -9.4F, -28.2F, 0.0F, 0.0F, 2.8274F));
        trim_detail.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(252, 66).addBox(-0.6336F, -1.95F, -0.3F, 1.2672F, 0.45F, 0.6F, NDU), PartPose.offsetAndRotation(9.4F, -9.4F, -28.2F, 0.0F, 0.0F, -2.8274F));
        trim_detail.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(252, 66).addBox(-0.6336F, -1.95F, -0.3F, 1.2672F, 0.45F, 0.6F, D), PartPose.offsetAndRotation(9.4F, -9.4F, -28.2F, 0.0F, 0.0F, -2.1991F));
        trim_detail.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(252, 66).addBox(-0.6336F, -1.95F, -0.3F, 1.2672F, 0.45F, 0.6F, NDU), PartPose.offsetAndRotation(9.4F, -9.4F, -28.2F, 0.0F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(252, 66).addBox(-0.6336F, -1.95F, -0.3F, 1.2672F, 0.45F, 0.6F, NDU), PartPose.offsetAndRotation(9.4F, -9.4F, -28.2F, 0.0F, 0.0F, -0.9425F));
        trim_detail.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(252, 66).addBox(-0.6336F, -1.95F, -0.3F, 1.2672F, 0.45F, 0.6F, NDU), PartPose.offsetAndRotation(9.4F, -9.4F, -28.2F, 0.0F, 0.0F, -0.3142F));
        trim_detail.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(135, 52).addBox(-3.2F, -0.7F, -0.4F, 6.4F, 1.4F, 0.8F, NSWDU), PartPose.offsetAndRotation(7.4F, -4.1F, -29.6F, 0.0F, -0.1745F, 0.0F));
        trim_detail.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(112, 55).addBox(-1.6F, -0.7F, -0.4F, 3.2F, 1.4F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.2F, -4.1F, -28.4F, 0.0F, -0.8378F, 0.0F));
        trim_detail.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(150, 52).addBox(-3.2F, -0.7F, -0.4F, 6.4F, 1.4F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(7.4F, -4.1F, 29.4F, 0.0F, 0.1745F, 0.0F));
        trim_detail.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(120, 55).addBox(-1.6F, -0.7F, -0.4F, 3.2F, 1.4F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.0F, -4.1F, 28.0F, 0.0F, 0.8378F, 0.0F));
        trim_detail.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(204, 72).addBox(-0.5592F, -1.35F, -0.3F, 1.1184F, 0.4F, 0.6F, NSDU), PartPose.offsetAndRotation(8.2F, -7.4F, 28.9F, 0.0F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(204, 72).addBox(-0.5592F, -1.35F, -0.3F, 1.1184F, 0.4F, 0.6F, NSDU), PartPose.offsetAndRotation(8.2F, -7.4F, 28.9F, 0.0F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(204, 72).addBox(-0.5592F, -1.35F, -0.3F, 1.1184F, 0.4F, 0.6F, NSDU), PartPose.offsetAndRotation(8.2F, -7.4F, 28.9F, 0.0F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(204, 72).addBox(-0.5592F, -1.35F, -0.3F, 1.1184F, 0.4F, 0.6F, NSDU), PartPose.offsetAndRotation(8.2F, -7.4F, 28.9F, 0.0F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(204, 72).addBox(-0.5592F, -1.35F, -0.3F, 1.1184F, 0.4F, 0.6F, NSD), PartPose.offsetAndRotation(8.2F, -7.4F, 28.9F, 0.0F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(204, 72).addBox(-0.5592F, -1.35F, -0.3F, 1.1184F, 0.4F, 0.6F, NSDU), PartPose.offsetAndRotation(8.2F, -7.4F, 28.9F, 0.0F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(204, 72).addBox(-0.5592F, -1.35F, -0.3F, 1.1184F, 0.4F, 0.6F, NSDU), PartPose.offsetAndRotation(8.2F, -7.4F, 28.9F, 0.0F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(204, 72).addBox(-0.5592F, -1.35F, -0.3F, 1.1184F, 0.4F, 0.6F, NSDU), PartPose.offsetAndRotation(8.2F, -7.4F, 28.9F, 0.0F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(231, 57).addBox(-0.2692F, -1.2F, -0.65F, 0.5385F, 2.4F, 0.25F, NSDU), PartPose.offsetAndRotation(3.4F, -3.4F, 30.0F, -1.5708F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(231, 57).addBox(-0.2692F, -1.2F, -0.65F, 0.5385F, 2.4F, 0.25F, NSDU), PartPose.offsetAndRotation(3.4F, -3.4F, 30.0F, -1.5708F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(231, 57).addBox(-0.2692F, -1.2F, -0.65F, 0.5385F, 2.4F, 0.25F, NSDU), PartPose.offsetAndRotation(3.4F, -3.4F, 30.0F, -1.5708F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(231, 57).addBox(-0.2692F, -1.2F, -0.65F, 0.5385F, 2.4F, 0.25F, NSDU), PartPose.offsetAndRotation(3.4F, -3.4F, 30.0F, -1.5708F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(231, 57).addBox(-0.2692F, -1.2F, -0.65F, 0.5385F, 2.4F, 0.25F, NSDU), PartPose.offsetAndRotation(3.4F, -3.4F, 30.0F, -1.5708F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(231, 57).addBox(-0.2692F, -1.2F, -0.65F, 0.5385F, 2.4F, 0.25F, NSDU), PartPose.offsetAndRotation(3.4F, -3.4F, 30.0F, -1.5708F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(231, 57).addBox(-0.2692F, -1.2F, -0.65F, 0.5385F, 2.4F, 0.25F, NSDU), PartPose.offsetAndRotation(3.4F, -3.4F, 30.0F, -1.5708F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(231, 57).addBox(-0.2692F, -1.2F, -0.65F, 0.5385F, 2.4F, 0.25F, NSDU), PartPose.offsetAndRotation(3.4F, -3.4F, 30.0F, -1.5708F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(0, 70).addBox(28.8F, -3.8875F, -3.8875F, 1.8F, 0.975F, 0.975F, CubeDeformation.NONE)
            .texOffs(6, 70).addBox(28.8F, -3.8875F, 2.9125F, 1.8F, 0.975F, 0.975F, CubeDeformation.NONE)
            .texOffs(154, 72).addBox(4.7F, -11.05F, -12.7F, 2.6F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(161, 72).addBox(4.7F, -11.05F, 12.25F, 2.6F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(39, 62).addBox(-8.4F, -12.6F, -10.6F, 8.65F, 0.9F, 0.8F, NSWD)
            .texOffs(222, 60).addBox(0.25F, -12.6F, -10.6F, 8.75F, 0.9F, 0.8F, NSED)
            .texOffs(58, 62).addBox(-8.4F, -12.6F, 9.8F, 8.65F, 0.9F, 0.8F, NSWD)
            .texOffs(0, 62).addBox(0.25F, -12.6F, 9.8F, 8.75F, 0.9F, 0.8F, NSED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(252, 66).addBox(-0.6336F, -1.95F, -0.3F, 1.2672F, 0.45F, 0.6F, NDU), PartPose.offsetAndRotation(-9.4F, -9.4F, -28.2F, 0.0F, 0.0F, 0.3142F));
        trim_detail.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(252, 66).addBox(-0.6336F, -1.95F, -0.3F, 1.2672F, 0.45F, 0.6F, NDU), PartPose.offsetAndRotation(-9.4F, -9.4F, -28.2F, 0.0F, 0.0F, 0.9425F));
        trim_detail.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(252, 66).addBox(-0.6336F, -1.95F, -0.3F, 1.2672F, 0.45F, 0.6F, NDU), PartPose.offsetAndRotation(-9.4F, -9.4F, -28.2F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(252, 66).addBox(-0.6336F, -1.95F, -0.3F, 1.2672F, 0.45F, 0.6F, DU), PartPose.offsetAndRotation(-9.4F, -9.4F, -28.2F, 0.0F, 0.0F, 2.1991F));
        trim_detail.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(252, 66).addBox(-0.6336F, -1.95F, -0.3F, 1.2672F, 0.45F, 0.6F, NDU), PartPose.offsetAndRotation(-9.4F, -9.4F, -28.2F, 0.0F, 0.0F, 2.8274F));
        trim_detail.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(252, 66).addBox(-0.6336F, -1.95F, -0.3F, 1.2672F, 0.45F, 0.6F, NDU), PartPose.offsetAndRotation(-9.4F, -9.4F, -28.2F, 0.0F, 0.0F, -2.8274F));
        trim_detail.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(252, 66).addBox(-0.6336F, -1.95F, -0.3F, 1.2672F, 0.45F, 0.6F, NDU), PartPose.offsetAndRotation(-9.4F, -9.4F, -28.2F, 0.0F, 0.0F, -2.1991F));
        trim_detail.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(252, 66).addBox(-0.6336F, -1.95F, -0.3F, 1.2672F, 0.45F, 0.6F, NDU), PartPose.offsetAndRotation(-9.4F, -9.4F, -28.2F, 0.0F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(252, 66).addBox(-0.6336F, -1.95F, -0.3F, 1.2672F, 0.45F, 0.6F, NDU), PartPose.offsetAndRotation(-9.4F, -9.4F, -28.2F, 0.0F, 0.0F, -0.9425F));
        trim_detail.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(252, 66).addBox(-0.6336F, -1.95F, -0.3F, 1.2672F, 0.45F, 0.6F, NDU), PartPose.offsetAndRotation(-9.4F, -9.4F, -28.2F, 0.0F, 0.0F, -0.3142F));
        trim_detail.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(165, 54).addBox(-3.2F, -0.7F, -0.4F, 6.4F, 1.4F, 0.8F, NSEDU), PartPose.offsetAndRotation(-7.4F, -4.1F, -29.6F, 0.0F, 0.1745F, 0.0F));
        trim_detail.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(128, 55).addBox(-1.6F, -0.7F, -0.4F, 3.2F, 1.4F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.2F, -4.1F, -28.4F, 0.0F, 0.8378F, 0.0F));
        trim_detail.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(180, 54).addBox(-3.2F, -0.7F, -0.4F, 6.4F, 1.4F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-7.4F, -4.1F, 29.4F, 0.0F, -0.1745F, 0.0F));
        trim_detail.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(136, 55).addBox(-1.6F, -0.7F, -0.4F, 3.2F, 1.4F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.0F, -4.1F, 28.0F, 0.0F, -0.8378F, 0.0F));
        trim_detail.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(204, 72).addBox(-0.5592F, -1.35F, -0.3F, 1.1184F, 0.4F, 0.6F, NSDU), PartPose.offsetAndRotation(-8.2F, -7.4F, 28.9F, 0.0F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(204, 72).addBox(-0.5592F, -1.35F, -0.3F, 1.1184F, 0.4F, 0.6F, NSDU), PartPose.offsetAndRotation(-8.2F, -7.4F, 28.9F, 0.0F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(204, 72).addBox(-0.5592F, -1.35F, -0.3F, 1.1184F, 0.4F, 0.6F, NSDU), PartPose.offsetAndRotation(-8.2F, -7.4F, 28.9F, 0.0F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(204, 72).addBox(-0.5592F, -1.35F, -0.3F, 1.1184F, 0.4F, 0.6F, NSD), PartPose.offsetAndRotation(-8.2F, -7.4F, 28.9F, 0.0F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(204, 72).addBox(-0.5592F, -1.35F, -0.3F, 1.1184F, 0.4F, 0.6F, NSDU), PartPose.offsetAndRotation(-8.2F, -7.4F, 28.9F, 0.0F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(204, 72).addBox(-0.5592F, -1.35F, -0.3F, 1.1184F, 0.4F, 0.6F, NSDU), PartPose.offsetAndRotation(-8.2F, -7.4F, 28.9F, 0.0F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(204, 72).addBox(-0.5592F, -1.35F, -0.3F, 1.1184F, 0.4F, 0.6F, NSDU), PartPose.offsetAndRotation(-8.2F, -7.4F, 28.9F, 0.0F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(204, 72).addBox(-0.5592F, -1.35F, -0.3F, 1.1184F, 0.4F, 0.6F, NSDU), PartPose.offsetAndRotation(-8.2F, -7.4F, 28.9F, 0.0F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(231, 57).addBox(-0.2692F, -1.2F, -0.65F, 0.5385F, 2.4F, 0.25F, NSDU), PartPose.offsetAndRotation(-3.4F, -3.4F, 30.0F, -1.5708F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(231, 57).addBox(-0.2692F, -1.2F, -0.65F, 0.5385F, 2.4F, 0.25F, NSDU), PartPose.offsetAndRotation(-3.4F, -3.4F, 30.0F, -1.5708F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(231, 57).addBox(-0.2692F, -1.2F, -0.65F, 0.5385F, 2.4F, 0.25F, NSDU), PartPose.offsetAndRotation(-3.4F, -3.4F, 30.0F, -1.5708F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(231, 57).addBox(-0.2692F, -1.2F, -0.65F, 0.5385F, 2.4F, 0.25F, NSDU), PartPose.offsetAndRotation(-3.4F, -3.4F, 30.0F, -1.5708F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(231, 57).addBox(-0.2692F, -1.2F, -0.65F, 0.5385F, 2.4F, 0.25F, NSDU), PartPose.offsetAndRotation(-3.4F, -3.4F, 30.0F, -1.5708F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(231, 57).addBox(-0.2692F, -1.2F, -0.65F, 0.5385F, 2.4F, 0.25F, NSDU), PartPose.offsetAndRotation(-3.4F, -3.4F, 30.0F, -1.5708F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(231, 57).addBox(-0.2692F, -1.2F, -0.65F, 0.5385F, 2.4F, 0.25F, NSDU), PartPose.offsetAndRotation(-3.4F, -3.4F, 30.0F, -1.5708F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(231, 57).addBox(-0.2692F, -1.2F, -0.65F, 0.5385F, 2.4F, 0.25F, NSDU), PartPose.offsetAndRotation(-3.4F, -3.4F, 30.0F, -1.5708F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(20, 62).addBox(-4.5F, -0.35F, -0.25F, 9.0F, 0.7F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -12.25F, 21.5F, -1.5708F, -1.4835F, 1.5708F));
        trim_detail.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(60, 72).addBox(-3.8552F, -0.22F, -0.22F, 7.7104F, 0.44F, 0.44F, NSWED), PartPose.offsetAndRotation(4.15F, -12.85F, 21.2F, -1.1709F, 1.4014F, -1.176F));
        trim_detail.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(77, 72).addBox(-3.8552F, -0.22F, -0.22F, 7.7104F, 0.44F, 0.44F, NSWED), PartPose.offsetAndRotation(-4.15F, -12.85F, 21.2F, -1.9707F, 1.4014F, -1.9656F));
        trim_detail.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(99, 70).addBox(-0.3728F, -0.9F, -0.35F, 0.7456F, 0.9F, 0.7F, N), PartPose.offsetAndRotation(-9.0F, -13.1F, 13.6F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(99, 70).addBox(-0.3728F, -0.9F, -0.35F, 0.7456F, 0.9F, 0.7F, N), PartPose.offsetAndRotation(-9.0F, -13.1F, 13.6F, -1.5708F, -0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(208, 72).addBox(-0.7006F, -0.2505F, 0.0F, 1.4012F, 0.501F, 0.0F, N), PartPose.offsetAndRotation(12.7728F, -4.6413F, -9.6965F, -3.0792F, -1.5458F, -3.1416F));
        trim_detail.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(211, 72).addBox(-0.7006F, -0.2505F, 0.0F, 1.4012F, 0.501F, 0.0F, N), PartPose.offsetAndRotation(-12.7728F, -4.6413F, -9.6965F, -3.0792F, 1.5458F, 3.1416F));
        trim_detail.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(228, 72).addBox(-0.2505F, -0.05F, 0.0F, 0.501F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(12.7554F, -4.6413F, -8.95F, -1.5708F, 0.0F, 1.6332F));
        trim_detail.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(230, 72).addBox(-0.2504F, -0.05F, 0.0F, 0.501F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(-12.7554F, -4.6413F, -8.95F, 1.5708F, 0.0F, 1.5084F));
        trim_detail.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(20, 72).addBox(-4.7504F, -0.2505F, 0.0F, 9.5007F, 0.501F, 0.0F, N), PartPose.offsetAndRotation(12.7118F, -4.6413F, -4.1487F, -3.0792F, -1.5616F, 3.1416F));
        trim_detail.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(40, 72).addBox(-4.7503F, -0.2505F, 0.0F, 9.5007F, 0.501F, 0.0F, N), PartPose.offsetAndRotation(-12.7118F, -4.6413F, -4.1487F, -3.0792F, 1.5616F, -3.1416F));
        trim_detail.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(214, 72).addBox(-0.7002F, -0.2505F, 0.0F, 1.4003F, 0.501F, 0.0F, N), PartPose.offsetAndRotation(12.6618F, -4.6413F, 1.3013F, -3.0792F, -1.5616F, -3.1416F));
        trim_detail.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(217, 72).addBox(-0.7001F, -0.2505F, 0.0F, 1.4003F, 0.501F, 0.0F, N), PartPose.offsetAndRotation(-12.6618F, -4.6413F, 1.3013F, -3.0792F, 1.5616F, 3.1416F));
        trim_detail.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(94, 72).addBox(-3.5005F, -0.2505F, 0.0F, 7.0012F, 0.501F, 0.0F, N), PartPose.offsetAndRotation(12.7053F, -4.6413F, 5.498F, 0.0624F, -1.5565F, 0.0F));
        trim_detail.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(109, 72).addBox(-3.5006F, -0.2505F, 0.0F, 7.0012F, 0.501F, 0.0F, N), PartPose.offsetAndRotation(-12.7053F, -4.6413F, 5.498F, 0.0624F, 1.5565F, 0.0F));
        trim_detail.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(220, 72).addBox(-0.7006F, -0.2505F, 0.0F, 1.4012F, 0.501F, 0.0F, N), PartPose.offsetAndRotation(12.7727F, -4.6413F, 9.6965F, 0.0624F, -1.5459F, -0.0003F));
        trim_detail.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(223, 72).addBox(-0.7006F, -0.2505F, 0.0F, 1.4012F, 0.501F, 0.0F, N), PartPose.offsetAndRotation(-12.7727F, -4.6413F, 9.6965F, 0.0624F, 1.5459F, 0.0003F));
        trim_detail.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(233, 57).addBox(-0.12F, -1.1F, -0.3F, 0.24F, 2.2F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.85F, -9.5F, -10.1F, 0.0F, 0.0F, -0.1571F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        PartDefinition trim = root.getChild("trim");
        trim_detail.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(235, 57).addBox(-0.12F, -1.1F, -0.3F, 0.24F, 2.2F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.85F, -9.5F, -9.0F, 0.0F, 0.0F, -0.1571F));
        trim_detail.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(237, 57).addBox(-0.12F, -1.1F, -0.3F, 0.24F, 2.2F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.85F, -9.5F, -7.9F, 0.0F, 0.0F, -0.1571F));
        trim_detail.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(168, 72).addBox(-0.8062F, -0.2F, -0.2F, 1.6125F, 0.4F, 0.4F, NSEDU), PartPose.offsetAndRotation(11.9F, -13.0F, -5.8F, -2.8523F, -0.2507F, 2.2655F));
        trim_detail.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(227, 57).addBox(-0.4763F, -1.15F, -0.45F, 0.9527F, 1.15F, 0.9F, NSD), PartPose.offsetAndRotation(12.9F, -14.3F, -6.1F, 0.0F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(227, 57).addBox(-0.4763F, -1.15F, -0.45F, 0.9527F, 1.15F, 0.9F, NSD), PartPose.offsetAndRotation(12.9F, -14.3F, -6.1F, 0.0F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(227, 57).addBox(-0.4763F, -1.15F, -0.45F, 0.9527F, 1.15F, 0.9F, NSD), PartPose.offsetAndRotation(12.9F, -14.3F, -6.1F, 0.0F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(227, 57).addBox(-0.4763F, -1.15F, -0.45F, 0.9527F, 1.15F, 0.9F, NSD), PartPose.offsetAndRotation(12.9F, -14.3F, -6.1F, 0.0F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(227, 57).addBox(-0.4763F, -1.15F, -0.45F, 0.9527F, 1.15F, 0.9F, NSD), PartPose.offsetAndRotation(12.9F, -14.3F, -6.1F, 0.0F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(227, 57).addBox(-0.4763F, -1.15F, -0.45F, 0.9527F, 1.15F, 0.9F, NSD), PartPose.offsetAndRotation(12.9F, -14.3F, -6.1F, 0.0F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(227, 57).addBox(-0.4763F, -1.15F, -0.45F, 0.9527F, 1.15F, 0.9F, NSD), PartPose.offsetAndRotation(12.9F, -14.3F, -6.1F, 0.0F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(227, 57).addBox(-0.4763F, -1.15F, -0.45F, 0.9527F, 1.15F, 0.9F, NSD), PartPose.offsetAndRotation(12.9F, -14.3F, -6.1F, 0.0F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(239, 57).addBox(-0.12F, -1.1F, -0.3F, 0.24F, 2.2F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.85F, -9.5F, -10.1F, 0.0F, 0.0F, 0.1571F));
        trim_detail.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(241, 57).addBox(-0.12F, -1.1F, -0.3F, 0.24F, 2.2F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.85F, -9.5F, -9.0F, 0.0F, 0.0F, 0.1571F));
        trim_detail.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(243, 57).addBox(-0.12F, -1.1F, -0.3F, 0.24F, 2.2F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.85F, -9.5F, -7.9F, 0.0F, 0.0F, 0.1571F));
        trim_detail.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(173, 72).addBox(-0.8062F, -0.2F, -0.2F, 1.6125F, 0.4F, 0.4F, NSEDU), PartPose.offsetAndRotation(-11.9F, -13.0F, -5.8F, -0.2893F, -0.2507F, 0.8761F));
        trim_detail.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(227, 57).addBox(-0.4763F, -1.15F, -0.45F, 0.9527F, 1.15F, 0.9F, NSD), PartPose.offsetAndRotation(-12.9F, -14.3F, -6.1F, 0.0F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(227, 57).addBox(-0.4763F, -1.15F, -0.45F, 0.9527F, 1.15F, 0.9F, NSD), PartPose.offsetAndRotation(-12.9F, -14.3F, -6.1F, 0.0F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(227, 57).addBox(-0.4763F, -1.15F, -0.45F, 0.9527F, 1.15F, 0.9F, NSD), PartPose.offsetAndRotation(-12.9F, -14.3F, -6.1F, 0.0F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(227, 57).addBox(-0.4763F, -1.15F, -0.45F, 0.9527F, 1.15F, 0.9F, NSD), PartPose.offsetAndRotation(-12.9F, -14.3F, -6.1F, 0.0F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(227, 57).addBox(-0.4763F, -1.15F, -0.45F, 0.9527F, 1.15F, 0.9F, NSD), PartPose.offsetAndRotation(-12.9F, -14.3F, -6.1F, 0.0F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(227, 57).addBox(-0.4763F, -1.15F, -0.45F, 0.9527F, 1.15F, 0.9F, NSD), PartPose.offsetAndRotation(-12.9F, -14.3F, -6.1F, 0.0F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(227, 57).addBox(-0.4763F, -1.15F, -0.45F, 0.9527F, 1.15F, 0.9F, NSD), PartPose.offsetAndRotation(-12.9F, -14.3F, -6.1F, 0.0F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(227, 57).addBox(-0.4763F, -1.15F, -0.45F, 0.9527F, 1.15F, 0.9F, NSD), PartPose.offsetAndRotation(-12.9F, -14.3F, -6.1F, 0.0F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(0, 60).addBox(-5.223F, -0.42F, -0.42F, 10.4461F, 0.84F, 0.84F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.0F, -17.0F, -7.2F, 1.2942F, 0.4774F, 1.4411F));
        trim_detail.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(23, 60).addBox(-5.223F, -0.42F, -0.42F, 10.4461F, 0.84F, 0.84F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.0F, -17.0F, -7.2F, 1.8474F, 0.4774F, 1.7005F));
        trim_detail.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(46, 60).addBox(-5.0478F, -0.24F, -0.5F, 10.0955F, 0.48F, 1.0F, NDU), PartPose.offsetAndRotation(9.4F, -17.2F, -7.2F, 1.2915F, 0.4955F, 1.4353F));
        trim_detail.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(69, 60).addBox(-5.0478F, -0.24F, -0.5F, 10.0955F, 0.48F, 1.0F, SDU), PartPose.offsetAndRotation(-9.4F, -17.2F, -7.2F, 1.8501F, 0.4955F, 1.7063F));
        trim_detail.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(34, 64).addBox(-3.6773F, -0.3F, -0.3F, 7.3546F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.05F, -16.2F, -4.7F, -1.5708F, 0.1639F, -1.6952F));
        trim_detail.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(50, 64).addBox(-3.6773F, -0.3F, -0.3F, 7.3546F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.05F, -16.2F, -4.7F, -1.5708F, 0.1639F, -1.4464F));
        trim_detail.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(65, 70).addBox(-0.9098F, -2.8F, -0.28F, 1.8196F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -12.0F, -4.4F, 0.4174F, -0.131F, 0.2864F));
        trim_detail.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(65, 70).addBox(-0.9098F, -2.8F, -0.28F, 1.8196F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -12.0F, -4.4F, 0.2675F, -0.3489F, 0.8951F));
        trim_detail.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(65, 70).addBox(-0.9098F, -2.8F, -0.28F, 1.8196F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -12.0F, -4.4F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(65, 70).addBox(-0.9098F, -2.8F, -0.28F, 1.8196F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -12.0F, -4.4F, -0.2675F, -0.3489F, 2.2465F));
        trim_detail.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(65, 70).addBox(-0.9098F, -2.8F, -0.28F, 1.8196F, 0.45F, 0.56F, NSU), PartPose.offsetAndRotation(6.0F, -12.0F, -4.4F, -0.4174F, -0.131F, 2.8552F));
        trim_detail.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(65, 70).addBox(-0.9098F, -2.8F, -0.28F, 1.8196F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -12.0F, -4.4F, -0.4174F, 0.131F, -2.8552F));
        trim_detail.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(65, 70).addBox(-0.9098F, -2.8F, -0.28F, 1.8196F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -12.0F, -4.4F, -0.2675F, 0.3489F, -2.2465F));
        trim_detail.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(65, 70).addBox(-0.9098F, -2.8F, -0.28F, 1.8196F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -12.0F, -4.4F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(65, 70).addBox(-0.9098F, -2.8F, -0.28F, 1.8196F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -12.0F, -4.4F, 0.2675F, 0.3489F, -0.8951F));
        trim_detail.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(65, 70).addBox(-0.9098F, -2.8F, -0.28F, 1.8196F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -12.0F, -4.4F, 0.4174F, 0.131F, -0.2864F));
        trim_detail.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(245, 57).addBox(5.65F, -14.5F, -4.52F, 0.7F, 2.1F, 0.24F, NSWE), PartPose.offsetAndRotation(-6.0F, -19.2974F, -2.948F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(245, 57).addBox(5.65F, -14.5F, -4.52F, 0.7F, 2.1F, 0.24F, NSWE), PartPose.offsetAndRotation(18.0F, -8.4217F, 2.1235F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(245, 57).addBox(5.65F, -14.5F, -4.52F, 0.7F, 2.1F, 0.24F, NSWE), PartPose.offsetAndRotation(12.0F, -24.7352F, -5.4837F, -0.4363F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(94, 66).addBox(-8.4F, -12.5F, -6.5F, 3.7F, 1.0F, 1.0F, NSDU), PartPose.offsetAndRotation(0.0F, -2.9838F, 4.6592F, 1.5708F, -1.1345F, -1.5708F));
        trim_detail.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(178, 72).addBox(6.4F, -12.15F, -6.0F, 2.0F, 0.25F, 0.3F, NSEDU)
            .texOffs(183, 72).addBox(3.6F, -12.15F, -6.0F, 2.0F, 0.25F, 0.3F, SWDU), PartPose.offsetAndRotation(0.0F, -2.9838F, 4.6592F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(102, 70).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, NSWED), PartPose.offsetAndRotation(7.6F, -4.6F, -9.25F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(105, 70).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(6.0F, -4.6F, -9.25F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(108, 70).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(4.4F, -4.6F, -9.25F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(247, 57).addBox(-0.2F, -0.8F, -0.2F, 0.4F, 1.6F, 0.4F, NSWE), PartPose.offsetAndRotation(0.0F, -7.4F, -2.0F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(70, 70).addBox(-0.55F, -0.5F, -0.5F, 1.1F, 1.0F, 1.0F, NSWED), PartPose.offsetAndRotation(0.0F, -8.5F, -2.1F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(39, 66).addBox(3.7F, -15.2F, 4.5F, 4.6F, 0.7F, 1.1F, NSWED)
            .texOffs(111, 70).addBox(6.9F, -16.5F, 4.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(113, 70).addBox(4.7F, -16.5F, 4.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(254, 0).addBox(9.0F, -15.0F, 5.7F, 0.8F, 7.0F, 0.15F, NSWED)
            .texOffs(51, 66).addBox(-8.3F, -15.2F, 4.5F, 4.6F, 0.7F, 1.1F, NSWED)
            .texOffs(115, 70).addBox(-5.1F, -16.5F, 4.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(117, 70).addBox(-7.3F, -16.5F, 4.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(254, 8).addBox(-9.8F, -15.0F, 5.7F, 0.8F, 7.0F, 0.15F, NSWED), PartPose.offsetAndRotation(0.0F, -1.3216F, -1.1638F, -0.2443F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(213, 62).addBox(-3.7054F, -0.45F, -0.45F, 7.4108F, 0.9F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(8.4F, -14.7F, 9.6F, -1.5708F, 0.054F, 1.5708F));
        trim_detail.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(230, 62).addBox(-3.7054F, -0.45F, -0.45F, 7.4108F, 0.9F, 0.9F, NSEDU), PartPose.offsetAndRotation(3.6F, -14.7F, 9.6F, -1.5708F, 0.054F, 1.5708F));
        trim_detail.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(0, 64).addBox(-3.7054F, -0.45F, -0.45F, 7.4108F, 0.9F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.6F, -14.7F, 9.6F, -1.5708F, 0.054F, 1.5708F));
        trim_detail.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(17, 64).addBox(-3.7054F, -0.45F, -0.45F, 7.4108F, 0.9F, 0.9F, NSEDU), PartPose.offsetAndRotation(-8.4F, -14.7F, 9.6F, -1.5708F, 0.054F, 1.5708F));
        trim_detail.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(110, 13).addBox(-9.85F, -3.1F, -9.2F, 1.2F, 6.6F, 0.8F, NEDU)
            .texOffs(110, 21).addBox(8.65F, -3.1F, -9.2F, 1.2F, 6.6F, 0.8F, NWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        PartDefinition axle_front = trim.addOrReplaceChild("axle_front", CubeListBuilder.create()
            .texOffs(16, 30).addBox(-1.6F, -6.5F, -18.5F, 3.2F, 3.0F, 3.0F, CubeDeformation.NONE)
            .texOffs(233, 66).addBox(6.3F, -6.0F, -17.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE)
            .texOffs(233, 66).addBox(-7.9F, -6.0F, -17.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_front.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(233, 66).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(7.1F, -6.7F, -17.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(233, 66).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(7.1F, -7.6F, -17.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(233, 66).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(7.1F, -8.5F, -17.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(233, 66).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-7.1F, -6.7F, -17.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(233, 66).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.1F, -7.6F, -17.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(233, 66).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.1F, -8.5F, -17.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(218, 51).addBox(-8.6F, -5.6F, -17.6F, 17.2F, 1.2F, 1.2F, NSWEU), PartPose.ZERO);
        PartDefinition axle_rear = trim.addOrReplaceChild("axle_rear", CubeListBuilder.create()
            .texOffs(135, 30).addBox(-1.6F, -6.5F, 15.5F, 3.2F, 3.0F, 3.0F, CubeDeformation.NONE)
            .texOffs(233, 66).addBox(6.3F, -6.0F, 16.2F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE)
            .texOffs(233, 66).addBox(-7.9F, -6.0F, 16.2F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_rear.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(233, 66).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(7.1F, -6.7F, 17.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(233, 66).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(7.1F, -7.6F, 17.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(233, 66).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(7.1F, -8.5F, 17.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(233, 66).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.1F, -6.7F, 17.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(233, 66).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.1F, -7.6F, 17.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(233, 66).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.1F, -8.5F, 17.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(0, 52).addBox(-8.6F, -5.6F, 16.4F, 17.2F, 1.2F, 1.2F, NSWEU), PartPose.ZERO);
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(223, 57).addBox(1.05F, -0.66F, -0.66F, 0.48F, 1.32F, 1.32F, NSEDU)
            .texOffs(226, 72).addBox(1.2F, -1.1411F, 0.5183F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(226, 72).addBox(1.2F, 0.1871F, 0.9499F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(226, 72).addBox(1.2F, 1.008F, -0.18F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(226, 72).addBox(1.2F, 0.1871F, -1.3099F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(226, 72).addBox(1.2F, -1.1411F, -0.8783F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offset(11.3F, 19.0F, -17.0F));
        wheel_fl.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(190, 11).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(210, 11).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(114, 22).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(1.25F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(128, 22).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(0.9F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(34, 29).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(0.15F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(93, 70).addBox(-0.38F, -0.462F, -0.462F, 0.4F, 0.924F, 0.924F, NSEDU), PartPose.offsetAndRotation(1.53F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-11.3F, 19.0F, -17.0F));
        wheel_fr.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(190, 11).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(210, 11).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(114, 22).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-1.25F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(128, 22).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-0.9F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(34, 29).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(-0.15F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(223, 57).addBox(1.05F, -0.66F, -0.66F, 0.48F, 1.32F, 1.32F, NSEDU)
            .texOffs(226, 72).addBox(1.2F, -1.1411F, 0.5183F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(226, 72).addBox(1.2F, 0.1871F, 0.9499F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(226, 72).addBox(1.2F, 1.008F, -0.18F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(226, 72).addBox(1.2F, 0.1871F, -1.3099F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(226, 72).addBox(1.2F, -1.1411F, -0.8783F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(93, 70).addBox(-0.38F, -0.462F, -0.462F, 0.4F, 0.924F, 0.924F, NSEDU), PartPose.offsetAndRotation(-1.53F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(223, 57).addBox(1.05F, -0.66F, -0.66F, 0.48F, 1.32F, 1.32F, NSEDU)
            .texOffs(226, 72).addBox(1.2F, -1.1411F, 0.5183F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(226, 72).addBox(1.2F, 0.1871F, 0.9499F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(226, 72).addBox(1.2F, 1.008F, -0.18F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(226, 72).addBox(1.2F, 0.1871F, -1.3099F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(226, 72).addBox(1.2F, -1.1411F, -0.8783F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offset(11.3F, 19.0F, 17.0F));
        wheel_rl.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(190, 11).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(210, 11).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(114, 22).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(1.25F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(128, 22).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(0.9F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(34, 29).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(0.15F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(93, 70).addBox(-0.38F, -0.462F, -0.462F, 0.4F, 0.924F, 0.924F, NSEDU), PartPose.offsetAndRotation(1.53F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-11.3F, 19.0F, 17.0F));
        wheel_rr.addOrReplaceChild("r485", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r486", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r487", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r488", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r489", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r490", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r491", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r492", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r493", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r494", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r495", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r496", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r497", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r498", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r499", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r500", CubeListBuilder.create()
            .texOffs(126, 35).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r501", CubeListBuilder.create()
            .texOffs(190, 11).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r502", CubeListBuilder.create()
            .texOffs(210, 11).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r503", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r504", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r505", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r506", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r507", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r508", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r509", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r510", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r511", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r512", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r513", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r514", CubeListBuilder.create()
            .texOffs(193, 57).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r515", CubeListBuilder.create()
            .texOffs(114, 22).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-1.25F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r516", CubeListBuilder.create()
            .texOffs(128, 22).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-0.9F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r517", CubeListBuilder.create()
            .texOffs(34, 29).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(-0.15F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r518", CubeListBuilder.create()
            .texOffs(223, 57).addBox(1.05F, -0.66F, -0.66F, 0.48F, 1.32F, 1.32F, NSEDU)
            .texOffs(226, 72).addBox(1.2F, -1.1411F, 0.5183F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(226, 72).addBox(1.2F, 0.1871F, 0.9499F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(226, 72).addBox(1.2F, 1.008F, -0.18F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(226, 72).addBox(1.2F, 0.1871F, -1.3099F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(226, 72).addBox(1.2F, -1.1411F, -0.8783F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r519", CubeListBuilder.create()
            .texOffs(93, 70).addBox(-0.38F, -0.462F, -0.462F, 0.4F, 0.924F, 0.924F, NSEDU), PartPose.offsetAndRotation(-1.53F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(152, 48).addBox(7.8F, -11.0F, -28.2F, 3.2F, 3.2F, 0.0F, N)
            .texOffs(159, 48).addBox(-11.0F, -11.0F, -28.2F, 3.2F, 3.2F, 0.0F, N)
            .texOffs(12, 55).addBox(3.4F, -13.7F, -6.45F, 5.2F, 2.4F, 0.4F, SWEU)
            .texOffs(80, 48).addBox(-2.3F, -13.3F, -6.8F, 4.6F, 2.9F, 0.5F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r520", CubeListBuilder.create()
            .texOffs(252, 68).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 1.0F, 0.7F, NSD), PartPose.offsetAndRotation(8.2F, -7.4F, 29.0F, 0.0F, 0.0F, 0.3927F));
        lights_detail.addOrReplaceChild("r521", CubeListBuilder.create()
            .texOffs(252, 68).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 1.0F, 0.7F, NSD), PartPose.offsetAndRotation(8.2F, -7.4F, 29.0F, 0.0F, 0.0F, 1.1781F));
        lights_detail.addOrReplaceChild("r522", CubeListBuilder.create()
            .texOffs(252, 68).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 1.0F, 0.7F, NSD), PartPose.offsetAndRotation(8.2F, -7.4F, 29.0F, 0.0F, 0.0F, 1.9635F));
        lights_detail.addOrReplaceChild("r523", CubeListBuilder.create()
            .texOffs(252, 68).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 1.0F, 0.7F, NSD), PartPose.offsetAndRotation(8.2F, -7.4F, 29.0F, 0.0F, 0.0F, 2.7489F));
        lights_detail.addOrReplaceChild("r524", CubeListBuilder.create()
            .texOffs(252, 68).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 1.0F, 0.7F, NSD), PartPose.offsetAndRotation(8.2F, -7.4F, 29.0F, 0.0F, 0.0F, -2.7489F));
        lights_detail.addOrReplaceChild("r525", CubeListBuilder.create()
            .texOffs(252, 68).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 1.0F, 0.7F, NSD), PartPose.offsetAndRotation(8.2F, -7.4F, 29.0F, 0.0F, 0.0F, -1.9635F));
        lights_detail.addOrReplaceChild("r526", CubeListBuilder.create()
            .texOffs(252, 68).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 1.0F, 0.7F, NSD), PartPose.offsetAndRotation(8.2F, -7.4F, 29.0F, 0.0F, 0.0F, -1.1781F));
        lights_detail.addOrReplaceChild("r527", CubeListBuilder.create()
            .texOffs(252, 68).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 1.0F, 0.7F, NSD), PartPose.offsetAndRotation(8.2F, -7.4F, 29.0F, 0.0F, 0.0F, -0.3927F));
        lights_detail.addOrReplaceChild("r528", CubeListBuilder.create()
            .texOffs(96, 70).addBox(-0.2899F, -0.7F, -0.3F, 0.5799F, 0.7F, 0.6F, NSD), PartPose.offsetAndRotation(6.0F, -7.4F, 28.95F, 0.0F, 0.0F, 0.3927F));
        lights_detail.addOrReplaceChild("r529", CubeListBuilder.create()
            .texOffs(96, 70).addBox(-0.2899F, -0.7F, -0.3F, 0.5799F, 0.7F, 0.6F, NSD), PartPose.offsetAndRotation(6.0F, -7.4F, 28.95F, 0.0F, 0.0F, 1.1781F));
        lights_detail.addOrReplaceChild("r530", CubeListBuilder.create()
            .texOffs(96, 70).addBox(-0.2899F, -0.7F, -0.3F, 0.5799F, 0.7F, 0.6F, NSD), PartPose.offsetAndRotation(6.0F, -7.4F, 28.95F, 0.0F, 0.0F, 1.9635F));
        lights_detail.addOrReplaceChild("r531", CubeListBuilder.create()
            .texOffs(96, 70).addBox(-0.2899F, -0.7F, -0.3F, 0.5799F, 0.7F, 0.6F, NSD), PartPose.offsetAndRotation(6.0F, -7.4F, 28.95F, 0.0F, 0.0F, 2.7489F));
        lights_detail.addOrReplaceChild("r532", CubeListBuilder.create()
            .texOffs(96, 70).addBox(-0.2899F, -0.7F, -0.3F, 0.5799F, 0.7F, 0.6F, NSD), PartPose.offsetAndRotation(6.0F, -7.4F, 28.95F, 0.0F, 0.0F, -2.7489F));
        lights_detail.addOrReplaceChild("r533", CubeListBuilder.create()
            .texOffs(96, 70).addBox(-0.2899F, -0.7F, -0.3F, 0.5799F, 0.7F, 0.6F, NSD), PartPose.offsetAndRotation(6.0F, -7.4F, 28.95F, 0.0F, 0.0F, -1.9635F));
        lights_detail.addOrReplaceChild("r534", CubeListBuilder.create()
            .texOffs(96, 70).addBox(-0.2899F, -0.7F, -0.3F, 0.5799F, 0.7F, 0.6F, NSD), PartPose.offsetAndRotation(6.0F, -7.4F, 28.95F, 0.0F, 0.0F, -1.1781F));
        lights_detail.addOrReplaceChild("r535", CubeListBuilder.create()
            .texOffs(96, 70).addBox(-0.2899F, -0.7F, -0.3F, 0.5799F, 0.7F, 0.6F, NSD), PartPose.offsetAndRotation(6.0F, -7.4F, 28.95F, 0.0F, 0.0F, -0.3927F));
        lights_detail.addOrReplaceChild("r536", CubeListBuilder.create()
            .texOffs(252, 68).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 1.0F, 0.7F, NSD), PartPose.offsetAndRotation(-8.2F, -7.4F, 29.0F, 0.0F, 0.0F, 0.3927F));
        lights_detail.addOrReplaceChild("r537", CubeListBuilder.create()
            .texOffs(252, 68).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 1.0F, 0.7F, NSD), PartPose.offsetAndRotation(-8.2F, -7.4F, 29.0F, 0.0F, 0.0F, 1.1781F));
        lights_detail.addOrReplaceChild("r538", CubeListBuilder.create()
            .texOffs(252, 68).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 1.0F, 0.7F, NSD), PartPose.offsetAndRotation(-8.2F, -7.4F, 29.0F, 0.0F, 0.0F, 1.9635F));
        lights_detail.addOrReplaceChild("r539", CubeListBuilder.create()
            .texOffs(252, 68).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 1.0F, 0.7F, NSD), PartPose.offsetAndRotation(-8.2F, -7.4F, 29.0F, 0.0F, 0.0F, 2.7489F));
        lights_detail.addOrReplaceChild("r540", CubeListBuilder.create()
            .texOffs(252, 68).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 1.0F, 0.7F, NSD), PartPose.offsetAndRotation(-8.2F, -7.4F, 29.0F, 0.0F, 0.0F, -2.7489F));
        lights_detail.addOrReplaceChild("r541", CubeListBuilder.create()
            .texOffs(252, 68).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 1.0F, 0.7F, NSD), PartPose.offsetAndRotation(-8.2F, -7.4F, 29.0F, 0.0F, 0.0F, -1.9635F));
        lights_detail.addOrReplaceChild("r542", CubeListBuilder.create()
            .texOffs(252, 68).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 1.0F, 0.7F, NSD), PartPose.offsetAndRotation(-8.2F, -7.4F, 29.0F, 0.0F, 0.0F, -1.1781F));
        lights_detail.addOrReplaceChild("r543", CubeListBuilder.create()
            .texOffs(252, 68).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 1.0F, 0.7F, NSD), PartPose.offsetAndRotation(-8.2F, -7.4F, 29.0F, 0.0F, 0.0F, -0.3927F));
        lights_detail.addOrReplaceChild("r544", CubeListBuilder.create()
            .texOffs(96, 70).addBox(-0.2899F, -0.7F, -0.3F, 0.5799F, 0.7F, 0.6F, NSD), PartPose.offsetAndRotation(-6.0F, -7.4F, 28.95F, 0.0F, 0.0F, 0.3927F));
        lights_detail.addOrReplaceChild("r545", CubeListBuilder.create()
            .texOffs(96, 70).addBox(-0.2899F, -0.7F, -0.3F, 0.5799F, 0.7F, 0.6F, NSD), PartPose.offsetAndRotation(-6.0F, -7.4F, 28.95F, 0.0F, 0.0F, 1.1781F));
        lights_detail.addOrReplaceChild("r546", CubeListBuilder.create()
            .texOffs(96, 70).addBox(-0.2899F, -0.7F, -0.3F, 0.5799F, 0.7F, 0.6F, NSD), PartPose.offsetAndRotation(-6.0F, -7.4F, 28.95F, 0.0F, 0.0F, 1.9635F));
        lights_detail.addOrReplaceChild("r547", CubeListBuilder.create()
            .texOffs(96, 70).addBox(-0.2899F, -0.7F, -0.3F, 0.5799F, 0.7F, 0.6F, NSD), PartPose.offsetAndRotation(-6.0F, -7.4F, 28.95F, 0.0F, 0.0F, 2.7489F));
        lights_detail.addOrReplaceChild("r548", CubeListBuilder.create()
            .texOffs(96, 70).addBox(-0.2899F, -0.7F, -0.3F, 0.5799F, 0.7F, 0.6F, NSD), PartPose.offsetAndRotation(-6.0F, -7.4F, 28.95F, 0.0F, 0.0F, -2.7489F));
        lights_detail.addOrReplaceChild("r549", CubeListBuilder.create()
            .texOffs(96, 70).addBox(-0.2899F, -0.7F, -0.3F, 0.5799F, 0.7F, 0.6F, NSD), PartPose.offsetAndRotation(-6.0F, -7.4F, 28.95F, 0.0F, 0.0F, -1.9635F));
        lights_detail.addOrReplaceChild("r550", CubeListBuilder.create()
            .texOffs(96, 70).addBox(-0.2899F, -0.7F, -0.3F, 0.5799F, 0.7F, 0.6F, NSD), PartPose.offsetAndRotation(-6.0F, -7.4F, 28.95F, 0.0F, 0.0F, -1.1781F));
        lights_detail.addOrReplaceChild("r551", CubeListBuilder.create()
            .texOffs(96, 70).addBox(-0.2899F, -0.7F, -0.3F, 0.5799F, 0.7F, 0.6F, NSD), PartPose.offsetAndRotation(-6.0F, -7.4F, 28.95F, 0.0F, 0.0F, -0.3927F));
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(198, 57).addBox(5.27F, -8.13F, 28.67F, 1.46F, 1.46F, 0.81F, CubeDeformation.NONE)
            .texOffs(169, 57).addBox(8.87F, -6.93F, -28.33F, 1.66F, 1.46F, 1.06F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(203, 57).addBox(-6.73F, -8.13F, 28.67F, 1.46F, 1.46F, 0.81F, CubeDeformation.NONE)
            .texOffs(163, 57).addBox(-10.53F, -6.93F, -28.33F, 1.66F, 1.46F, 1.06F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }
}
