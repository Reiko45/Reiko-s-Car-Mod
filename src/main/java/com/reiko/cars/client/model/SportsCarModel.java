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
 * Sports Car: the same model as {@code blockbench/sports_car.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/sports_car.png}, by {@code tools/models/build.py sports_car}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class SportsCarModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> NED = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NEDU = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN, Direction.UP);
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
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWED = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SD = EnumSet.of(Direction.SOUTH, Direction.DOWN);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SE = EnumSet.of(Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> SED = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SU = EnumSet.of(Direction.SOUTH, Direction.UP);
    private static final Set<Direction> SWD = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> SWED = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> WDU = EnumSet.of(Direction.WEST, Direction.DOWN, Direction.UP);

    private SportsCarModel() {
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
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(44, 114).addBox(-1.766F, -0.7135F, 0.0F, 3.5005F, 1.6723F, 0.0F, N), PartPose.offsetAndRotation(-11.85F, -4.675F, -28.5F, 0.2698F, 0.7661F, 0.1755F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(52, 114).addBox(-1.7345F, -0.7135F, 0.0F, 3.5005F, 1.6723F, 0.0F, N), PartPose.offsetAndRotation(11.85F, -4.675F, -28.5F, 0.2698F, -0.7661F, -0.1755F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(116, 114).addBox(-1.7792F, -0.7069F, 0.0F, 3.4441F, 1.7989F, 0.0F, N), PartPose.offsetAndRotation(-11.825F, -6.1F, -28.5F, 0.1909F, 0.7482F, 0.5218F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(123, 114).addBox(-1.6649F, -0.7069F, 0.0F, 3.4441F, 1.7989F, 0.0F, N), PartPose.offsetAndRotation(11.825F, -6.1F, -28.5F, 0.1909F, -0.7482F, -0.5218F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(178, 110).addBox(-2.8235F, -0.7859F, 0.0F, 5.6271F, 1.7923F, 0.0F, N), PartPose.offsetAndRotation(-12.8F, -3.3F, -24.7F, 0.6871F, 1.4003F, 0.0887F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(190, 110).addBox(-2.8036F, -0.7859F, 0.0F, 5.6271F, 1.7923F, 0.0F, N), PartPose.offsetAndRotation(12.8F, -3.3F, -24.7F, 0.6871F, -1.4003F, -0.0887F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(94, 99).addBox(-3.1269F, -1.1403F, 0.0F, 6.1018F, 2.9037F, 0.0F, N), PartPose.offsetAndRotation(-13.375F, -5.125F, -24.7F, 1.0748F, 1.2713F, 0.9876F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(107, 99).addBox(-2.9749F, -1.1403F, 0.0F, 6.1018F, 2.9037F, 0.0F, N), PartPose.offsetAndRotation(13.375F, -5.125F, -24.7F, 1.0748F, -1.2713F, -0.9876F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(66, 99).addBox(-3.4093F, -1.0917F, 0.0F, 6.6266F, 2.6558F, 0.0F, N), PartPose.offsetAndRotation(-13.25F, -7.45F, -24.7F, 1.0761F, 1.1419F, 1.3288F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(80, 99).addBox(-3.2173F, -1.0917F, 0.0F, 6.6266F, 2.6558F, 0.0F, N), PartPose.offsetAndRotation(13.25F, -7.45F, -24.7F, 1.0761F, -1.1419F, -1.3288F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(100, 110).addBox(-3.2124F, -0.7302F, 0.0F, 6.3892F, 1.6332F, 0.0F, N), PartPose.offsetAndRotation(-12.475F, -9.15F, -24.7F, 0.6332F, 1.1145F, 1.4476F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(113, 110).addBox(-3.1768F, -0.7302F, 0.0F, 6.3892F, 1.6332F, 0.0F, N), PartPose.offsetAndRotation(12.475F, -9.15F, -24.7F, 0.6332F, -1.1145F, -1.4476F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(201, 85).addBox(-2.8535F, -1.5543F, 0.0F, 5.6482F, 3.4067F, 0.0F, N), PartPose.offsetAndRotation(-13.625F, -8.75F, -19.5F, 1.3728F, 1.3739F, 1.5832F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(213, 85).addBox(-2.7947F, -1.5543F, 0.0F, 5.6482F, 3.4067F, 0.0F, N), PartPose.offsetAndRotation(13.625F, -8.75F, -19.5F, 1.3728F, -1.3739F, -1.5832F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(46, 112).addBox(-2.6672F, -0.8403F, 0.0F, 5.3344F, 1.6807F, 0.0F, N), PartPose.offsetAndRotation(-12.7F, -10.9F, -19.5F, 0.7756F, 1.3734F, 1.5708F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(57, 112).addBox(-2.6672F, -0.8403F, 0.0F, 5.3344F, 1.6807F, 0.0F, N), PartPose.offsetAndRotation(12.7F, -10.9F, -19.5F, 0.7756F, -1.3734F, -1.5708F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(214, 110).addBox(-2.7954F, -0.9005F, 0.0F, 5.5908F, 1.8009F, 0.0F, N), PartPose.offsetAndRotation(13.15F, -3.2F, -14.25F, -2.2326F, -1.5134F, 2.8198F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(0, 86).addBox(-2.7851F, -1.6918F, 0.0F, 5.5766F, 3.4699F, 0.0F, N), PartPose.offsetAndRotation(-13.475F, -9.05F, -14.25F, -2.8577F, 1.5021F, -2.6336F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(12, 86).addBox(-2.7915F, -1.6918F, 0.0F, 5.5766F, 3.4699F, 0.0F, N), PartPose.offsetAndRotation(13.475F, -9.05F, -14.25F, -2.8577F, -1.5021F, 2.6336F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(226, 110).addBox(-2.7808F, -0.8482F, 0.0F, 5.5616F, 1.6965F, 0.0F, N), PartPose.offsetAndRotation(-12.5F, -11.3F, -14.25F, 2.8208F, 1.4897F, -2.6779F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(238, 110).addBox(-2.7808F, -0.8482F, 0.0F, 5.5616F, 1.6965F, 0.0F, N), PartPose.offsetAndRotation(12.5F, -11.3F, -14.25F, 2.8208F, -1.4897F, 2.6779F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(18, 118).addBox(-1.0123F, -0.7682F, 0.0F, 2.0247F, 1.5365F, 0.0F, N), PartPose.offsetAndRotation(-12.8F, -3.15F, -10.75F, -1.7891F, 0.0F, -2.1588F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(23, 118).addBox(-1.0123F, -0.7682F, 0.0F, 2.0247F, 1.5365F, 0.0F, N), PartPose.offsetAndRotation(12.8F, -3.15F, -10.75F, -1.7891F, 0.0F, 2.1588F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(60, 114).addBox(-1.7643F, -0.7761F, 0.0F, 3.5285F, 1.5522F, 0.0F, N), PartPose.offsetAndRotation(-13.4F, -5.65F, -10.75F, -1.831F, 0.0F, -1.6279F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(68, 114).addBox(-1.7643F, -0.7761F, 0.0F, 3.5285F, 1.5522F, 0.0F, N), PartPose.offsetAndRotation(13.4F, -5.65F, -10.75F, -1.831F, 0.0F, 1.6279F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(144, 114).addBox(-1.784F, -0.7833F, 0.0F, 3.4988F, 1.5422F, 0.0F, N), PartPose.offsetAndRotation(-13.175F, -9.05F, -10.75F, 1.7203F, -0.0071F, 1.7642F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(151, 114).addBox(-1.7147F, -0.7833F, 0.0F, 3.4988F, 1.5422F, 0.0F, N), PartPose.offsetAndRotation(13.175F, -9.05F, -10.75F, 1.7203F, 0.0071F, -1.7642F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(252, 116).addBox(-0.877F, -0.8402F, 0.0F, 1.754F, 1.6804F, 0.0F, N), PartPose.offsetAndRotation(-12.25F, -11.3F, -10.75F, 1.2457F, 1.4228F, 2.0344F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(103, 118).addBox(-0.877F, -0.8402F, 0.0F, 1.754F, 1.6804F, 0.0F, N), PartPose.offsetAndRotation(12.25F, -11.3F, -10.75F, 1.2457F, -1.4228F, -2.0344F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(48, 108).addBox(-5.0172F, -0.9013F, 0.0F, 10.0345F, 1.8025F, 0.0F, N), PartPose.offsetAndRotation(-12.45F, -3.15F, -5.0F, -2.5538F, 1.5408F, -3.1416F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(69, 108).addBox(-5.0172F, -0.9013F, 0.0F, 10.0345F, 1.8025F, 0.0F, N), PartPose.offsetAndRotation(12.45F, -3.15F, -5.0F, -2.5538F, -1.5408F, 3.1416F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(56, 78).addBox(-5.0052F, -1.7529F, 0.0F, 10.0105F, 3.5057F, 0.0F, N), PartPose.offsetAndRotation(-13.05F, -5.65F, -5.0F, -3.0845F, 1.5408F, -3.1416F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(77, 78).addBox(-5.0052F, -1.7529F, 0.0F, 10.0105F, 3.5057F, 0.0F, N), PartPose.offsetAndRotation(13.05F, -5.65F, -5.0F, -3.0845F, -1.5408F, 3.1416F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(98, 78).addBox(-5.0062F, -1.8494F, 0.0F, 10.0141F, 3.6108F, 0.0F, N), PartPose.offsetAndRotation(-12.95F, -9.15F, -5.0F, 2.9618F, 1.5518F, 3.0756F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(119, 81).addBox(-5.0079F, -1.8494F, 0.0F, 10.0141F, 3.6108F, 0.0F, N), PartPose.offsetAndRotation(12.95F, -9.15F, -5.0F, 2.9618F, -1.5518F, -3.0756F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(90, 108).addBox(-5.0192F, -0.8483F, 0.0F, 10.0385F, 1.6967F, 0.0F, N), PartPose.offsetAndRotation(-12.15F, -11.5F, -5.0F, 1.249F, 1.5484F, 2.0344F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(111, 108).addBox(-5.0192F, -0.8483F, 0.0F, 10.0385F, 1.6967F, 0.0F, N), PartPose.offsetAndRotation(12.15F, -11.5F, -5.0F, 1.249F, -1.5484F, -2.0344F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(208, 108).addBox(-4.0215F, -0.9012F, 0.0F, 8.0431F, 1.8024F, 0.0F, N), PartPose.offsetAndRotation(-12.45F, -3.15F, 4.0F, 0.5877F, 1.5333F, 0.0F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(225, 108).addBox(-4.0215F, -0.9012F, 0.0F, 8.0431F, 1.8024F, 0.0F, N), PartPose.offsetAndRotation(12.45F, -3.15F, 4.0F, 0.5877F, -1.5333F, 0.0F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(159, 81).addBox(-4.0066F, -1.7529F, 0.0F, 8.0131F, 3.5057F, 0.0F, N), PartPose.offsetAndRotation(-13.05F, -5.65F, 4.0F, 0.057F, 1.5333F, 0.0F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(176, 81).addBox(-4.0066F, -1.7529F, 0.0F, 8.0131F, 3.5057F, 0.0F, N), PartPose.offsetAndRotation(13.05F, -5.65F, 4.0F, 0.057F, -1.5333F, 0.0F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(202, 72).addBox(-4.2158F, -1.9982F, 0.0F, 8.393F, 4.3974F, 0.0F, N), PartPose.offsetAndRotation(-12.975F, -9.4F, 4.0F, 1.2198F, 1.4675F, 1.3088F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(219, 72).addBox(-4.1773F, -1.9982F, 0.0F, 8.393F, 4.3974F, 0.0F, N), PartPose.offsetAndRotation(12.975F, -9.4F, 4.0F, 1.2198F, -1.4675F, -1.3088F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(0, 109).addBox(-4.066F, -0.8473F, 0.0F, 8.1319F, 1.6947F, 0.0F, N), PartPose.offsetAndRotation(-12.2F, -12.0F, 4.0F, 0.5381F, 1.4681F, 1.3258F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(17, 109).addBox(-4.066F, -0.8473F, 0.0F, 8.1319F, 1.6947F, 0.0F, N), PartPose.offsetAndRotation(12.2F, -12.0F, 4.0F, 0.5381F, -1.4681F, -1.3258F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(68, 112).addBox(-2.6288F, -0.897F, 0.0F, 5.2575F, 1.7941F, 0.0F, N), PartPose.offsetAndRotation(-13.05F, -3.15F, 10.5F, 0.5807F, 1.3927F, 0.0F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(79, 112).addBox(-2.6288F, -0.897F, 0.0F, 5.2575F, 1.7941F, 0.0F, N), PartPose.offsetAndRotation(13.05F, -3.15F, 10.5F, 0.5807F, -1.3927F, 0.0F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(46, 86).addBox(-2.6307F, -1.8006F, 0.0F, 5.2574F, 3.701F, 0.0F, N), PartPose.offsetAndRotation(-13.65F, -5.7F, 10.5F, 0.2682F, 1.3874F, 0.2171F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(57, 86).addBox(-2.6267F, -1.8006F, 0.0F, 5.2574F, 3.701F, 0.0F, N), PartPose.offsetAndRotation(13.65F, -5.7F, 10.5F, 0.2682F, -1.3874F, -0.2171F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(36, 62).addBox(-3.1241F, -2.4064F, 0.0F, 6.1514F, 5.3174F, 0.0F, N), PartPose.offsetAndRotation(-13.475F, -9.95F, 10.5F, 0.9226F, 1.2983F, 1.0524F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(49, 62).addBox(-3.0273F, -2.4064F, 0.0F, 6.1514F, 5.3174F, 0.0F, N), PartPose.offsetAndRotation(13.475F, -9.95F, 10.5F, 0.9226F, -1.2983F, -1.0524F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(90, 112).addBox(-2.658F, -0.8457F, 0.0F, 5.316F, 1.6913F, 0.0F, N), PartPose.offsetAndRotation(-12.6F, -13.0F, 10.5F, 0.3115F, 1.3086F, 1.1071F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(101, 112).addBox(-2.658F, -0.8457F, 0.0F, 5.316F, 1.6913F, 0.0F, N), PartPose.offsetAndRotation(12.6F, -13.0F, 10.5F, 0.3115F, -1.3086F, -1.1071F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(244, 61).addBox(-2.7152F, -2.7646F, 0.0F, 5.4224F, 5.628F, 0.0F, N), PartPose.offsetAndRotation(-13.95F, -10.45F, 15.5F, 1.0026F, 1.483F, 1.1309F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(140, 67).addBox(-2.7072F, -2.7646F, 0.0F, 5.4224F, 5.628F, 0.0F, N), PartPose.offsetAndRotation(13.95F, -10.45F, 15.5F, 1.0026F, -1.483F, -1.1309F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(134, 112).addBox(-2.5339F, -0.8482F, 0.0F, 5.0678F, 1.6964F, 0.0F, N), PartPose.offsetAndRotation(-13.0F, -13.8F, 15.5F, 0.3206F, 1.4816F, 1.1071F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(145, 112).addBox(-2.5339F, -0.8482F, 0.0F, 5.0678F, 1.6964F, 0.0F, N), PartPose.offsetAndRotation(13.0F, -13.8F, 15.5F, 0.3206F, -1.4816F, -1.1071F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(126, 110).addBox(-3.02F, -0.9013F, 0.0F, 6.0399F, 1.8026F, 0.0F, N), PartPose.offsetAndRotation(-13.55F, -3.5F, 21.0F, 2.9447F, 1.5002F, 2.3562F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(139, 110).addBox(-3.02F, -0.9013F, 0.0F, 6.0399F, 1.8026F, 0.0F, N), PartPose.offsetAndRotation(13.55F, -3.5F, 21.0F, 2.9447F, -1.5002F, -2.3562F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(84, 82).addBox(-3.091F, -1.8756F, 0.0F, 6.1846F, 3.7013F, 0.0F, N), PartPose.offsetAndRotation(-14.15F, -6.075F, 21.0F, 2.4079F, 1.5005F, 2.3519F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(97, 82).addBox(-3.0935F, -1.8756F, 0.0F, 6.1846F, 3.7013F, 0.0F, N), PartPose.offsetAndRotation(14.15F, -6.075F, 21.0F, 2.4079F, -1.5005F, -2.3519F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(62, 62).addBox(-3.0712F, -2.7216F, 0.0F, 6.149F, 5.6415F, 0.0F, N), PartPose.offsetAndRotation(-13.9F, -10.6F, 21.0F, -2.6495F, 1.5146F, -2.5199F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(75, 62).addBox(-3.0778F, -2.7216F, 0.0F, 6.149F, 5.6415F, 0.0F, N), PartPose.offsetAndRotation(13.9F, -10.6F, 21.0F, -2.6495F, -1.5146F, 2.5199F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(152, 110).addBox(-3.0154F, -0.8485F, 0.0F, 6.0308F, 1.6969F, 0.0F, N), PartPose.offsetAndRotation(-12.95F, -13.9F, 21.0F, 2.9445F, 1.5108F, -2.5536F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(165, 110).addBox(-3.0154F, -0.8485F, 0.0F, 6.0308F, 1.6969F, 0.0F, N), PartPose.offsetAndRotation(12.95F, -13.9F, 21.0F, 2.9445F, -1.5108F, 2.5536F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(211, 112).addBox(-2.2776F, -0.8404F, 0.0F, 4.5508F, 1.7998F, 0.0F, N), PartPose.offsetAndRotation(-12.975F, -3.975F, 26.2F, 3.1308F, 1.3339F, 2.6002F));
        body.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(221, 112).addBox(-2.2732F, -0.8404F, 0.0F, 4.5508F, 1.7998F, 0.0F, N), PartPose.offsetAndRotation(12.975F, -3.975F, 26.2F, 3.1308F, -1.3339F, -2.6002F));
        body.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(123, 89).addBox(-2.4555F, -1.8367F, 0.0F, 4.9345F, 3.5794F, 0.0F, N), PartPose.offsetAndRotation(-13.525F, -6.45F, 26.2F, 2.6634F, 1.3226F, 2.5792F));
        body.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(133, 89).addBox(-2.479F, -1.8367F, 0.0F, 4.9345F, 3.5794F, 0.0F, N), PartPose.offsetAndRotation(13.525F, -6.45F, 26.2F, 2.6634F, -1.3226F, -2.5792F));
        body.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(61, 73).addBox(-2.7248F, -2.2304F, 0.0F, 5.2455F, 4.4779F, 0.0F, N), PartPose.offsetAndRotation(-13.4F, -10.45F, 26.2F, 1.735F, 0.0037F, 1.6821F));
        body.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(72, 73).addBox(-2.5208F, -2.2304F, 0.0F, 5.2455F, 4.4779F, 0.0F, N), PartPose.offsetAndRotation(13.4F, -10.45F, 26.2F, 1.735F, -0.0037F, -1.6821F));
        body.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(231, 112).addBox(-2.3436F, -0.8943F, 0.0F, 4.6734F, 1.6881F, 0.0F, N), PartPose.offsetAndRotation(-12.625F, -13.3F, 26.2F, -2.7228F, 1.3444F, -1.9942F));
        body.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(241, 112).addBox(-2.3298F, -0.8943F, 0.0F, 4.6734F, 1.6881F, 0.0F, N), PartPose.offsetAndRotation(12.625F, -13.3F, 26.2F, -2.7228F, -1.3444F, 1.9942F));
        body.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(107, 118).addBox(-0.8545F, -0.7157F, 0.0F, 1.6736F, 1.565F, 0.0F, N), PartPose.offsetAndRotation(-12.0F, -4.65F, 28.9F, 3.1222F, 0.6584F, 2.6775F));
        body.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(111, 118).addBox(-0.8191F, -0.7157F, 0.0F, 1.6736F, 1.565F, 0.0F, N), PartPose.offsetAndRotation(12.0F, -4.65F, 28.9F, 3.1222F, -0.6584F, -2.6775F));
        body.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(158, 114).addBox(-1.8011F, -0.8272F, 0.0F, 3.4132F, 1.6361F, 0.0F, N), PartPose.offsetAndRotation(-12.425F, -6.85F, 28.9F, -2.4746F, 0.0037F, -1.6559F));
        body.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(165, 114).addBox(-1.6121F, -0.8272F, 0.0F, 3.4132F, 1.6361F, 0.0F, N), PartPose.offsetAndRotation(12.425F, -6.85F, 28.9F, -2.4746F, -0.0037F, 1.6559F));
        body.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(76, 114).addBox(-2.0561F, -0.8112F, 0.0F, 3.8118F, 1.6369F, 0.0F, N), PartPose.offsetAndRotation(-12.425F, -10.1F, 28.9F, 2.4769F, 0.0026F, 1.6475F));
        body.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(84, 114).addBox(-1.7557F, -0.8112F, 0.0F, 3.8118F, 1.6369F, 0.0F, N), PartPose.offsetAndRotation(12.425F, -10.1F, 28.9F, 2.4769F, -0.0026F, -1.6475F));
        body.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(210, 99).addBox(-2.6929F, -1.2303F, 0.0F, 4.9645F, 2.5794F, 0.0F, N), PartPose.offsetAndRotation(-9.2F, -7.5F, -28.5F, -1.0658F, 0.0305F, 0.0756F));
        body.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(220, 99).addBox(-2.2716F, -1.2303F, 0.0F, 4.9645F, 2.5794F, 0.0F, N), PartPose.offsetAndRotation(9.2F, -7.5F, -28.5F, -1.0658F, -0.0305F, -0.0756F));
        body.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(237, 93).addBox(-4.2387F, -1.2108F, 0.0F, 8.0025F, 2.4269F, 0.0F, N), PartPose.offsetAndRotation(-3.75F, -7.5F, -28.5F, -1.1393F, 0.0006F, -0.0264F));
        body.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(234, 96).addBox(-3.7638F, -1.2108F, 0.0F, 8.0025F, 2.4269F, 0.0F, N), PartPose.offsetAndRotation(3.75F, -7.5F, -28.5F, -1.1393F, -0.0006F, 0.0264F));
        body.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(110, 85).addBox(-2.6666F, -1.138F, 0.0F, 6.2578F, 3.4141F, 0.0F, N), PartPose.offsetAndRotation(-9.5333F, -8.5667F, -25.6F, -1.0577F, -1.041F, -0.3217F));
        body.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(123, 85).addBox(-3.7297F, -2.2795F, 0.0F, 6.2578F, 3.4192F, 0.0F, N), PartPose.offsetAndRotation(-10.9F, -9.6F, -23.8F, -0.724F, -1.041F, -0.3217F));
        body.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(136, 85).addBox(-3.5912F, -1.138F, 0.0F, 6.2578F, 3.4141F, 0.0F, N), PartPose.offsetAndRotation(9.5333F, -8.5667F, -25.6F, -1.0577F, 1.041F, 0.3217F));
        body.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(149, 85).addBox(-2.528F, -2.2795F, 0.0F, 6.2578F, 3.4192F, 0.0F, N), PartPose.offsetAndRotation(10.9F, -9.6F, -23.8F, -0.724F, 1.041F, 0.3217F));
        body.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(172, 61).addBox(-4.584F, -2.8034F, 0.0F, 8.8023F, 5.6092F, 0.0F, N), PartPose.offsetAndRotation(-4.2F, -8.75F, -24.7F, -1.2983F, 0.0003F, -0.0237F));
        body.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(190, 61).addBox(-4.2182F, -2.8034F, 0.0F, 8.8023F, 5.6092F, 0.0F, N), PartPose.offsetAndRotation(4.2F, -8.75F, -24.7F, -1.2983F, -0.0003F, 0.0237F));
        body.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(90, 86).addBox(-2.6035F, -1.7354F, 0.0F, 5.1914F, 3.2508F, 0.0F, N), PartPose.offsetAndRotation(-10.95F, -13.95F, 15.5F, -0.8221F, 1.4867F, 1.0479F));
        body.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(101, 89).addBox(-2.5879F, -1.7354F, 0.0F, 5.1914F, 3.2508F, 0.0F, N), PartPose.offsetAndRotation(10.95F, -13.95F, 15.5F, -0.8221F, -1.4867F, -1.0479F));
        body.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(189, 55).addBox(-4.8494F, -2.5165F, 0.0F, 9.6012F, 5.0227F, 0.0F, N), PartPose.offsetAndRotation(-4.75F, -13.575F, 15.5F, -1.5012F, 0.0011F, -0.0157F));
        body.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(36, 56).addBox(-4.7518F, -2.5165F, 0.0F, 9.6012F, 5.0227F, 0.0F, N), PartPose.offsetAndRotation(4.75F, -13.575F, 15.5F, -1.5012F, -0.0011F, 0.0157F));
        body.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(162, 85).addBox(-3.0951F, -1.6234F, 0.0F, 6.1931F, 3.2458F, 0.0F, N), PartPose.offsetAndRotation(-10.775F, -14.1F, 21.0F, -1.321F, -1.5127F, -0.0007F));
        body.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(175, 85).addBox(-3.098F, -1.6234F, 0.0F, 6.1931F, 3.2458F, 0.0F, N), PartPose.offsetAndRotation(10.775F, -14.1F, 21.0F, -1.321F, 1.5127F, 0.0007F));
        body.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(56, 48).addBox(-4.8062F, -3.0047F, 0.0F, 9.4145F, 6.0072F, 0.0F, N), PartPose.offsetAndRotation(-4.6F, -13.875F, 21.0F, -1.5304F, 0.0002F, -0.038F));
        body.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(75, 48).addBox(-4.6083F, -3.0047F, 0.0F, 9.4145F, 6.0072F, 0.0F, N), PartPose.offsetAndRotation(4.6F, -13.875F, 21.0F, -1.5304F, -0.0002F, 0.038F));
        body.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(120, 99).addBox(-2.8014F, -0.7784F, 0.0F, 6.1351F, 2.335F, 0.0F, N), PartPose.offsetAndRotation(-9.7333F, -13.9333F, 25.4667F, -1.5748F, -0.7997F, 0.1882F));
        body.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(133, 99).addBox(-3.186F, -1.9645F, 0.0F, 6.1351F, 2.9468F, 0.0F, N), PartPose.offsetAndRotation(-10.7333F, -13.8F, 26.9333F, -1.8972F, -0.7997F, 0.1882F));
        body.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(146, 99).addBox(-3.3338F, -0.7784F, 0.0F, 6.1351F, 2.335F, 0.0F, N), PartPose.offsetAndRotation(9.7333F, -13.9333F, 25.4667F, -1.5748F, 0.7997F, -0.1882F));
        body.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(159, 99).addBox(-2.9491F, -1.9645F, 0.0F, 6.1351F, 2.9468F, 0.0F, N), PartPose.offsetAndRotation(10.7333F, -13.8F, 26.9333F, -1.8972F, 0.7997F, -0.1882F));
        body.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(95, 68).addBox(-4.7486F, -2.2059F, 0.0F, 9.0088F, 4.4101F, 0.0F, N), PartPose.offsetAndRotation(-4.25F, -13.875F, 26.2F, -1.6322F, 0.0002F, -0.0412F));
        body.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(165, 72).addBox(-4.2602F, -2.2059F, 0.0F, 9.0088F, 4.4101F, 0.0F, N), PartPose.offsetAndRotation(4.25F, -13.875F, 26.2F, -1.6322F, -0.0002F, 0.0412F));
        body.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(18, 90).addBox(-11.9F, -1.4F, 0.0F, 23.8F, 2.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -7.0F, 29.4F, -3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(18, 93).addBox(-11.9F, -1.5F, 0.0F, 23.8F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -9.9F, 29.4F, -3.1416F, 0.0F, -3.1416F));
        body.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(112, 26).addBox(-7.8445F, -2.3925F, 0.0F, 16.3933F, 9.0683F, 0.0F, N), PartPose.offsetAndRotation(11.0668F, -15.9124F, -4.9333F, 1.5708F, -0.6572F, -1.7806F));
        body.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(112, 36).addBox(-8.5488F, -2.3925F, 0.0F, 16.3933F, 9.0683F, 0.0F, N), PartPose.offsetAndRotation(-11.0668F, -15.9124F, -4.9333F, 1.5708F, 0.6572F, 1.7806F));
        body.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(214, 13).addBox(-6.6649F, -5.1644F, 0.0F, 11.9181F, 11.3596F, 0.0F, N), PartPose.offsetAndRotation(10.6086F, -18.0642F, 6.28F, 1.5708F, -1.5005F, -1.7806F));
        body.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(68, 17).addBox(-5.2531F, -5.1644F, 0.0F, 11.9181F, 11.3596F, 0.0F, N), PartPose.offsetAndRotation(-10.6086F, -18.0642F, 6.28F, 1.5708F, 1.5005F, 1.7806F));
        body.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(0, 48).addBox(-7.9263F, -2.1226F, 0.0F, 13.6789F, 7.518F, 0.0F, N), PartPose.offsetAndRotation(11.2314F, -15.1397F, 16.9167F, -1.5708F, -1.01F, 1.361F));
        body.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(28, 48).addBox(-5.7526F, -2.1226F, 0.0F, 13.6789F, 7.518F, 0.0F, N), PartPose.offsetAndRotation(-11.2314F, -15.1397F, 16.9167F, -1.5708F, 1.01F, -1.361F));
        body.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(0, 78).addBox(-6.942F, -1.6606F, 0.0F, 13.8842F, 3.3213F, 0.0F, N), PartPose.offsetAndRotation(10.2819F, -17.25F, -6.9F, 0.0F, 0.668F, 1.5708F));
        body.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(28, 78).addBox(-6.9421F, -1.6606F, 0.0F, 13.8842F, 3.3213F, 0.0F, N), PartPose.offsetAndRotation(-10.2819F, -17.25F, -6.9F, 0.0F, 0.668F, 1.5708F));
        body.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(0, 99).addBox(-8.2152F, -1.4157F, 0.0F, 16.4305F, 2.8315F, 0.0F, N), PartPose.offsetAndRotation(10.037F, -18.4F, 15.6F, -3.1416F, -1.0199F, 1.5708F));
        body.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(242, 106).addBox(-3.4F, -0.978F, 0.0F, 6.8F, 1.9559F, 0.0F, N), PartPose.offsetAndRotation(-8.8F, -23.3625F, 3.0F, -0.958F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(242, 108).addBox(-3.4F, -0.978F, 0.0F, 6.8F, 1.9559F, 0.0F, N), PartPose.offsetAndRotation(8.8F, -23.3625F, 3.0F, -0.958F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(223, 81).addBox(-3.4F, -1.5117F, 0.0F, 6.8F, 3.0233F, 0.0F, N), PartPose.offsetAndRotation(-6.5F, -24.1125F, 3.0F, -1.4464F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(237, 81).addBox(-3.4F, -1.5117F, 0.0F, 6.8F, 3.0233F, 0.0F, N), PartPose.offsetAndRotation(6.5F, -24.1125F, 3.0F, -1.6952F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(219, 47).addBox(-5.0F, -3.4F, 0.0F, 10.0F, 6.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -24.3F, 3.0F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(40, 96).addBox(-9.6F, -1.3601F, 0.0F, 19.2F, 2.7203F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -23.5F, -1.5F, -0.942F, 0.0F, 0.0F));
        body.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(79, 96).addBox(-9.6F, -1.3601F, 0.0F, 19.2F, 2.7203F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -23.5F, 7.5F, 2.1996F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(214, 67).addBox(0.0F, -0.25F, -2.2F, 13.0F, 0.5F, 4.4F, NSDU)
            .texOffs(0, 68).addBox(-13.0F, -0.25F, -2.2F, 13.0F, 0.5F, 4.4F, NSDU), PartPose.offsetAndRotation(0.0F, -18.65F, 25.2F, 0.1571F, 0.0F, 0.0F));
        body.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(197, 89).addBox(-1.3F, -0.8F, -0.7F, 2.6F, 1.6F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.6F, -13.5F, -6.8F, 0.0F, 0.1571F, 0.0F));
        body.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(206, 89).addBox(-1.3F, -0.8F, -0.7F, 2.6F, 1.6F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.6F, -13.5F, -6.8F, 0.0F, -0.1571F, 0.0F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(91, 120).addBox(-10.6F, -4.0F, -29.6F, 21.2F, 0.8F, 0.0F, N)
            .texOffs(168, 102).addBox(-10.9F, -5.2F, -29.6F, 21.8F, 1.2F, 0.0F, N)
            .texOffs(211, 118).addBox(-10.9F, -6.2F, -29.6F, 21.8F, 1.0F, 0.0F, N)
            .texOffs(134, 120).addBox(-10.6F, -6.8F, -29.6F, 21.2F, 0.6F, 0.0F, N)
            .texOffs(177, 120).addBox(-10.0F, -6.9F, -29.6F, 20.0F, 0.1F, 0.0F, N)
            .texOffs(0, 121).addBox(-7.0F, -7.1F, -29.6F, 14.0F, 0.2F, 0.0F, N)
            .texOffs(251, 67).addBox(3.85F, -6.2F, -30.2F, 0.7F, 3.2F, 1.2F, CubeDeformation.NONE)
            .texOffs(251, 72).addBox(-4.55F, -6.2F, -30.2F, 0.7F, 3.2F, 1.2F, CubeDeformation.NONE), PartPose.ZERO);
        body_detail.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(28, 114).addBox(-1.8243F, -0.6786F, 0.0F, 3.7346F, 1.2739F, 0.0F, N), PartPose.offsetAndRotation(-11.25F, -3.475F, -28.5F, 0.4603F, 0.7721F, -0.1405F));
        body_detail.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(36, 114).addBox(-1.9103F, -0.6786F, 0.0F, 3.7346F, 1.2739F, 0.0F, N), PartPose.offsetAndRotation(11.25F, -3.475F, -28.5F, 0.4603F, -0.7721F, 0.1405F));
        body_detail.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(130, 114).addBox(-1.7288F, -0.7884F, 0.0F, 3.4348F, 1.3286F, 0.0F, N), PartPose.offsetAndRotation(-11.275F, -7.2F, -28.5F, -0.1572F, 0.7325F, 0.5203F));
        body_detail.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(137, 114).addBox(-1.706F, -0.7884F, 0.0F, 3.4348F, 1.3286F, 0.0F, N), PartPose.offsetAndRotation(11.275F, -7.2F, -28.5F, -0.1572F, -0.7325F, -0.5203F));
        body_detail.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(115, 118).addBox(-0.8776F, -0.8187F, 0.0F, 1.7778F, 1.4984F, 0.0F, N), PartPose.offsetAndRotation(-11.9F, -12.35F, 28.9F, 3.118F, 0.6135F, -2.5538F));
        body_detail.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(119, 118).addBox(-0.9003F, -0.8187F, 0.0F, 1.7778F, 1.4984F, 0.0F, N), PartPose.offsetAndRotation(11.9F, -12.35F, 28.9F, 3.118F, -0.6135F, 2.5538F));
        body_detail.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(10, 113).addBox(-1.7778F, -0.7155F, 0.0F, 4.0049F, 1.449F, 0.0F, N), PartPose.offsetAndRotation(-9.75F, -13.0F, 28.9F, 2.3695F, 0.0036F, 3.0882F));
        body_detail.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(19, 114).addBox(-2.2272F, -0.7155F, 0.0F, 4.0049F, 1.449F, 0.0F, N), PartPose.offsetAndRotation(9.75F, -13.0F, 28.9F, 2.3695F, -0.0036F, -3.0882F));
        body_detail.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(34, 110).addBox(-4.0224F, -0.7247F, 0.0F, 8.0432F, 1.4856F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, -13.225F, 28.9F, 2.3803F, -0.0031F, 3.1071F));
        body_detail.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(51, 110).addBox(-4.0207F, -0.7247F, 0.0F, 8.0432F, 1.4856F, 0.0F, N), PartPose.offsetAndRotation(4.0F, -13.225F, 28.9F, 2.3803F, 0.0031F, -3.1071F));
        body_detail.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(74, 102).addBox(-11.7F, -0.6F, 0.0F, 23.4F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -5.0F, 29.4F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(0, 120).addBox(-11.7F, -0.5F, 0.0F, 23.4F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -11.9F, 29.4F, -3.1416F, 0.0F, -3.1416F));
        body_detail.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(211, 119).addBox(-11.0F, -0.1F, 0.0F, 22.0F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -12.5F, 29.4F, -3.1416F, 0.0F, -3.1416F));
        body_detail.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(217, 120).addBox(-8.0F, -0.1333F, 0.0F, 16.0F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -12.6667F, 29.4F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(122, 106).addBox(-7.0384F, -0.3F, -0.3F, 14.0769F, 0.6F, 0.6F, NSWED), PartPose.offsetAndRotation(10.6019F, -17.25F, -6.9F, 1.2354F, 0.6572F, 1.361F));
        body_detail.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(152, 106).addBox(-7.0385F, -0.3F, -0.3F, 14.0769F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.6019F, -17.25F, -6.9F, 1.9062F, 0.6572F, 1.7806F));
        body_detail.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(180, 104).addBox(-8.2661F, -0.3F, -0.3F, 16.5322F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.357F, -18.4F, 15.6F, -1.3244F, -1.01F, 1.361F));
        body_detail.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(215, 104).addBox(-8.2661F, -0.3F, -0.3F, 16.5322F, 0.6F, 0.6F, NSWED), PartPose.offsetAndRotation(-10.357F, -18.4F, 15.6F, -1.8172F, -1.01F, 1.7806F));
        body_detail.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(207, 114).addBox(-1.549F, -0.4811F, 0.0F, 2.9834F, 1.4433F, 0.0F, N), PartPose.offsetAndRotation(9.0667F, -23.1417F, -1.1333F, 1.5158F, -0.8292F, -2.4882F));
        body_detail.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(156, 112).addBox(-2.6795F, -0.9141F, 0.0F, 5.3442F, 1.3712F, 0.0F, N), PartPose.offsetAndRotation(7.5333F, -23.6417F, -1.1333F, -1.0923F, 0.4243F, 0.3347F));
        body_detail.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(213, 114).addBox(-1.4344F, -0.4811F, 0.0F, 2.9834F, 1.4433F, 0.0F, N), PartPose.offsetAndRotation(-9.0667F, -23.1417F, -1.1333F, 1.5158F, 0.8292F, 2.4882F));
        body_detail.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(167, 112).addBox(-2.6646F, -0.9141F, 0.0F, 5.3442F, 1.3712F, 0.0F, N), PartPose.offsetAndRotation(-7.5333F, -23.6417F, -1.1333F, -1.0923F, -0.4243F, -0.3347F));
        body_detail.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(219, 114).addBox(-1.4345F, -0.4811F, 0.0F, 2.9834F, 1.4433F, 0.0F, N), PartPose.offsetAndRotation(9.0667F, -23.1417F, 7.1333F, -1.6258F, -0.8292F, 0.6534F));
        body_detail.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(178, 112).addBox(-2.6646F, -0.9141F, 0.0F, 5.3442F, 1.3712F, 0.0F, N), PartPose.offsetAndRotation(7.5333F, -23.6417F, 7.1333F, 2.0493F, 0.4243F, -2.8069F));
        body_detail.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(225, 114).addBox(-1.5489F, -0.4811F, 0.0F, 2.9834F, 1.4433F, 0.0F, N), PartPose.offsetAndRotation(-9.0667F, -23.1417F, 7.1333F, -1.6258F, 0.8292F, -0.6534F));
        body_detail.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(189, 112).addBox(-2.6796F, -0.9141F, 0.0F, 5.3442F, 1.3712F, 0.0F, N), PartPose.offsetAndRotation(-7.5333F, -23.6417F, 7.1333F, 2.0493F, -0.4243F, 2.8069F));
        body_detail.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(231, 114).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSWDU), PartPose.offsetAndRotation(13.7F, -5.0F, -17.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(237, 114).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, -17.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(243, 114).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, -17.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(249, 114).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, -17.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(0, 115).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, -17.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(6, 115).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, -17.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(12, 115).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, -17.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(18, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, -17.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(24, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, -17.0F, -1.5708F, -0.6378F, 1.5708F));
    }

    private static void body2(PartDefinition root) {
        PartDefinition body = root.getChild("body");
        PartDefinition body_detail = root.getChild("body").getChild("detail");
        body_detail.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(30, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, -17.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(36, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSEDU), PartPose.offsetAndRotation(13.7F, -5.0F, -17.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(42, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSWDU), PartPose.offsetAndRotation(-13.7F, -5.0F, -17.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(48, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, -17.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(54, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, -17.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(60, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, -17.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(66, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, -17.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(72, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, -17.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(78, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, -17.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(84, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, -17.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(90, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, -17.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(96, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, -17.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(102, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSEDU), PartPose.offsetAndRotation(-13.7F, -5.0F, -17.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(108, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSWDU), PartPose.offsetAndRotation(13.7F, -5.0F, 18.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(114, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, 18.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(120, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, 18.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(126, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, 18.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(132, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, 18.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(138, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, 18.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(144, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, 18.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(150, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, 18.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(156, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, 18.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(162, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -5.0F, 18.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(168, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSEDU), PartPose.offsetAndRotation(13.7F, -5.0F, 18.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(174, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSWDU), PartPose.offsetAndRotation(-13.7F, -5.0F, 18.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(180, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, 18.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(186, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, 18.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(192, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, 18.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(198, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, 18.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(204, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, 18.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(210, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, 18.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(216, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, 18.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(222, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, 18.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(228, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -5.0F, 18.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(234, 116).addBox(-1.0189F, -6.5F, -0.45F, 2.0379F, 0.65F, 0.9F, NSEDU), PartPose.offsetAndRotation(-13.7F, -5.0F, 18.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(10, 90).addBox(-0.5F, -1.6F, -0.3F, 1.0F, 3.2F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.7F, -5.2F, 11.0F, -1.5708F, 0.1745F, 0.0F));
        body_detail.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(112, 73).addBox(-0.5F, -2.0F, -0.35F, 1.0F, 4.0F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.7F, -11.55F, 10.8F, -1.5708F, 0.1745F, 0.0F));
        body_detail.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(14, 90).addBox(-0.5F, -1.6F, -0.3F, 1.0F, 3.2F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.7F, -5.2F, 11.0F, -1.5708F, -0.1745F, 0.0F));
        body_detail.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(116, 73).addBox(-0.5F, -2.0F, -0.35F, 1.0F, 4.0F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.7F, -11.55F, 10.8F, -1.5708F, -0.1745F, 0.0F));
        body_detail.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(249, 120).addBox(4.1F, -10.25F, -13.45F, 2.2F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(50, 121).addBox(4.1F, -10.25F, 13.0F, 2.2F, 0.5F, 0.45F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(63, 118).addBox(-1.0F, -0.55F, -1.1F, 2.0F, 1.05F, 0.4F, NWEDU), PartPose.offsetAndRotation(-14.6F, -13.5F, -6.8F, 0.0F, 0.1571F, 0.0F));
        body_detail.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(73, 118).addBox(-1.0F, -0.55F, -1.1F, 2.0F, 1.05F, 0.4F, NWEDU), PartPose.offsetAndRotation(14.6F, -13.5F, -6.8F, 0.0F, -0.1571F, 0.0F));
        PartDefinition hood = body.addOrReplaceChild("hood", CubeListBuilder.create(), PartPose.offset(0.0F, -12.1898F, -9.8828F));
        hood.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(83, 73).addBox(-2.5796F, -2.2142F, 0.0F, 5.1998F, 4.1734F, 0.0F, N), PartPose.offsetAndRotation(-10.3F, 1.4648F, -9.6172F, -0.1036F, -1.3563F, -1.0582F));
        hood.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(94, 73).addBox(-2.6202F, -2.2142F, 0.0F, 5.1998F, 4.1734F, 0.0F, N), PartPose.offsetAndRotation(10.3F, 1.4648F, -9.6172F, -0.1036F, 1.3563F, 1.0582F));
        hood.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(208, 61).addBox(-4.563F, -2.5626F, 0.0F, 8.8251F, 5.1164F, 0.0F, N), PartPose.offsetAndRotation(-4.25F, 2.1648F, -9.6172F, -1.3648F, -0.001F, -0.0179F));
        hood.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(226, 61).addBox(-4.2621F, -2.5626F, 0.0F, 8.8251F, 5.1164F, 0.0F, N), PartPose.offsetAndRotation(4.25F, 2.1648F, -9.6172F, -1.3648F, 0.001F, 0.0179F));
        hood.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(13, 73).addBox(-2.9632F, -2.3355F, 0.0F, 5.8699F, 4.154F, 0.0F, N), PartPose.offsetAndRotation(-10.2F, 0.9648F, -4.3672F, 1.711F, -1.4621F, -2.903F));
        hood.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(25, 73).addBox(-2.9067F, -2.3355F, 0.0F, 5.8699F, 4.154F, 0.0F, N), PartPose.offsetAndRotation(10.2F, 0.9648F, -4.3672F, 1.711F, 1.4621F, 2.903F));
        hood.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(0, 62).addBox(-4.5482F, -2.7531F, 0.0F, 8.808F, 5.5127F, 0.0F, N), PartPose.offsetAndRotation(-4.25F, 1.5148F, -4.3672F, -1.5238F, -0.0008F, -0.0294F));
        hood.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(18, 62).addBox(-4.2598F, -2.7531F, 0.0F, 8.808F, 5.5127F, 0.0F, N), PartPose.offsetAndRotation(4.25F, 1.5148F, -4.3672F, -1.5238F, 0.0008F, 0.0294F));
        hood.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(172, 114).addBox(-1.3105F, -0.8769F, 0.0F, 3.1367F, 1.6649F, 0.0F, N), PartPose.offsetAndRotation(-10.4F, 0.6648F, -0.8672F, -1.2272F, 0.0321F, 0.3029F));
        hood.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(179, 114).addBox(-1.8262F, -0.8769F, 0.0F, 3.1367F, 1.6649F, 0.0F, N), PartPose.offsetAndRotation(10.4F, 0.6648F, -0.8672F, -1.2272F, -0.0321F, -0.3029F));
        hood.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(132, 108).addBox(-4.9153F, -0.9034F, 0.0F, 9.5017F, 1.8667F, 0.0F, N), PartPose.offsetAndRotation(-4.575F, 0.8898F, -0.8672F, -0.9778F, 0.0054F, -0.0291F));
        hood.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(152, 108).addBox(-4.5864F, -0.9034F, 0.0F, 9.5017F, 1.8667F, 0.0F, N), PartPose.offsetAndRotation(4.575F, 0.8898F, -0.8672F, -0.9778F, -0.0054F, 0.0291F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(0, 56).addBox(0.0F, -2.7F, -30.6F, 13.0F, 0.7F, 4.6F, NSEDU)
            .texOffs(136, 61).addBox(-13.0F, -2.7F, -30.6F, 13.0F, 0.7F, 4.6F, NSWDU)
            .texOffs(0, 82).addBox(-10.2F, -5.8F, -29.95F, 5.8F, 2.4F, 1.15F, CubeDeformation.NONE)
            .texOffs(14, 82).addBox(4.4F, -5.8F, -29.95F, 5.8F, 2.4F, 1.15F, CubeDeformation.NONE)
            .texOffs(140, 81).addBox(-4.0F, -5.8F, -29.95F, 8.0F, 2.6F, 1.15F, CubeDeformation.NONE)
            .texOffs(120, 77).addBox(-11.6F, -9.6F, 29.2F, 23.2F, 3.0F, 0.4F, CubeDeformation.NONE)
            .texOffs(35, 68).addBox(0.0F, -4.4F, 27.4F, 12.0F, 2.0F, 2.6F, NSEDU)
            .texOffs(65, 68).addBox(-12.0F, -4.4F, 27.4F, 12.0F, 2.0F, 2.6F, NSWDU)
            .texOffs(236, 72).addBox(-3.4F, -10.0F, 29.45F, 6.8F, 3.8F, 0.3F, CubeDeformation.NONE)
            .texOffs(188, 85).addBox(-3.0F, -9.6F, 29.55F, 6.0F, 3.0F, 0.4F, SWEDU)
            .texOffs(216, 77).addBox(-6.0F, -14.0F, 21.6F, 12.0F, 0.25F, 3.0F, CubeDeformation.NONE)
            .texOffs(144, 47).addBox(-10.8F, -10.4F, -10.6F, 21.6F, 7.4F, 0.6F, NSWEU)
            .texOffs(136, 55).addBox(-10.8F, -12.0F, -11.8F, 21.6F, 1.2F, 4.4F, NSWDU)
            .texOffs(165, 67).addBox(-10.8F, -10.8F, -10.6F, 21.6F, 2.2F, 2.8F, NSWU)
            .texOffs(168, 77).addBox(-10.8F, -8.6F, -10.6F, 21.6F, 1.6F, 2.0F, NSWEU)
            .texOffs(184, 72).addBox(3.0F, -13.0F, -9.8F, 6.0F, 1.6F, 2.7F, NSWED)
            .texOffs(101, 14).addBox(-10.8F, -13.4F, 11.8F, 21.6F, 10.4F, 0.8F, CubeDeformation.NONE)
            .texOffs(189, 47).addBox(-4.6F, -15.4F, 13.6F, 9.2F, 2.0F, 5.4F, NSWED), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(146, 13).addBox(-16.2525F, -7.4891F, 0.0F, 33.8817F, 11.5469F, 0.0F, N), PartPose.offsetAndRotation(10.6364F, -15.7729F, 4.8F, 1.5708F, -1.5005F, -1.7806F));
        trim.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(0, 17).addBox(-17.6292F, -7.4891F, 0.0F, 33.8817F, 11.5469F, 0.0F, N), PartPose.offsetAndRotation(-10.6364F, -15.7729F, 4.8F, 1.5708F, 1.5005F, 1.7806F));
        trim.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(0, 39).addBox(-9.65F, -4.3453F, 0.0F, 16.0F, 8.6906F, 0.0F, N), PartPose.offsetAndRotation(10.5863F, -17.2083F, 0.85F, -0.2098F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(32, 39).addBox(-6.35F, -4.3453F, 0.0F, 16.0F, 8.6906F, 0.0F, N), PartPose.offsetAndRotation(-10.5863F, -17.2083F, 0.85F, -0.2098F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(219, 54).addBox(-5.4159F, -2.1352F, 0.0F, 9.4418F, 6.5363F, 0.0F, N), PartPose.offsetAndRotation(10.7354F, -16.5083F, 12.1F, -1.5708F, -1.0205F, 1.361F));
        trim.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(56, 55).addBox(-4.0259F, -2.1352F, 0.0F, 9.4418F, 6.5363F, 0.0F, N), PartPose.offsetAndRotation(-10.7354F, -16.5083F, 12.1F, -1.5708F, 1.0205F, -1.361F));
        trim.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(101, 0).addBox(-11.1426F, -6.9421F, 0.0F, 22.2852F, 13.8842F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -17.1757F, -6.8058F, -0.668F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-10.6528F, -8.2152F, 0.0F, 21.3056F, 16.4305F, 0.0F, N)
            .texOffs(43, 0).addBox(-10.6528F, -8.2152F, 0.0F, 21.3056F, 16.4305F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -18.2978F, 15.5372F, 2.1217F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(111, 93).addBox(-9.833F, -0.175F, -0.85F, 19.666F, 0.35F, 1.7F, NSDU), PartPose.offsetAndRotation(0.0F, -15.207F, 20.57F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(154, 93).addBox(-9.5216F, -0.175F, -0.85F, 19.0433F, 0.35F, 1.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -16.669F, 18.19F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(196, 93).addBox(-9.2103F, -0.175F, -0.85F, 18.4206F, 0.35F, 1.7F, NSEDU), PartPose.offsetAndRotation(0.0F, -18.131F, 15.81F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(0, 96).addBox(-8.8989F, -0.175F, -0.85F, 17.7979F, 0.35F, 1.7F, NSEDU), PartPose.offsetAndRotation(0.0F, -19.593F, 13.43F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(196, 96).addBox(-8.5876F, -0.175F, -0.85F, 17.1752F, 0.35F, 1.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -21.055F, 11.05F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(44, 29).addBox(-9.1F, -4.9F, 0.0F, 18.2F, 9.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -22.45F, 3.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSWDU), PartPose.offsetAndRotation(12.05F, -5.0F, -17.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSD), PartPose.offsetAndRotation(12.05F, -5.0F, -17.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSD), PartPose.offsetAndRotation(12.05F, -5.0F, -17.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSD), PartPose.offsetAndRotation(12.05F, -5.0F, -17.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSD), PartPose.offsetAndRotation(12.05F, -5.0F, -17.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSD), PartPose.offsetAndRotation(12.05F, -5.0F, -17.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSD), PartPose.offsetAndRotation(12.05F, -5.0F, -17.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSEDU), PartPose.offsetAndRotation(12.05F, -5.0F, -17.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(146, 0).addBox(-6.1F, -6.1F, 0.0F, 12.2F, 12.2F, 0.0F, N), PartPose.offsetAndRotation(10.4F, -5.0F, -17.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSWDU), PartPose.offsetAndRotation(-12.05F, -5.0F, -17.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSU), PartPose.offsetAndRotation(-12.05F, -5.0F, -17.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSU), PartPose.offsetAndRotation(-12.05F, -5.0F, -17.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSU), PartPose.offsetAndRotation(-12.05F, -5.0F, -17.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSU), PartPose.offsetAndRotation(-12.05F, -5.0F, -17.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSU), PartPose.offsetAndRotation(-12.05F, -5.0F, -17.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSU), PartPose.offsetAndRotation(-12.05F, -5.0F, -17.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSEDU), PartPose.offsetAndRotation(-12.05F, -5.0F, -17.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(171, 0).addBox(-6.1F, -6.1F, 0.0F, 12.2F, 12.2F, 0.0F, N), PartPose.offsetAndRotation(-10.4F, -5.0F, -17.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSW), PartPose.offsetAndRotation(12.05F, -5.0F, 18.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSD), PartPose.offsetAndRotation(12.05F, -5.0F, 18.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSD), PartPose.offsetAndRotation(12.05F, -5.0F, 18.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSD), PartPose.offsetAndRotation(12.05F, -5.0F, 18.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, SD), PartPose.offsetAndRotation(12.05F, -5.0F, 18.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSD), PartPose.offsetAndRotation(12.05F, -5.0F, 18.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, SD), PartPose.offsetAndRotation(12.05F, -5.0F, 18.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSEDU), PartPose.offsetAndRotation(12.05F, -5.0F, 18.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(196, 0).addBox(-6.1F, -6.1F, 0.0F, 12.2F, 12.2F, 0.0F, N), PartPose.offsetAndRotation(10.4F, -5.0F, 18.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSWDU), PartPose.offsetAndRotation(-12.05F, -5.0F, 18.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSU), PartPose.offsetAndRotation(-12.05F, -5.0F, 18.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSU), PartPose.offsetAndRotation(-12.05F, -5.0F, 18.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSU), PartPose.offsetAndRotation(-12.05F, -5.0F, 18.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, SU), PartPose.offsetAndRotation(-12.05F, -5.0F, 18.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, SU), PartPose.offsetAndRotation(-12.05F, -5.0F, 18.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSU), PartPose.offsetAndRotation(-12.05F, -5.0F, 18.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(249, 85).addBox(-1.3967F, -1.65F, -6.3F, 2.7934F, 3.3F, 0.2F, NSEDU), PartPose.offsetAndRotation(-12.05F, -5.0F, 18.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(221, 0).addBox(-6.1F, -6.1F, 0.0F, 12.2F, 12.2F, 0.0F, N), PartPose.offsetAndRotation(-10.4F, -5.0F, 18.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(248, 99).addBox(-29.6F, -4.6F, 12.4F, 3.0F, 2.0F, 0.5F, NSWED)
            .texOffs(0, 102).addBox(-29.6F, -4.6F, -12.9F, 3.0F, 2.0F, 0.5F, NSWED)
            .texOffs(143, 89).addBox(27.0F, -4.6F, -9.8F, 3.6F, 2.8F, 0.4F, CubeDeformation.NONE)
            .texOffs(152, 89).addBox(27.0F, -4.6F, -6.2F, 3.6F, 2.8F, 0.4F, CubeDeformation.NONE)
            .texOffs(161, 89).addBox(27.0F, -4.6F, -2.6F, 3.6F, 2.8F, 0.4F, NSWEU)
            .texOffs(170, 89).addBox(27.0F, -4.6F, 2.2F, 3.6F, 2.8F, 0.4F, CubeDeformation.NONE)
            .texOffs(179, 89).addBox(27.0F, -4.6F, 5.8F, 3.6F, 2.8F, 0.4F, CubeDeformation.NONE)
            .texOffs(188, 89).addBox(27.0F, -4.6F, 9.4F, 3.6F, 2.8F, 0.4F, CubeDeformation.NONE)
            .texOffs(114, 68).addBox(22.4F, -20.4F, 13.0F, 5.6F, 3.6F, 0.4F, CubeDeformation.NONE)
            .texOffs(0, 73).addBox(22.4F, -20.4F, -13.4F, 5.6F, 3.6F, 0.4F, CubeDeformation.NONE)
            .texOffs(28, 82).addBox(-0.2F, -5.55F, -9.3F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(42, 82).addBox(-0.2F, -5.55F, -3.7F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(56, 82).addBox(-0.2F, -5.55F, 2.7F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(70, 82).addBox(-0.2F, -5.55F, 8.3F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(193, 81).addBox(13.6F, -15.0F, -6.6F, 5.8F, 1.6F, 1.6F, NSWED)
            .texOffs(208, 81).addBox(13.6F, -15.0F, 5.0F, 5.8F, 1.6F, 1.6F, NSWED)
            .texOffs(185, 37).addBox(-9.0F, -12.2F, 10.45F, 8.75F, 8.8F, 0.5F, NSWDU)
            .texOffs(204, 37).addBox(-0.25F, -12.2F, 10.45F, 8.65F, 8.8F, 0.5F, NSEDU)
            .texOffs(223, 37).addBox(-9.0F, -12.2F, -10.95F, 8.75F, 8.8F, 0.5F, NSWDU)
            .texOffs(81, 38).addBox(-0.25F, -12.2F, -10.95F, 8.65F, 8.8F, 0.5F, NSEDU)
            .texOffs(13, 102).addBox(-7.8F, -6.6F, 10.25F, 2.4F, 2.4F, 0.3F, NED)
            .texOffs(19, 102).addBox(-7.8F, -6.6F, -10.55F, 2.4F, 2.4F, 0.3F, SED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(172, 99).addBox(-3.0079F, -1.0278F, 0.0F, 6.0591F, 2.2196F, 0.0F, N), PartPose.offsetAndRotation(12.6704F, -8.5359F, -25.0235F, 0.8481F, -1.1109F, -1.4393F));
        trim.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(185, 99).addBox(-3.0512F, -1.0278F, 0.0F, 6.0591F, 2.2196F, 0.0F, N), PartPose.offsetAndRotation(-12.6704F, -8.5359F, -25.0235F, 0.8481F, 1.1109F, 1.4393F));
        trim.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(242, 37).addBox(-0.35F, -3.0F, -1.5F, 0.7F, 6.0F, 3.0F, NSWEU), PartPose.offsetAndRotation(13.5F, -8.4F, 10.1F, 0.0F, 0.2443F, 0.0F));
        trim.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(116, 46).addBox(-0.35F, -3.0F, -1.5F, 0.7F, 6.0F, 3.0F, NSWEU), PartPose.offsetAndRotation(-13.5F, -8.4F, 10.1F, 0.0F, -0.2443F, 0.0F));
        trim.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(151, 67).addBox(-1.3F, -2.4F, -0.3F, 2.6F, 4.8F, 0.6F, NSWEU), PartPose.offsetAndRotation(8.2F, -16.2F, 24.9F, 1.5708F, -1.3963F, -1.5708F));
        trim.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(158, 67).addBox(-1.3F, -2.4F, -0.3F, 2.6F, 4.8F, 0.6F, NSWEU), PartPose.offsetAndRotation(-8.2F, -16.2F, 24.9F, 1.5708F, -1.3963F, -1.5708F));
        trim.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(146, 25).addBox(0.0F, -1.0F, -3.0F, 10.8F, 11.0F, 0.6F, NSEU)
            .texOffs(169, 25).addBox(0.0F, -12.0F, -3.0F, 10.8F, 11.0F, 0.6F, NSED)
            .texOffs(192, 25).addBox(-10.8F, -1.0F, -3.0F, 10.8F, 11.0F, 0.6F, NSWU)
            .texOffs(215, 25).addBox(-10.8F, -12.0F, -3.0F, 10.8F, 11.0F, 0.6F, NSWD)
            .texOffs(86, 0).addBox(-1.9F, -6.0F, -6.2F, 3.8F, 12.6F, 3.2F, NWEDU)
            .texOffs(126, 55).addBox(-1.7F, -6.0F, -7.5F, 3.4F, 5.5F, 1.3F, NWEDU)
            .texOffs(40, 102).addBox(-0.9F, 1.6F, -6.5F, 1.8F, 2.0F, 0.4F, NWEDU)
            .texOffs(114, 62).addBox(3.0F, -5.7F, -3.4F, 6.0F, 5.2F, 0.4F, D)
            .texOffs(127, 67).addBox(-9.0F, -5.7F, -3.4F, 6.0F, 5.2F, 0.4F, WDU)
            .texOffs(0, 29).addBox(-10.4F, -21.0F, -13.6F, 20.8F, 8.6F, 0.8F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(7, 102).addBox(5.0F, -11.4F, -5.15F, 2.0F, 1.6F, 0.75F, NSWED), PartPose.offsetAndRotation(0.0F, -3.0217F, 4.03F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(64, 39).addBox(-3.2F, -3.35F, -0.7F, 6.4F, 6.7F, 1.4F, NWEDU), PartPose.offsetAndRotation(6.0F, -4.1F, 2.85F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(238, 13).addBox(2.9F, -14.5F, 5.3F, 6.2F, 10.1F, 1.4F, NSWED)
            .texOffs(250, 37).addBox(8.3F, -12.5F, 4.5F, 1.0F, 6.9F, 2.0F, NSWED)
            .texOffs(124, 46).addBox(2.7F, -12.5F, 4.5F, 1.0F, 6.9F, 2.0F, NSWED)
            .texOffs(37, 73).addBox(3.9F, -18.8F, 5.1F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE)
            .texOffs(238, 25).addBox(-9.1F, -14.5F, 5.3F, 6.2F, 10.1F, 1.4F, NSWED)
            .texOffs(130, 46).addBox(-3.7F, -12.5F, 4.5F, 1.0F, 6.9F, 2.0F, NSWED)
            .texOffs(136, 46).addBox(-9.3F, -12.5F, 4.5F, 1.0F, 6.9F, 2.0F, NWED)
            .texOffs(49, 73).addBox(-8.1F, -18.8F, 5.1F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -1.7691F, -0.9881F, -0.2793F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(100, 46).addBox(-3.2F, -3.35F, -0.7F, 6.4F, 6.7F, 1.4F, NWEDU), PartPose.offsetAndRotation(-6.0F, -4.1F, 2.85F, -1.6232F, 0.0F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(243, 89).addBox(-12.8F, -7.4F, -19.9F, 1.2F, 2.2F, 1.2F, CubeDeformation.NONE)
            .texOffs(248, 89).addBox(11.6F, -7.4F, -19.9F, 1.2F, 2.2F, 1.2F, CubeDeformation.NONE)
            .texOffs(0, 90).addBox(-12.8F, -7.4F, 15.1F, 1.2F, 2.2F, 1.2F, CubeDeformation.NONE)
            .texOffs(5, 90).addBox(11.6F, -7.4F, 15.1F, 1.2F, 2.2F, 1.2F, CubeDeformation.NONE)
            .texOffs(28, 118).addBox(-0.8F, -7.0F, -30.0F, 1.6F, 1.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(43, 118).addBox(-9.4F, -10.5F, 29.2F, 1.6F, 0.5F, 0.6F, SE)
            .texOffs(48, 118).addBox(7.8F, -10.5F, 29.2F, 1.6F, 0.5F, 0.6F, SE)
            .texOffs(215, 89).addBox(4.4875F, -6.1125F, 28.9F, 1.425F, 1.425F, 1.6F, NSWED)
            .texOffs(222, 89).addBox(2.2875F, -6.1125F, 28.9F, 1.425F, 1.425F, 1.6F, CubeDeformation.NONE)
            .texOffs(229, 89).addBox(-3.7125F, -6.1125F, 28.9F, 1.425F, 1.425F, 1.6F, NSED)
            .texOffs(236, 89).addBox(-5.9125F, -6.1125F, 28.9F, 1.425F, 1.425F, 1.6F, NSEDU)
            .texOffs(59, 102).addBox(12.84F, -10.35F, 4.3F, 0.08F, 1.1F, 1.6F, CubeDeformation.NONE)
            .texOffs(63, 102).addBox(-12.96F, -10.35F, 4.3F, 0.08F, 1.1F, 1.6F, CubeDeformation.NONE)
            .texOffs(66, 93).addBox(-10.4F, -12.0F, -11.2F, 20.8F, 0.6F, 1.4F, D)
            .texOffs(47, 120).addBox(-10.8F, -10.4F, -7.9F, 21.6F, 0.4F, 0.22F, SD)
            .texOffs(0, 117).addBox(8.3F, -10.15F, -7.9F, 2.2F, 1.1F, 0.35F, SWD)
            .texOffs(6, 117).addBox(-10.5F, -10.15F, -7.9F, 2.2F, 1.1F, 0.35F, SED)
            .texOffs(12, 117).addBox(-4.7F, -10.15F, -7.9F, 2.2F, 1.1F, 0.35F, SWED)
            .texOffs(200, 112).addBox(-8.6F, -8.5F, -8.7F, 5.2F, 1.2F, 0.3F, SWEU)
            .texOffs(93, 118).addBox(0.2F, -6.32F, -1.2F, 1.2F, 0.14F, 1.2F, NSWED)
            .texOffs(98, 118).addBox(-1.4F, -6.32F, -1.2F, 1.2F, 0.14F, 1.2F, NSWED)
            .texOffs(45, 102).addBox(-10.55F, -10.5F, -3.7F, 0.5F, 0.5F, 1.6F, NSED)
            .texOffs(50, 102).addBox(10.05F, -10.5F, -3.7F, 0.5F, 0.5F, 1.6F, NSWD)
            .texOffs(108, 114).addBox(-1.7F, -21.7F, -3.4F, 3.4F, 1.1F, 0.4F, CubeDeformation.NONE), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(0, 107).addBox(-5.4563F, -0.56F, -0.36F, 10.9127F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.6164F, -16.9711F, -5.1999F, 1.2322F, 0.6495F, 1.361F));
        trim_detail.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(24, 107).addBox(-5.4563F, -0.56F, -0.36F, 10.9127F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.6164F, -16.9711F, -5.1999F, 1.9094F, 0.6495F, 1.7806F));
        trim_detail.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(172, 108).addBox(-4.1061F, -0.56F, -0.36F, 8.2122F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.2635F, -18.6283F, 11.9045F, -1.8156F, 1.0205F, -1.7806F));
        trim_detail.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(190, 108).addBox(-4.1061F, -0.56F, -0.36F, 8.2122F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.2635F, -18.6283F, 11.9045F, -1.326F, 1.0205F, -1.361F));
        trim_detail.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(68, 110).addBox(-3.5371F, -0.56F, -0.36F, 7.0743F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.1575F, -14.4304F, 12.0463F, 1.7828F, -1.4258F, -1.7806F));
        trim_detail.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(84, 110).addBox(-3.5371F, -0.56F, -0.36F, 7.0743F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.1575F, -14.4304F, 12.0463F, 1.3588F, -1.4258F, -1.361F));
        trim_detail.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(62, 106).addBox(-7.0384F, -0.42F, -0.3F, 14.0769F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.1951F, -17.125F, -6.55F, 1.2354F, 0.6572F, 1.361F));
        trim_detail.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(92, 106).addBox(-7.0384F, -0.42F, -0.3F, 14.0769F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.1951F, -17.125F, -6.55F, 1.9062F, 0.6572F, 1.7806F));
        trim_detail.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(110, 104).addBox(-8.2661F, -0.42F, -0.3F, 16.5322F, 0.84F, 0.6F, SWEDU), PartPose.offsetAndRotation(9.9502F, -18.275F, 15.25F, -1.3244F, -1.01F, 1.361F));
        trim_detail.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(145, 104).addBox(-8.2661F, -0.42F, -0.3F, 16.5322F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-9.9502F, -18.275F, 15.25F, -1.8172F, -1.01F, 1.7806F));
        trim_detail.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-7.0384F, -0.24F, -0.5F, 14.0769F, 0.48F, 1.0F, NWEDU), PartPose.offsetAndRotation(9.5819F, -17.25F, -6.9F, 1.2354F, 0.6572F, 1.361F));
        trim_detail.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(31, 105).addBox(-7.0385F, -0.24F, -0.5F, 14.0769F, 0.48F, 1.0F, SWEDU), PartPose.offsetAndRotation(-9.5819F, -17.25F, -6.9F, 1.9062F, 0.6572F, 1.7806F));
        trim_detail.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(212, 102).addBox(-8.2661F, -0.24F, -0.5F, 16.5322F, 0.48F, 1.0F, SWEDU), PartPose.offsetAndRotation(9.337F, -18.4F, 15.6F, -1.3244F, -1.01F, 1.361F));
        trim_detail.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(74, 104).addBox(-8.2661F, -0.24F, -0.5F, 16.5322F, 0.48F, 1.0F, NWEDU), PartPose.offsetAndRotation(-9.337F, -18.4F, 15.6F, -1.8172F, -1.01F, 1.7806F));
        trim_detail.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(159, 118).addBox(-12.615F, -0.2F, -0.2F, 25.2298F, 0.4F, 0.4F, NSEDU), PartPose.offsetAndRotation(11.6997F, -13.4208F, 3.4F, 1.3607F, 1.5221F, 1.361F));
        trim_detail.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(159, 119).addBox(-12.6149F, -0.2F, -0.2F, 25.2298F, 0.4F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.6997F, -13.4208F, 3.4F, 1.7809F, 1.5221F, 1.7806F));
        trim_detail.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(33, 118).addBox(-1.0561F, -0.6225F, 0.0F, 2.1217F, 1.2473F, 0.0F, N), PartPose.offsetAndRotation(12.0265F, -6.7967F, -28.1591F, 0.007F, -0.7396F, -0.4229F));
        trim_detail.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(38, 118).addBox(-1.0656F, -0.6225F, 0.0F, 2.1217F, 1.2473F, 0.0F, N), PartPose.offsetAndRotation(-12.0265F, -6.7967F, -28.1591F, 0.007F, 0.7396F, 0.4229F));
        trim_detail.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(56, 121).addBox(-1.0585F, -0.425F, 0.0F, 2.1803F, 0.7908F, 0.0F, N), PartPose.offsetAndRotation(11.5489F, -7.675F, -28.1582F, -0.1542F, -0.7436F, -0.4179F));
        trim_detail.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(61, 121).addBox(-1.1219F, -0.425F, 0.0F, 2.1803F, 0.7908F, 0.0F, N), PartPose.offsetAndRotation(-11.5489F, -7.675F, -28.1582F, -0.1542F, 0.7436F, 0.4179F));
        trim_detail.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(5.2F, -5.4F, 30.0F, -1.5708F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(5.2F, -5.4F, 30.0F, -1.5708F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(5.2F, -5.4F, 30.0F, -1.5708F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(5.2F, -5.4F, 30.0F, -1.5708F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(5.2F, -5.4F, 30.0F, -1.5708F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(5.2F, -5.4F, 30.0F, -1.5708F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(5.2F, -5.4F, 30.0F, -1.5708F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(5.2F, -5.4F, 30.0F, -1.5708F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(3.0F, -5.4F, 30.0F, -1.5708F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(3.0F, -5.4F, 30.0F, -1.5708F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(3.0F, -5.4F, 30.0F, -1.5708F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(3.0F, -5.4F, 30.0F, -1.5708F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(3.0F, -5.4F, 30.0F, -1.5708F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(3.0F, -5.4F, 30.0F, -1.5708F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(3.0F, -5.4F, 30.0F, -1.5708F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(3.0F, -5.4F, 30.0F, -1.5708F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(-3.0F, -5.4F, 30.0F, -1.5708F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(-3.0F, -5.4F, 30.0F, -1.5708F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(-3.0F, -5.4F, 30.0F, -1.5708F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(-3.0F, -5.4F, 30.0F, -1.5708F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(-3.0F, -5.4F, 30.0F, -1.5708F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(-3.0F, -5.4F, 30.0F, -1.5708F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(-3.0F, -5.4F, 30.0F, -1.5708F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(-3.0F, -5.4F, 30.0F, -1.5708F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(-5.2F, -5.4F, 30.0F, -1.5708F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(-5.2F, -5.4F, 30.0F, -1.5708F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(-5.2F, -5.4F, 30.0F, -1.5708F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(-5.2F, -5.4F, 30.0F, -1.5708F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(-5.2F, -5.4F, 30.0F, -1.5708F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(-5.2F, -5.4F, 30.0F, -1.5708F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(-5.2F, -5.4F, 30.0F, -1.5708F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(67, 102).addBox(-0.3935F, -1.1F, -0.95F, 0.787F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(-5.2F, -5.4F, 30.0F, -1.5708F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(182, 106).addBox(0.0F, -0.15F, -0.6F, 13.0F, 0.3F, 1.2F, SDU)
            .texOffs(211, 106).addBox(-13.0F, -0.15F, -0.6F, 13.0F, 0.3F, 1.2F, SDU), PartPose.offsetAndRotation(0.0F, -19.35F, 27.2F, 0.4887F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(92, 16).addBox(-13.9F, -0.5F, -2.9F, 1.3F, 10.9F, 1.1F, NSWEU)
            .texOffs(97, 26).addBox(-13.9F, -11.4F, -2.9F, 1.3F, 10.9F, 1.1F, NSWED)
            .texOffs(102, 26).addBox(12.6F, -0.5F, -2.9F, 1.3F, 10.9F, 1.1F, NSWEU)
            .texOffs(107, 26).addBox(12.6F, -11.4F, -2.9F, 1.3F, 10.9F, 1.1F, NSWED)
            .texOffs(244, 46).addBox(-10.55F, -2.7F, -8.8F, 1.2F, 6.6F, 0.8F, NEDU)
            .texOffs(248, 46).addBox(9.35F, -2.7F, -8.8F, 1.2F, 6.6F, 0.8F, NWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(193, 114).addBox(-1.032F, -0.35F, -0.55F, 2.064F, 0.7F, 1.1F, NSEDU), PartPose.offsetAndRotation(-12.6F, -12.85F, -6.75F, 0.0121F, 0.0485F, 0.245F));
        trim_detail.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(68, 118).addBox(-1.05F, -0.55F, 0.7F, 2.1F, 1.1F, 0.12F, SWEDU), PartPose.offsetAndRotation(-14.6F, -13.5F, -6.8F, 0.0F, 0.1571F, 0.0F));
        trim_detail.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(200, 114).addBox(-1.032F, -0.35F, -0.55F, 2.064F, 0.7F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.6F, -12.85F, -6.75F, 3.1295F, 0.0485F, 2.8966F));
        trim_detail.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(78, 118).addBox(-1.05F, -0.55F, 0.7F, 2.1F, 1.1F, 0.12F, SWEDU), PartPose.offsetAndRotation(14.6F, -13.5F, -6.8F, 0.0F, -0.1571F, 0.0F));
        trim_detail.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(83, 118).addBox(-0.8123F, -2.5F, -0.28F, 1.6246F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -10.6F, -4.8F, 0.4174F, -0.131F, 0.2864F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim = root.getChild("trim");
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(83, 118).addBox(-0.8123F, -2.5F, -0.28F, 1.6246F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -10.6F, -4.8F, 0.2675F, -0.3489F, 0.8951F));
        trim_detail.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(83, 118).addBox(-0.8123F, -2.5F, -0.28F, 1.6246F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -10.6F, -4.8F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(83, 118).addBox(-0.8123F, -2.5F, -0.28F, 1.6246F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -10.6F, -4.8F, -0.2675F, -0.3489F, 2.2465F));
        trim_detail.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(83, 118).addBox(-0.8123F, -2.5F, -0.28F, 1.6246F, 0.45F, 0.56F, NSU), PartPose.offsetAndRotation(6.0F, -10.6F, -4.8F, -0.4174F, -0.131F, 2.8552F));
        trim_detail.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(83, 118).addBox(-0.8123F, -2.5F, -0.28F, 1.6246F, 0.45F, 0.56F, NSU), PartPose.offsetAndRotation(6.0F, -10.6F, -4.8F, -0.4174F, 0.131F, -2.8552F));
        trim_detail.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(83, 118).addBox(-0.8123F, -2.5F, -0.28F, 1.6246F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -10.6F, -4.8F, -0.2675F, 0.3489F, -2.2465F));
        trim_detail.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(83, 118).addBox(-0.8123F, -2.5F, -0.28F, 1.6246F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -10.6F, -4.8F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(83, 118).addBox(-0.8123F, -2.5F, -0.28F, 1.6246F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -10.6F, -4.8F, 0.2675F, 0.3489F, -0.8951F));
        trim_detail.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(83, 118).addBox(-0.8123F, -2.5F, -0.28F, 1.6246F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -10.6F, -4.8F, 0.4174F, 0.131F, -0.2864F));
        trim_detail.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(70, 102).addBox(5.65F, -12.8F, -4.92F, 0.7F, 1.8F, 0.24F, NSWE), PartPose.offsetAndRotation(-4.6F, -18.0664F, -2.9854F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(70, 102).addBox(5.65F, -12.8F, -4.92F, 0.7F, 1.8F, 0.24F, NSE), PartPose.offsetAndRotation(16.6F, -7.1907F, 2.086F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(70, 102).addBox(5.65F, -12.8F, -4.92F, 0.7F, 1.8F, 0.24F, NSWE), PartPose.offsetAndRotation(12.0F, -22.2354F, -4.9295F, -0.4363F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(0, 113).addBox(-8.8F, -11.1F, -6.5F, 3.7F, 1.0F, 1.0F, NSDU), PartPose.offsetAndRotation(0.0F, -3.0217F, 4.03F, 1.5708F, -1.1345F, -1.5708F));
        trim_detail.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(86, 121).addBox(6.4F, -10.75F, -6.4F, 2.0F, 0.25F, 0.3F, NSED)
            .texOffs(91, 121).addBox(3.6F, -10.75F, -6.4F, 2.0F, 0.25F, 0.3F, SWD), PartPose.offsetAndRotation(0.0F, -3.0217F, 4.03F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(142, 118).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(7.6F, -4.4F, -9.25F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(145, 118).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(6.0F, -4.4F, -9.25F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(148, 118).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(4.4F, -4.4F, -9.25F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(72, 102).addBox(-0.2F, -0.8F, -0.2F, 0.4F, 1.6F, 0.4F, NSWE), PartPose.offsetAndRotation(0.0F, -7.2F, -2.6F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(88, 118).addBox(-0.55F, -0.5F, -0.5F, 1.1F, 1.0F, 1.0F, NSWED), PartPose.offsetAndRotation(0.0F, -8.3F, -2.7F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(0, 111).addBox(3.7F, -15.2F, 5.5F, 4.6F, 0.7F, 1.1F, NSWED)
            .texOffs(151, 118).addBox(6.9F, -16.5F, 5.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(153, 118).addBox(4.7F, -16.5F, 5.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(142, 46).addBox(9.0F, -15.0F, 6.7F, 0.8F, 8.0F, 0.15F, CubeDeformation.NONE)
            .texOffs(12, 111).addBox(-8.3F, -15.2F, 5.5F, 4.6F, 0.7F, 1.1F, NSWED)
            .texOffs(155, 118).addBox(-5.1F, -16.5F, 5.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(157, 118).addBox(-7.3F, -16.5F, 5.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(242, 46).addBox(-9.8F, -15.0F, 6.7F, 0.8F, 8.0F, 0.15F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -1.7691F, -0.9881F, -0.2793F, 0.0F, 0.0F));
        PartDefinition hood_trim = trim.addOrReplaceChild("hood_trim", CubeListBuilder.create(), PartPose.offset(0.0F, -12.1898F, -9.8828F));
        hood_trim.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(244, 54).addBox(-2.2F, -2.9F, -0.15F, 4.4F, 5.8F, 0.3F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.4F, 1.9398F, -8.0172F, -1.4137F, 0.0F, 0.0F));
        hood_trim.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(116, 55).addBox(-2.2F, -2.9F, -0.15F, 4.4F, 5.8F, 0.3F, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.4F, 1.9398F, -8.0172F, -1.4137F, 0.0F, 0.0F));
        PartDefinition axle_front = trim.addOrReplaceChild("axle_front", CubeListBuilder.create()
            .texOffs(88, 62).addBox(-1.6F, -6.5F, -18.5F, 3.2F, 3.0F, 3.0F, NSWEU)
            .texOffs(186, 114).addBox(6.7F, -6.0F, -17.8F, 1.6F, 0.4F, 1.6F, NSWEU)
            .texOffs(186, 114).addBox(-8.3F, -6.0F, -17.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_front.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(186, 114).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(7.5F, -6.7F, -17.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(186, 114).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(7.5F, -7.6F, -17.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(186, 114).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(7.5F, -8.5F, -17.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(186, 114).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.5F, -6.7F, -17.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(186, 114).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.5F, -7.6F, -17.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(186, 114).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.5F, -8.5F, -17.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(118, 96).addBox(-9.0F, -5.6F, -17.6F, 18.0F, 1.2F, 1.2F, CubeDeformation.NONE), PartPose.ZERO);
        PartDefinition axle_rear = trim.addOrReplaceChild("axle_rear", CubeListBuilder.create()
            .texOffs(101, 62).addBox(-1.6F, -6.5F, 16.5F, 3.2F, 3.0F, 3.0F, NSWEU)
            .texOffs(186, 114).addBox(6.7F, -6.0F, 17.2F, 1.6F, 0.4F, 1.6F, NSWEU)
            .texOffs(186, 114).addBox(-8.3F, -6.0F, 17.2F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_rear.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(186, 114).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(7.5F, -6.7F, 18.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(186, 114).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(7.5F, -7.6F, 18.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(186, 114).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(7.5F, -8.5F, 18.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(186, 114).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.5F, -6.7F, 18.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(186, 114).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.5F, -7.6F, 18.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(186, 114).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.5F, -8.5F, 18.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(157, 96).addBox(-9.0F, -5.6F, 17.4F, 18.0F, 1.2F, 1.2F, NSWEU), PartPose.ZERO);
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(55, 102).addBox(1.45F, -0.66F, -0.66F, 0.48F, 1.32F, 1.32F, NSEDU)
            .texOffs(136, 121).addBox(1.6F, -1.1411F, 0.5183F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(136, 121).addBox(1.6F, 0.1871F, 0.9499F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(136, 121).addBox(1.6F, 1.008F, -0.18F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(136, 121).addBox(1.6F, 0.1871F, -1.3099F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(136, 121).addBox(1.6F, -1.1411F, -0.8783F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offset(12.0F, 19.0F, -17.0F));
        wheel_fl.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(145, 37).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(165, 37).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.445F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.445F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.445F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.445F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.445F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.445F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.445F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.445F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.445F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.445F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.445F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.445F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(75, 55).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(1.65F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(89, 55).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(1.3F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(103, 55).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(0.55F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(139, 118).addBox(-0.38F, -0.462F, -0.462F, 0.4F, 0.924F, 0.924F, NSEDU), PartPose.offsetAndRotation(1.93F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-12.0F, 19.0F, -17.0F));
        wheel_fr.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(145, 37).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(165, 37).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.445F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.445F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.445F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.445F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.445F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.445F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.445F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.445F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.445F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.445F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.445F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.445F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(75, 55).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-1.65F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(89, 55).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-1.3F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(103, 55).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(-0.55F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(55, 102).addBox(1.45F, -0.66F, -0.66F, 0.48F, 1.32F, 1.32F, NSEDU)
            .texOffs(136, 121).addBox(1.6F, -1.1411F, 0.5183F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(136, 121).addBox(1.6F, 0.1871F, 0.9499F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(136, 121).addBox(1.6F, 1.008F, -0.18F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(136, 121).addBox(1.6F, 0.1871F, -1.3099F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(136, 121).addBox(1.6F, -1.1411F, -0.8783F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(139, 118).addBox(-0.38F, -0.462F, -0.462F, 0.4F, 0.924F, 0.924F, NSEDU), PartPose.offsetAndRotation(-1.93F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(55, 102).addBox(1.45F, -0.66F, -0.66F, 0.48F, 1.32F, 1.32F, NSEDU)
            .texOffs(136, 121).addBox(1.6F, -1.1411F, 0.5183F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(136, 121).addBox(1.6F, 0.1871F, 0.9499F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(136, 121).addBox(1.6F, 1.008F, -0.18F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(136, 121).addBox(1.6F, 0.1871F, -1.3099F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(136, 121).addBox(1.6F, -1.1411F, -0.8783F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offset(12.0F, 19.0F, 18.0F));
        wheel_rl.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(145, 37).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(165, 37).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.445F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.445F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.445F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.445F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.445F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.445F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.445F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.445F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.445F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.445F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.445F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.445F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(75, 55).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(1.65F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(89, 55).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(1.3F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(103, 55).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(0.55F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(139, 118).addBox(-0.38F, -0.462F, -0.462F, 0.4F, 0.924F, 0.924F, NSEDU), PartPose.offsetAndRotation(1.93F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-12.0F, 19.0F, 18.0F));
        wheel_rr.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r485", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r486", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r487", CubeListBuilder.create()
            .texOffs(105, 73).addBox(-0.9946F, -1.9F, -5.0F, 1.9891F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r488", CubeListBuilder.create()
            .texOffs(145, 37).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r489", CubeListBuilder.create()
            .texOffs(165, 37).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r490", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.445F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r491", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.445F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r492", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.445F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r493", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.445F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r494", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.445F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r495", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.445F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r496", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.445F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r497", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.445F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r498", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.445F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r499", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.445F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r500", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.445F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r501", CubeListBuilder.create()
            .texOffs(25, 102).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.445F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r502", CubeListBuilder.create()
            .texOffs(75, 55).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-1.65F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r503", CubeListBuilder.create()
            .texOffs(89, 55).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-1.3F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r504", CubeListBuilder.create()
            .texOffs(103, 55).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(-0.55F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r505", CubeListBuilder.create()
            .texOffs(55, 102).addBox(1.45F, -0.66F, -0.66F, 0.48F, 1.32F, 1.32F, NSEDU)
            .texOffs(136, 121).addBox(1.6F, -1.1411F, 0.5183F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(136, 121).addBox(1.6F, 0.1871F, 0.9499F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(136, 121).addBox(1.6F, 1.008F, -0.18F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(136, 121).addBox(1.6F, 0.1871F, -1.3099F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(136, 121).addBox(1.6F, -1.1411F, -0.8783F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r506", CubeListBuilder.create()
            .texOffs(139, 118).addBox(-0.38F, -0.462F, -0.462F, 0.4F, 0.924F, 0.924F, NSEDU), PartPose.offsetAndRotation(-1.93F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(230, 99).addBox(-11.3F, -11.6F, 29.1F, 3.7F, 1.7F, 0.6F, CubeDeformation.NONE)
            .texOffs(239, 99).addBox(7.6F, -11.6F, 29.1F, 3.7F, 1.7F, 0.6F, CubeDeformation.NONE)
            .texOffs(198, 99).addBox(3.4F, -12.7F, -7.45F, 5.2F, 2.4F, 0.4F, SWEU)
            .texOffs(112, 89).addBox(-2.3F, -12.3F, -7.8F, 4.6F, 2.9F, 0.5F, NSWED), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("r507", CubeListBuilder.create()
            .texOffs(92, 114).addBox(-1.8046F, -0.6714F, 0.0F, 3.6713F, 1.5175F, 0.0F, N), PartPose.offsetAndRotation(12.7889F, -8.1316F, -26.0573F, 0.9181F, -1.0798F, -1.5059F));
        lights.addOrReplaceChild("r508", CubeListBuilder.create()
            .texOffs(100, 114).addBox(-1.8667F, -0.6714F, 0.0F, 3.6713F, 1.5175F, 0.0F, N), PartPose.offsetAndRotation(-12.7889F, -8.1316F, -26.0573F, 0.9181F, 1.0798F, 1.5059F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(121, 102).addBox(-11.4F, -11.2F, 29.2F, 22.8F, 0.6F, 0.55F, CubeDeformation.NONE)
            .texOffs(131, 118).addBox(-15.9F, -13.5F, -7.45F, 0.7F, 0.6F, 1.1F, NWDU)
            .texOffs(135, 118).addBox(15.2F, -13.5F, -7.45F, 0.7F, 0.6F, 1.1F, NWEDU), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r509", CubeListBuilder.create()
            .texOffs(96, 121).addBox(-0.8992F, -0.4558F, 0.0F, 1.8046F, 0.9437F, 0.0F, N), PartPose.offsetAndRotation(12.1707F, -7.0238F, -28.1474F, 0.0063F, -0.7421F, -0.4637F));
        lights_detail.addOrReplaceChild("r510", CubeListBuilder.create()
            .texOffs(100, 121).addBox(-0.9054F, -0.4558F, 0.0F, 1.8046F, 0.9437F, 0.0F, N), PartPose.offsetAndRotation(-12.1707F, -7.0238F, -28.1474F, 0.0063F, 0.7421F, 0.4637F));
        lights_detail.addOrReplaceChild("r511", CubeListBuilder.create()
            .texOffs(104, 121).addBox(-0.9357F, -0.1755F, 0.0F, 1.8719F, 0.3357F, 0.0F, N), PartPose.offsetAndRotation(11.8383F, -7.5864F, -28.1469F, -0.1884F, -0.726F, -0.4639F));
        lights_detail.addOrReplaceChild("r512", CubeListBuilder.create()
            .texOffs(108, 121).addBox(-0.9362F, -0.1755F, 0.0F, 1.8719F, 0.3357F, 0.0F, N), PartPose.offsetAndRotation(-11.8383F, -7.5864F, -28.1469F, -0.1884F, 0.726F, 0.4639F));
        lights_detail.addOrReplaceChild("r513", CubeListBuilder.create()
            .texOffs(112, 121).addBox(-0.8938F, -0.3033F, 0.0F, 1.8134F, 0.5408F, 0.0F, N), PartPose.offsetAndRotation(11.572F, -7.9889F, -28.1738F, -0.0516F, -0.7598F, -0.4539F));
        lights_detail.addOrReplaceChild("r514", CubeListBuilder.create()
            .texOffs(116, 121).addBox(-0.9196F, -0.3033F, 0.0F, 1.8134F, 0.5408F, 0.0F, N), PartPose.offsetAndRotation(-11.572F, -7.9889F, -28.1738F, -0.0516F, 0.7598F, 0.4539F));
        lights_detail.addOrReplaceChild("r515", CubeListBuilder.create()
            .texOffs(28, 121).addBox(-2.5591F, -0.2681F, 0.0F, 5.137F, 0.5486F, 0.0F, N), PartPose.offsetAndRotation(12.274F, -9.4644F, -25.2774F, 0.7867F, -1.0963F, -1.4762F));
        lights_detail.addOrReplaceChild("r516", CubeListBuilder.create()
            .texOffs(39, 121).addBox(-2.5779F, -0.2681F, 0.0F, 5.137F, 0.5486F, 0.0F, N), PartPose.offsetAndRotation(-12.274F, -9.4644F, -25.2774F, 0.7867F, 1.0963F, 1.4762F));
        lights_detail.addOrReplaceChild("r517", CubeListBuilder.create()
            .texOffs(66, 121).addBox(-1.0056F, -0.4699F, 0.0F, 2.01F, 0.9332F, 0.0F, N), PartPose.offsetAndRotation(13.2391F, -8.8812F, -23.8017F, 0.9213F, -1.1295F, -1.3634F));
        lights_detail.addOrReplaceChild("r518", CubeListBuilder.create()
            .texOffs(76, 121).addBox(-1.0044F, -0.4699F, 0.0F, 2.01F, 0.9332F, 0.0F, N), PartPose.offsetAndRotation(-13.2391F, -8.8812F, -23.8017F, 0.9213F, 1.1295F, 1.3634F));
        lights_detail.addOrReplaceChild("r519", CubeListBuilder.create()
            .texOffs(120, 121).addBox(-0.8797F, -0.1959F, 0.0F, 1.7591F, 0.389F, 0.0F, N), PartPose.offsetAndRotation(12.8656F, -9.537F, -23.8218F, 0.5741F, -1.1291F, -1.3918F));
        lights_detail.addOrReplaceChild("r520", CubeListBuilder.create()
            .texOffs(128, 121).addBox(-0.8795F, -0.1959F, 0.0F, 1.7591F, 0.389F, 0.0F, N), PartPose.offsetAndRotation(-12.8656F, -9.537F, -23.8218F, 0.5741F, 1.1291F, 1.3918F));
        lights_detail.addOrReplaceChild("r521", CubeListBuilder.create()
            .texOffs(53, 118).addBox(-1.0402F, -0.7085F, 0.0F, 2.1782F, 1.4198F, 0.0F, N), PartPose.offsetAndRotation(13.2738F, -11.0728F, 27.7273F, 1.7233F, -0.0015F, -1.6611F));
        lights_detail.addOrReplaceChild("r522", CubeListBuilder.create()
            .texOffs(58, 118).addBox(-1.138F, -0.7085F, 0.0F, 2.1782F, 1.4198F, 0.0F, N), PartPose.offsetAndRotation(-13.2738F, -11.0728F, 27.7273F, 1.7233F, 0.0015F, 1.6611F));
        lights_detail.addOrReplaceChild("r523", CubeListBuilder.create()
            .texOffs(123, 118).addBox(-0.8945F, -0.6512F, 0.0F, 1.8434F, 1.3063F, 0.0F, N), PartPose.offsetAndRotation(12.6027F, -10.8408F, 28.9421F, 2.4803F, 0.0013F, -1.6506F));
        lights_detail.addOrReplaceChild("r524", CubeListBuilder.create()
            .texOffs(127, 118).addBox(-0.9489F, -0.6512F, 0.0F, 1.8434F, 1.3063F, 0.0F, N), PartPose.offsetAndRotation(-12.6027F, -10.8408F, 28.9421F, 2.4803F, -0.0013F, 1.6506F));
    }

    private static void signalL(PartDefinition root) {
        PartDefinition signal_l = root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(246, 116).addBox(7.67F, -10.63F, 29.07F, 1.86F, 0.76F, 0.86F, CubeDeformation.NONE)
            .texOffs(35, 102).addBox(15.07F, -13.63F, -7.58F, 0.96F, 0.86F, 1.36F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        signal_l.addOrReplaceChild("r525", CubeListBuilder.create()
            .texOffs(71, 121).addBox(-1.0056F, -0.4699F, 0.0F, 2.01F, 0.9332F, 0.0F, N), PartPose.offsetAndRotation(13.3283F, -8.9183F, -23.8275F, 0.9213F, -1.1295F, -1.3634F));
        signal_l.addOrReplaceChild("r526", CubeListBuilder.create()
            .texOffs(124, 121).addBox(-0.8797F, -0.1959F, 0.0F, 1.7591F, 0.389F, 0.0F, N), PartPose.offsetAndRotation(12.9326F, -9.602F, -23.8577F, 0.5741F, -1.1291F, -1.3918F));
    }

    private static void signalR(PartDefinition root) {
        PartDefinition signal_r = root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(240, 116).addBox(-9.53F, -10.63F, 29.07F, 1.86F, 0.76F, 0.86F, CubeDeformation.NONE)
            .texOffs(30, 102).addBox(-16.03F, -13.63F, -7.58F, 0.96F, 0.86F, 1.36F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        signal_r.addOrReplaceChild("r527", CubeListBuilder.create()
            .texOffs(81, 121).addBox(-1.0044F, -0.4699F, 0.0F, 2.01F, 0.9332F, 0.0F, N), PartPose.offsetAndRotation(-13.3283F, -8.9183F, -23.8275F, 0.9213F, 1.1295F, 1.3634F));
        signal_r.addOrReplaceChild("r528", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-0.8794F, -0.1959F, 0.0F, 1.7591F, 0.389F, 0.0F, N), PartPose.offsetAndRotation(-12.9326F, -9.602F, -23.8577F, 0.5741F, 1.1291F, 1.3918F));
    }
}
