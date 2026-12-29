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
 * Minivan: the same model as {@code blockbench/minivan.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/minivan.png}, by {@code tools/models/build.py minivan}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class MinivanModel {
    private static final Set<Direction> ED = EnumSet.of(Direction.EAST, Direction.DOWN);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> NDU = EnumSet.of(Direction.NORTH, Direction.DOWN, Direction.UP);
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
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWED = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWEU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> NWU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SE = EnumSet.of(Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> SWD = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> SWE = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> SWED = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> WD = EnumSet.of(Direction.WEST, Direction.DOWN);
    private static final Set<Direction> WDU = EnumSet.of(Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> WED = EnumSet.of(Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> WEDU = EnumSet.of(Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> WEU = EnumSet.of(Direction.WEST, Direction.EAST, Direction.UP);

    private MinivanModel() {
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
            .texOffs(52, 146).addBox(-11.3F, -8.0F, -33.4F, 22.6F, 3.2F, 0.0F, N)
            .texOffs(136, 154).addBox(-11.3F, -11.0F, -33.4F, 22.6F, 3.0F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(120, 184).addBox(-1.7502F, -0.8867F, 0.0F, 3.6217F, 1.7243F, 0.0F, N), PartPose.offsetAndRotation(-11.325F, -4.05F, -32.5F, 0.3651F, 0.6804F, -0.0648F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(128, 184).addBox(-1.8715F, -0.8867F, 0.0F, 3.6217F, 1.7243F, 0.0F, N), PartPose.offsetAndRotation(11.325F, -4.05F, -32.5F, 0.3651F, -0.6804F, 0.0648F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(154, 163).addBox(-2.3107F, -1.4117F, 0.0F, 4.2295F, 2.7571F, 0.0F, N), PartPose.offsetAndRotation(-12.075F, -6.6F, -32.5F, 0.7366F, -0.0123F, 1.46F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(163, 163).addBox(-1.9188F, -1.4117F, 0.0F, 4.2295F, 2.7571F, 0.0F, N), PartPose.offsetAndRotation(12.075F, -6.6F, -32.5F, 0.7366F, 0.0123F, -1.46F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(172, 163).addBox(-2.0021F, -1.3697F, 0.0F, 4.4072F, 2.7452F, 0.0F, N), PartPose.offsetAndRotation(-12.125F, -10.1F, -32.5F, -0.7175F, 0.0011F, -1.4669F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(181, 163).addBox(-2.4051F, -1.3697F, 0.0F, 4.4072F, 2.7452F, 0.0F, N), PartPose.offsetAndRotation(12.125F, -10.1F, -32.5F, -0.7175F, -0.0011F, 1.4669F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(246, 182).addBox(-2.4091F, -0.9299F, 0.0F, 4.8317F, 1.8265F, 0.0F, N), PartPose.offsetAndRotation(-12.8625F, -4.0F, -29.3F, 0.5044F, 1.39F, 0.0354F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(11, 183).addBox(-2.4226F, -0.9299F, 0.0F, 4.8317F, 1.8265F, 0.0F, N), PartPose.offsetAndRotation(12.8625F, -4.0F, -29.3F, 0.5044F, -1.39F, -0.0354F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(172, 145).addBox(-2.635F, -2.1356F, 0.0F, 5.2431F, 4.5638F, 0.0F, N), PartPose.offsetAndRotation(-13.4375F, -6.95F, -29.3F, 0.7718F, 1.3742F, 0.7061F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(183, 145).addBox(-2.6081F, -2.1356F, 0.0F, 5.2431F, 4.5638F, 0.0F, N), PartPose.offsetAndRotation(13.4375F, -6.95F, -29.3F, 0.7718F, -1.3742F, -0.7061F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(76, 141).addBox(-2.8863F, -2.0F, 0.0F, 5.6947F, 4.2863F, 0.0F, N), PartPose.offsetAndRotation(-13.4125F, -11.15F, -29.3F, 0.9966F, 1.2884F, 1.1061F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(88, 141).addBox(-2.8084F, -2.0F, 0.0F, 5.6947F, 4.2863F, 0.0F, N), PartPose.offsetAndRotation(13.4125F, -11.15F, -29.3F, 0.9966F, -1.2884F, -1.1061F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(100, 141).addBox(-2.5091F, -2.351F, 0.0F, 5.6108F, 4.7031F, 0.0F, N), PartPose.offsetAndRotation(-13.775F, -11.9F, -24.65F, -1.5407F, -0.0002F, -1.5009F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(112, 141).addBox(-3.1017F, -2.351F, 0.0F, 5.6108F, 4.7031F, 0.0F, N), PartPose.offsetAndRotation(13.775F, -11.9F, -24.65F, -1.5407F, 0.0002F, 1.5009F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(196, 178).addBox(-5.55F, -0.8835F, 0.0F, 11.1F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(-13.375F, -3.8F, -16.65F, 0.4383F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(219, 178).addBox(-5.55F, -0.8835F, 0.0F, 11.1F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(13.375F, -3.8F, -16.65F, 0.4383F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(189, 140).addBox(-5.55F, -2.4033F, 0.0F, 11.1F, 4.8065F, 0.0F, N), PartPose.offsetAndRotation(-13.875F, -7.0F, -16.65F, 0.052F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(212, 140).addBox(-5.55F, -2.4033F, 0.0F, 11.1F, 4.8065F, 0.0F, N), PartPose.offsetAndRotation(13.875F, -7.0F, -16.65F, 0.052F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(25, 117).addBox(-5.604F, -2.9547F, 0.0F, 11.2063F, 6.0092F, 0.0F, N), PartPose.offsetAndRotation(-13.825F, -12.35F, -16.65F, 1.5411F, 1.5528F, 1.6004F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(48, 117).addBox(-5.6022F, -2.9547F, 0.0F, 11.2063F, 6.0092F, 0.0F, N), PartPose.offsetAndRotation(13.825F, -12.35F, -16.65F, 1.5411F, -1.5528F, -1.6004F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(46, 179).addBox(-5.55F, -0.8835F, 0.0F, 11.1F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(-13.375F, -3.8F, -5.55F, 0.4383F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(69, 180).addBox(-5.55F, -0.8835F, 0.0F, 11.1F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(13.375F, -3.8F, -5.55F, 0.4383F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(0, 141).addBox(-5.55F, -2.4033F, 0.0F, 11.1F, 4.8065F, 0.0F, N), PartPose.offsetAndRotation(-13.875F, -7.0F, -5.55F, 0.052F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(23, 141).addBox(-5.55F, -2.4033F, 0.0F, 11.1F, 4.8065F, 0.0F, N), PartPose.offsetAndRotation(13.875F, -7.0F, -5.55F, 0.052F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(71, 117).addBox(-5.6058F, -3.0545F, 0.0F, 11.2099F, 6.2089F, 0.0F, N), PartPose.offsetAndRotation(-13.825F, -12.45F, -5.55F, 1.5421F, 1.5528F, 1.5994F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(94, 117).addBox(-5.604F, -3.0545F, 0.0F, 11.2099F, 6.2089F, 0.0F, N), PartPose.offsetAndRotation(13.825F, -12.45F, -5.55F, 1.5421F, -1.5528F, -1.5994F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(100, 178).addBox(-6.0F, -0.8835F, 0.0F, 12.0F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(-13.375F, -3.8F, 6.0F, 0.4383F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(124, 178).addBox(-6.0F, -0.8835F, 0.0F, 12.0F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(13.375F, -3.8F, 6.0F, 0.4383F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(139, 140).addBox(-6.0204F, -2.4281F, 0.0F, 12.0404F, 4.9062F, 0.0F, N), PartPose.offsetAndRotation(-13.875F, -7.025F, 6.0F, 1.5966F, 1.5625F, 1.5451F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(164, 140).addBox(-6.02F, -2.4281F, 0.0F, 12.0404F, 4.9062F, 0.0F, N), PartPose.offsetAndRotation(13.875F, -7.025F, 6.0F, 1.5966F, -1.5625F, -1.5451F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(181, 116).addBox(-6.0806F, -3.1539F, 0.0F, 12.1587F, 6.4076F, 0.0F, N), PartPose.offsetAndRotation(-13.825F, -12.6F, 6.0F, 1.5338F, 1.5458F, 1.5893F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(206, 116).addBox(-6.0781F, -3.1539F, 0.0F, 12.1587F, 6.4076F, 0.0F, N), PartPose.offsetAndRotation(13.825F, -12.6F, 6.0F, 1.5338F, -1.5458F, -1.5893F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(148, 178).addBox(-6.0F, -0.8835F, 0.0F, 12.0F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(-13.375F, -3.8F, 18.0F, 0.4383F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(172, 178).addBox(-6.0F, -0.8835F, 0.0F, 12.0F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(13.375F, -3.8F, 18.0F, 0.4383F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(51, 130).addBox(-6.0208F, -2.4781F, 0.0F, 12.0412F, 5.0061F, 0.0F, N), PartPose.offsetAndRotation(-13.875F, -7.075F, 18.0F, 1.596F, 1.5625F, 1.5456F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(76, 130).addBox(-6.0204F, -2.4781F, 0.0F, 12.0412F, 5.0061F, 0.0F, N), PartPose.offsetAndRotation(13.875F, -7.075F, 18.0F, 1.596F, -1.5625F, -1.5456F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(231, 116).addBox(-6.0831F, -3.2537F, 0.0F, 12.1637F, 6.6072F, 0.0F, N), PartPose.offsetAndRotation(-13.825F, -12.8F, 18.0F, 1.5349F, 1.5458F, 1.5887F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(0, 117).addBox(-6.0806F, -3.2537F, 0.0F, 12.1637F, 6.6072F, 0.0F, N), PartPose.offsetAndRotation(13.825F, -12.8F, 18.0F, 1.5349F, -1.5458F, -1.5887F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(38, 181).addBox(-3.2661F, -0.8834F, 0.0F, 6.5323F, 1.7669F, 0.0F, N), PartPose.offsetAndRotation(-13.275F, -3.9F, 27.25F, 2.7948F, 1.5273F, 2.3562F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(52, 181).addBox(-3.2661F, -0.8834F, 0.0F, 6.5323F, 1.7669F, 0.0F, N), PartPose.offsetAndRotation(13.275F, -3.9F, 27.25F, 2.7948F, -1.5273F, -2.3562F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(108, 124).addBox(-3.3261F, -2.5021F, 0.0F, 6.6522F, 5.0041F, 0.0F, N), PartPose.offsetAndRotation(-13.775F, -7.2F, 27.25F, 2.4066F, 1.5273F, 2.3562F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(101, 130).addBox(-3.3261F, -2.5021F, 0.0F, 6.6522F, 5.0041F, 0.0F, N), PartPose.offsetAndRotation(13.775F, -7.2F, 27.25F, 2.4066F, -1.5273F, -2.3562F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(193, 123).addBox(-3.4687F, -3.3479F, 0.0F, 6.9313F, 6.7955F, 0.0F, N), PartPose.offsetAndRotation(-13.725F, -13.05F, 27.25F, 1.9938F, 1.5018F, 2.0451F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(207, 123).addBox(-3.4626F, -3.3479F, 0.0F, 6.9313F, 6.7955F, 0.0F, N), PartPose.offsetAndRotation(13.725F, -13.05F, 27.25F, 1.9938F, -1.5018F, -2.0451F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(224, 186).addBox(-1.4376F, -0.9145F, 0.0F, 2.8493F, 1.9082F, 0.0F, N), PartPose.offsetAndRotation(-12.9625F, -4.25F, 31.75F, 2.592F, 1.2994F, 2.1721F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(230, 186).addBox(-1.4117F, -0.9145F, 0.0F, 2.8493F, 1.9082F, 0.0F, N), PartPose.offsetAndRotation(12.9625F, -4.25F, 31.75F, 2.592F, -1.2994F, -2.1721F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(90, 161).addBox(-2.6932F, -1.2789F, 0.0F, 5.1918F, 2.5444F, 0.0F, N), PartPose.offsetAndRotation(-13.4875F, -7.5F, 31.75F, -1.7299F, -0.0028F, -1.638F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(101, 161).addBox(-2.4986F, -1.2789F, 0.0F, 5.1918F, 2.5444F, 0.0F, N), PartPose.offsetAndRotation(13.4875F, -7.5F, 31.75F, -1.7299F, 0.0028F, 1.638F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(50, 161).addBox(-3.4485F, -1.2553F, 0.0F, 6.8087F, 2.516F, 0.0F, N), PartPose.offsetAndRotation(-13.5125F, -13.15F, 31.75F, 1.6622F, 0.0008F, 1.6132F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(64, 161).addBox(-3.3602F, -1.2553F, 0.0F, 6.8087F, 2.516F, 0.0F, N), PartPose.offsetAndRotation(13.5125F, -13.15F, 31.75F, 1.6622F, -0.0008F, -1.6132F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(236, 186).addBox(-1.334F, -0.8171F, 0.0F, 2.6474F, 1.5418F, 0.0F, N), PartPose.offsetAndRotation(-12.9625F, -17.0F, 31.75F, -2.0762F, 1.4601F, -1.4713F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(242, 186).addBox(-1.3134F, -0.8171F, 0.0F, 2.6474F, 1.5418F, 0.0F, N), PartPose.offsetAndRotation(12.9625F, -17.0F, 31.75F, -2.0762F, -1.4601F, 1.4713F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(78, 188).addBox(-0.9241F, -0.8179F, 0.0F, 1.9311F, 1.6122F, 0.0F, N), PartPose.offsetAndRotation(-12.25F, -4.65F, 33.6F, -2.2844F, -0.0098F, -1.953F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(82, 188).addBox(-1.007F, -0.8179F, 0.0F, 1.9311F, 1.6122F, 0.0F, N), PartPose.offsetAndRotation(12.25F, -4.65F, 33.6F, -2.2844F, 0.0098F, 1.953F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(61, 184).addBox(-2.3172F, -0.8033F, 0.0F, 4.6171F, 1.5701F, 0.0F, N), PartPose.offsetAndRotation(-12.825F, -7.75F, 33.6F, -2.2431F, -0.0063F, -1.6654F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(71, 184).addBox(-2.2999F, -0.8033F, 0.0F, 4.6171F, 1.5701F, 0.0F, N), PartPose.offsetAndRotation(12.825F, -7.75F, 33.6F, -2.2431F, 0.0063F, 1.6654F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(94, 182).addBox(-3.1871F, -0.7518F, 0.0F, 6.2032F, 1.5075F, 0.0F, N), PartPose.offsetAndRotation(-12.95F, -13.0F, 33.6F, 2.2176F, -0.0005F, 1.6037F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(107, 182).addBox(-3.0162F, -0.7518F, 0.0F, 6.2032F, 1.5075F, 0.0F, N), PartPose.offsetAndRotation(12.95F, -13.0F, 33.6F, 2.2176F, 0.0005F, -1.6037F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(86, 188).addBox(-0.916F, -0.7884F, 0.0F, 1.7461F, 1.5521F, 0.0F, N), PartPose.offsetAndRotation(-12.5F, -16.75F, 33.6F, 2.2366F, -0.0118F, 1.9982F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(90, 188).addBox(-0.8301F, -0.7884F, 0.0F, 1.7461F, 1.5521F, 0.0F, N), PartPose.offsetAndRotation(12.5F, -16.75F, 33.6F, 2.2366F, 0.0118F, -1.9982F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(129, 116).addBox(-6.4079F, -3.2562F, 0.0F, 12.7158F, 6.5123F, 0.0F, N), PartPose.offsetAndRotation(-6.3F, -17.575F, 27.25F, -1.5098F, 0.0F, -0.0278F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(155, 116).addBox(-6.3079F, -3.2562F, 0.0F, 12.7158F, 6.5123F, 0.0F, N), PartPose.offsetAndRotation(6.3F, -17.575F, 27.25F, -1.5098F, 0.0F, 0.0278F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(226, 157).addBox(-6.3278F, -1.2501F, 0.0F, 12.6063F, 2.5004F, 0.0F, N), PartPose.offsetAndRotation(-6.275F, -17.7875F, 31.75F, -1.5602F, 0.0F, -0.0299F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(222, 160).addBox(-6.2786F, -1.2501F, 0.0F, 12.6063F, 2.5004F, 0.0F, N), PartPose.offsetAndRotation(6.275F, -17.7875F, 31.75F, -1.5602F, 0.0F, 0.0299F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(193, 135).addBox(-12.6F, -2.2F, 0.0F, 25.2F, 4.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -7.8F, 34.2F, -3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(57, 124).addBox(-12.6F, -2.9F, 0.0F, 25.2F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -12.9F, 34.2F, -3.1416F, 0.0F, -3.1416F));
        body.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(0, 167).addBox(-12.4F, -0.8F, 0.0F, 24.8F, 1.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -16.6F, 34.2F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(139, 88).addBox(-9.816F, -2.1478F, 0.0F, 21.0612F, 9.7873F, 0.0F, N), PartPose.offsetAndRotation(12.4092F, -22.3991F, -17.648F, 1.5708F, -0.5767F, -1.6854F));
        body.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(139, 98).addBox(-11.2452F, -2.1478F, 0.0F, 21.0612F, 9.7873F, 0.0F, N), PartPose.offsetAndRotation(-12.4092F, -22.3991F, -17.648F, 1.5708F, 0.5767F, 1.6854F));
        body.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(49, 64).addBox(-8.6583F, -5.64F, 0.0F, 17.5193F, 11.28F, 0.0F, N), PartPose.offsetAndRotation(12.202F, -24.1986F, -7.48F, -1.5708F, 0.0F, 1.4561F));
        body.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(85, 64).addBox(-8.6583F, -5.64F, 0.0F, 17.5193F, 11.28F, 0.0F, N), PartPose.offsetAndRotation(-12.202F, -24.1986F, -7.48F, 1.5708F, 0.0F, 1.6854F));
        body.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(121, 64).addBox(-8.4555F, -5.64F, 0.0F, 17.1138F, 11.28F, 0.0F, N), PartPose.offsetAndRotation(12.1788F, -24.4F, 3.8F, -1.5708F, 0.0F, 1.4561F));
        body.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(0, 76).addBox(-8.6583F, -5.64F, 0.0F, 17.1138F, 11.28F, 0.0F, N), PartPose.offsetAndRotation(-12.1788F, -24.4F, 3.8F, -1.5708F, 0.0F, -1.4561F));
        body.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(35, 76).addBox(-8.4555F, -5.64F, 0.0F, 16.7083F, 11.28F, 0.0F, N), PartPose.offsetAndRotation(12.1556F, -24.6014F, 15.08F, 1.5708F, 0.0F, -1.6854F));
        body.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(69, 76).addBox(-8.2527F, -5.64F, 0.0F, 16.7083F, 11.28F, 0.0F, N), PartPose.offsetAndRotation(-12.1556F, -24.6014F, 15.08F, 1.5708F, 0.0F, 1.6854F));
        body.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(103, 76).addBox(-9.421F, -5.392F, 0.0F, 16.3027F, 11.28F, 0.0F, N), PartPose.offsetAndRotation(12.2892F, -23.4409F, 26.608F, -1.5708F, 0.0F, 1.4561F));
        body.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(136, 76).addBox(-9.421F, -5.888F, 0.0F, 16.3027F, 11.28F, 0.0F, N), PartPose.offsetAndRotation(-12.2892F, -23.4409F, 26.608F, 1.5708F, 0.0F, 1.6854F));
        body.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-10.0404F, -1.4673F, 0.0F, 20.0808F, 2.9345F, 0.0F, N), PartPose.offsetAndRotation(11.6788F, -24.4F, -18.9F, 0.0F, 0.5797F, 1.5708F));
        body.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(41, 158).addBox(-10.0404F, -1.4673F, 0.0F, 20.0808F, 2.9345F, 0.0F, N), PartPose.offsetAndRotation(-11.6788F, -24.4F, -18.9F, 0.0F, 0.5797F, 1.5708F));
        body.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(160, 160).addBox(-7.6922F, -1.3521F, 0.0F, 15.3844F, 2.7042F, 0.0F, N), PartPose.offsetAndRotation(11.5636F, -25.4F, 29.9F, -3.1416F, -0.2765F, 1.5708F));
        body.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(191, 160).addBox(-7.6922F, -1.3521F, 0.0F, 15.3844F, 2.7042F, 0.0F, N), PartPose.offsetAndRotation(-11.5636F, -25.4F, 29.9F, -3.1416F, -0.2765F, 1.5708F));
        body.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(138, 180).addBox(-4.6F, -0.9468F, 0.0F, 9.2F, 1.8936F, 0.0F, N), PartPose.offsetAndRotation(-10.5F, -33.5375F, -6.6F, -0.8321F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(157, 180).addBox(-4.6F, -0.9468F, 0.0F, 9.2F, 1.8936F, 0.0F, N), PartPose.offsetAndRotation(10.5F, -33.5375F, -6.6F, -0.8321F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(228, 145).addBox(-4.6F, -1.515F, 0.0F, 9.2F, 3.03F, 0.0F, N), PartPose.offsetAndRotation(-8.3F, -34.3875F, -6.6F, -1.4301F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(228, 149).addBox(-4.6F, -1.515F, 0.0F, 9.2F, 3.03F, 0.0F, N), PartPose.offsetAndRotation(8.3F, -34.3875F, -6.6F, -1.7115F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(182, 88).addBox(-6.8F, -4.6F, 0.0F, 13.6F, 9.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -34.6F, -6.6F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(176, 180).addBox(-4.6F, -0.9468F, 0.0F, 9.2F, 1.8936F, 0.0F, N), PartPose.offsetAndRotation(-10.5F, -33.5375F, 2.6F, -0.8321F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(195, 180).addBox(-4.6F, -0.9468F, 0.0F, 9.2F, 1.8936F, 0.0F, N), PartPose.offsetAndRotation(10.5F, -33.5375F, 2.6F, -0.8321F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-4.6F, -1.515F, 0.0F, 9.2F, 3.03F, 0.0F, N), PartPose.offsetAndRotation(-8.3F, -34.3875F, 2.6F, -1.4301F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(19, 150).addBox(-4.6F, -1.515F, 0.0F, 9.2F, 3.03F, 0.0F, N), PartPose.offsetAndRotation(8.3F, -34.3875F, 2.6F, -1.7115F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(182, 98).addBox(-6.8F, -4.6F, 0.0F, 13.6F, 9.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -34.6F, 2.6F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(214, 180).addBox(-4.6F, -0.9468F, 0.0F, 9.2F, 1.8936F, 0.0F, N), PartPose.offsetAndRotation(-10.5F, -33.5375F, 11.8F, -0.8321F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(233, 180).addBox(-4.6F, -0.9468F, 0.0F, 9.2F, 1.8936F, 0.0F, N), PartPose.offsetAndRotation(10.5F, -33.5375F, 11.8F, -0.8321F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(38, 150).addBox(-4.6F, -1.515F, 0.0F, 9.2F, 3.03F, 0.0F, N), PartPose.offsetAndRotation(-8.3F, -34.3875F, 11.8F, -1.4301F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(57, 150).addBox(-4.6F, -1.515F, 0.0F, 9.2F, 3.03F, 0.0F, N), PartPose.offsetAndRotation(8.3F, -34.3875F, 11.8F, -1.7115F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(210, 98).addBox(-6.8F, -4.6F, 0.0F, 13.6F, 9.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -34.6F, 11.8F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(0, 181).addBox(-4.6F, -0.9468F, 0.0F, 9.2F, 1.8936F, 0.0F, N), PartPose.offsetAndRotation(-10.5F, -33.5375F, 21.0F, -0.8321F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(19, 181).addBox(-4.6F, -0.9468F, 0.0F, 9.2F, 1.8936F, 0.0F, N), PartPose.offsetAndRotation(10.5F, -33.5375F, 21.0F, -0.8321F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(76, 150).addBox(-4.6F, -1.515F, 0.0F, 9.2F, 3.03F, 0.0F, N), PartPose.offsetAndRotation(-8.3F, -34.3875F, 21.0F, -1.4301F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(95, 150).addBox(-4.6F, -1.515F, 0.0F, 9.2F, 3.03F, 0.0F, N), PartPose.offsetAndRotation(8.3F, -34.3875F, 21.0F, -1.7115F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(0, 99).addBox(-6.8F, -4.6F, 0.0F, 13.6F, 9.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -34.6F, 21.0F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(136, 157).addBox(-11.2F, -1.4213F, 0.0F, 22.4F, 2.8425F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -33.7F, -12.3F, -0.8851F, 0.0F, 0.0F));
        body.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(181, 157).addBox(-11.2F, -1.4213F, 0.0F, 22.4F, 2.8425F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -33.7F, 26.7F, 2.2565F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(0, 130).addBox(-10.6F, -0.4F, -2.1F, 21.2F, 0.8F, 4.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -33.4F, 28.7F, -0.1047F, 0.0F, 0.0F));
        body.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(53, 154).addBox(-1.6F, -1.2F, -0.8F, 3.2F, 2.4F, 1.6F, CubeDeformation.NONE)
            .texOffs(218, 163).addBox(-1.3F, -0.95F, -1.2F, 2.6F, 1.85F, 0.4F, NWEDU), PartPose.offsetAndRotation(16.3F, -17.5F, -18.4F, 0.0F, -0.1571F, 0.0F));
        body.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(63, 154).addBox(-1.6F, -1.2F, -0.8F, 3.2F, 2.4F, 1.6F, CubeDeformation.NONE)
            .texOffs(225, 163).addBox(-1.3F, -0.95F, -1.2F, 2.6F, 1.85F, 0.4F, NWEDU), PartPose.offsetAndRotation(-16.3F, -17.5F, -18.4F, 0.0F, 0.1571F, 0.0F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(211, 166).addBox(-10.8F, -4.8F, -33.4F, 21.6F, 1.4F, 0.0F, N)
            .texOffs(204, 189).addBox(-11.0F, -12.0F, -33.4F, 22.0F, 1.0F, 0.0F, N)
            .texOffs(0, 190).addBox(-10.2F, -12.4F, -33.4F, 20.4F, 0.4F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(136, 184).addBox(-1.631F, -0.6913F, 0.0F, 3.2332F, 1.4899F, 0.0F, N), PartPose.offsetAndRotation(-11.525F, -12.35F, -32.5F, 0.0745F, 0.6195F, 0.7858F));
        body_detail.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(143, 184).addBox(-1.6022F, -0.6913F, 0.0F, 3.2332F, 1.4899F, 0.0F, N), PartPose.offsetAndRotation(11.525F, -12.35F, -32.5F, 0.0745F, -0.6195F, -0.7858F));
        body_detail.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(21, 183).addBox(-2.4466F, -0.7726F, 0.0F, 4.9203F, 1.4873F, 0.0F, N), PartPose.offsetAndRotation(-12.7625F, -13.75F, -29.3F, 0.3841F, 1.2981F, 1.0966F));
        body_detail.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(31, 183).addBox(-2.4737F, -0.7726F, 0.0F, 4.9203F, 1.4873F, 0.0F, N), PartPose.offsetAndRotation(12.7625F, -13.75F, -29.3F, 0.3841F, -1.2981F, -1.0966F));
        body_detail.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(180, 182).addBox(-2.5398F, -0.6802F, 0.0F, 5.0796F, 1.3604F, 0.0F, N), PartPose.offsetAndRotation(-13.125F, -14.9F, -24.65F, 0.7121F, 1.32F, 1.4877F));
        body_detail.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(191, 182).addBox(-2.5398F, -0.6802F, 0.0F, 5.0796F, 1.3604F, 0.0F, N), PartPose.offsetAndRotation(13.125F, -14.9F, -24.65F, 0.7121F, -1.32F, -1.4877F));
        body_detail.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(241, 190).addBox(-2.8554F, -0.0501F, 0.0F, 5.8106F, 0.1005F, 0.0F, N), PartPose.offsetAndRotation(-13.825F, -12.25F, -22.25F, -1.5096F, -0.0001F, -1.5095F));
        body_detail.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(0, 191).addBox(-2.9552F, -0.0501F, 0.0F, 5.8106F, 0.1005F, 0.0F, N), PartPose.offsetAndRotation(13.825F, -12.25F, -22.25F, -1.5096F, 0.0001F, 1.5095F));
        body_detail.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(108, 191).addBox(-0.7622F, -0.0851F, 0.0F, 1.5243F, 0.1702F, 0.0F, N), PartPose.offsetAndRotation(-13.175F, -15.6F, -22.25F, -0.6279F, 0.0F, -0.811F));
        body_detail.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(112, 191).addBox(-0.7622F, -0.0851F, 0.0F, 1.5243F, 0.1702F, 0.0F, N), PartPose.offsetAndRotation(13.175F, -15.6F, -22.25F, -0.6279F, 0.0F, 0.811F));
        body_detail.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(0, 179).addBox(-5.5599F, -0.6896F, 0.0F, 11.1198F, 1.3792F, 0.0F, N), PartPose.offsetAndRotation(-13.175F, -15.8F, -16.65F, 0.811F, 1.5528F, 1.5708F));
        body_detail.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(23, 179).addBox(-5.5599F, -0.6896F, 0.0F, 11.1198F, 1.3792F, 0.0F, N), PartPose.offsetAndRotation(13.175F, -15.8F, -16.65F, 0.811F, -1.5528F, -1.5708F));
        body_detail.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(92, 180).addBox(-5.5599F, -0.6896F, 0.0F, 11.1198F, 1.3792F, 0.0F, N), PartPose.offsetAndRotation(-13.175F, -16.0F, -5.55F, 0.811F, 1.5528F, 1.5708F));
        body_detail.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(115, 180).addBox(-5.5599F, -0.6896F, 0.0F, 11.1198F, 1.3792F, 0.0F, N), PartPose.offsetAndRotation(13.175F, -16.0F, -5.55F, 0.811F, -1.5528F, -1.5708F));
        body_detail.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(197, 176).addBox(-6.0144F, -0.6895F, 0.0F, 12.0287F, 1.3791F, 0.0F, N), PartPose.offsetAndRotation(-13.175F, -16.25F, 6.0F, 0.8109F, 1.5458F, 1.5708F));
        body_detail.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(222, 176).addBox(-6.0144F, -0.6895F, 0.0F, 12.0287F, 1.3791F, 0.0F, N), PartPose.offsetAndRotation(13.175F, -16.25F, 6.0F, 0.8109F, -1.5458F, -1.5708F));
        body_detail.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(0, 177).addBox(-6.0144F, -0.6895F, 0.0F, 12.0287F, 1.3791F, 0.0F, N), PartPose.offsetAndRotation(-13.175F, -16.55F, 18.0F, 0.8109F, 1.5458F, 1.5708F));
        body_detail.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(25, 177).addBox(-6.0144F, -0.6895F, 0.0F, 12.0287F, 1.3791F, 0.0F, N), PartPose.offsetAndRotation(13.175F, -16.55F, 18.0F, 0.8109F, -1.5458F, -1.5708F));
        body_detail.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(66, 182).addBox(-3.303F, -0.6882F, 0.0F, 6.6059F, 1.3763F, 0.0F, N), PartPose.offsetAndRotation(-13.075F, -16.9F, 27.25F, 1.274F, 1.5021F, 2.0344F));
        body_detail.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(80, 182).addBox(-3.303F, -0.6882F, 0.0F, 6.6059F, 1.3763F, 0.0F, N), PartPose.offsetAndRotation(13.075F, -16.9F, 27.25F, 1.274F, -1.5021F, -2.0344F));
        body_detail.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(145, 176).addBox(-6.5232F, -0.6417F, 0.0F, 12.6061F, 1.2619F, 0.0F, N), PartPose.offsetAndRotation(-6.075F, -17.65F, 33.6F, -1.8244F, 0.0017F, -0.0251F));
        body_detail.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(171, 176).addBox(-6.0829F, -0.6417F, 0.0F, 12.6061F, 1.2619F, 0.0F, N), PartPose.offsetAndRotation(6.075F, -17.65F, 33.6F, -1.8244F, -0.0017F, 0.0251F));
        body_detail.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(0, 189).addBox(-11.7F, -0.1333F, 0.0F, 23.4F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -17.4667F, 34.2F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(84, 169).addBox(-10.0869F, -0.3F, -0.3F, 20.1738F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.9988F, -24.4F, -18.9F, 1.3627F, 0.5767F, 1.4561F));
        body_detail.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(126, 170).addBox(-10.0869F, -0.3F, -0.3F, 20.1738F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.9988F, -24.4F, -18.9F, 1.7789F, 0.5767F, 1.6854F));
        body_detail.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(207, 172).addBox(-7.7392F, -0.3F, -0.3F, 15.4785F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.8836F, -25.4F, 29.9F, -1.5708F, -0.2748F, 1.4561F));
        body_detail.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(33, 173).addBox(-7.7393F, -0.3F, -0.3F, 15.4785F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.8836F, -25.4F, 29.9F, -1.5708F, -0.2748F, 1.6854F));
        body_detail.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(248, 186).addBox(-1.5454F, -0.4713F, 0.0F, 2.948F, 1.4139F, 0.0F, N), PartPose.offsetAndRotation(10.7333F, -33.2917F, -11.9333F, 1.5203F, -0.8424F, -2.3652F));
        body_detail.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(202, 182).addBox(-2.6348F, -0.96F, 0.0F, 5.2383F, 1.4399F, 0.0F, N), PartPose.offsetAndRotation(9.2667F, -33.8583F, -11.9333F, -1.029F, 0.4334F, 0.3883F));
        body_detail.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(0, 187).addBox(-1.4025F, -0.4713F, 0.0F, 2.948F, 1.4139F, 0.0F, N), PartPose.offsetAndRotation(-10.7333F, -33.2917F, -11.9333F, 1.5203F, 0.8424F, 2.3652F));
        body_detail.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(213, 182).addBox(-2.6035F, -0.96F, 0.0F, 5.2383F, 1.4399F, 0.0F, N), PartPose.offsetAndRotation(-9.2667F, -33.8583F, -11.9333F, -1.029F, -0.4334F, -0.3883F));
        body_detail.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(6, 187).addBox(-1.4025F, -0.4713F, 0.0F, 2.948F, 1.4139F, 0.0F, N), PartPose.offsetAndRotation(10.7333F, -33.2917F, 26.3333F, -1.6213F, -0.8424F, 0.7764F));
        body_detail.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(224, 182).addBox(-2.6036F, -0.96F, 0.0F, 5.2383F, 1.4399F, 0.0F, N), PartPose.offsetAndRotation(9.2667F, -33.8583F, 26.3333F, 2.1126F, 0.4334F, -2.7533F));
        body_detail.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(12, 187).addBox(-1.5455F, -0.4713F, 0.0F, 2.948F, 1.4139F, 0.0F, N), PartPose.offsetAndRotation(-10.7333F, -33.2917F, 26.3333F, -1.6213F, 0.8424F, -0.7764F));
        body_detail.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(235, 182).addBox(-2.6347F, -0.96F, 0.0F, 5.2383F, 1.4399F, 0.0F, N), PartPose.offsetAndRotation(-9.2667F, -33.8583F, 26.3333F, 2.1126F, -0.4334F, 2.7533F));
        body_detail.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(179, 190).addBox(-5.335F, -0.4F, 0.0F, 11.274F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(12.4174F, -22.5023F, -14.8F, 1.5708F, 0.0F, -1.6854F));
        body_detail.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(202, 190).addBox(-5.939F, -0.4F, 0.0F, 11.274F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(-12.4174F, -22.5023F, -14.8F, 1.5708F, 0.0F, 1.6854F));
        body_detail.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(150, 184).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSWDU), PartPose.offsetAndRotation(13.7F, -6.0F, -21.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(157, 184).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -6.0F, -21.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(164, 184).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -6.0F, -21.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(171, 184).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -6.0F, -21.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(178, 184).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -6.0F, -21.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(185, 184).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -6.0F, -21.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(192, 184).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -6.0F, -21.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(199, 184).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -6.0F, -21.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(206, 184).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -6.0F, -21.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(213, 184).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -6.0F, -21.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(220, 184).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSEDU), PartPose.offsetAndRotation(13.7F, -6.0F, -21.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(227, 184).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSWDU), PartPose.offsetAndRotation(-13.7F, -6.0F, -21.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(234, 184).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -6.0F, -21.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(241, 184).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -6.0F, -21.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(248, 184).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -6.0F, -21.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(0, 185).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -6.0F, -21.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(7, 185).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -6.0F, -21.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void body2(PartDefinition root) {
        PartDefinition body = root.getChild("body");
        PartDefinition body_detail = root.getChild("body").getChild("detail");
        body_detail.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(14, 185).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -6.0F, -21.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(21, 185).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -6.0F, -21.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(28, 185).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -6.0F, -21.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(35, 185).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -6.0F, -21.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(42, 185).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSEDU), PartPose.offsetAndRotation(-13.7F, -6.0F, -21.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(56, 186).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSWDU), PartPose.offsetAndRotation(13.7F, -6.0F, 21.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(63, 186).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -6.0F, 21.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(70, 186).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -6.0F, 21.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(77, 186).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -6.0F, 21.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(84, 186).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -6.0F, 21.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(91, 186).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NDU), PartPose.offsetAndRotation(13.7F, -6.0F, 21.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(98, 186).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NDU), PartPose.offsetAndRotation(13.7F, -6.0F, 21.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(105, 186).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -6.0F, 21.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(112, 186).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -6.0F, 21.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(119, 186).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(13.7F, -6.0F, 21.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(126, 186).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSEDU), PartPose.offsetAndRotation(13.7F, -6.0F, 21.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(133, 186).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSWDU), PartPose.offsetAndRotation(-13.7F, -6.0F, 21.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(140, 186).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -6.0F, 21.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(147, 186).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -6.0F, 21.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(154, 186).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -6.0F, 21.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(161, 186).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -6.0F, 21.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(168, 186).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -6.0F, 21.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(175, 186).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, SDU), PartPose.offsetAndRotation(-13.7F, -6.0F, 21.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(182, 186).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -6.0F, 21.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(189, 186).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -6.0F, 21.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(196, 186).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-13.7F, -6.0F, 21.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(203, 186).addBox(-1.1678F, -7.45F, -0.45F, 2.3357F, 0.6F, 0.9F, NSEDU), PartPose.offsetAndRotation(-13.7F, -6.0F, 21.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(52, 191).addBox(-8.5F, -13.65F, -14.25F, 2.6F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(59, 191).addBox(-8.5F, -13.65F, 13.8F, 2.6F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(66, 191).addBox(-3.9F, -13.65F, -14.25F, 2.6F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(73, 191).addBox(-3.9F, -13.65F, 13.8F, 2.6F, 0.5F, 0.45F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        PartDefinition hood = body.addOrReplaceChild("hood", CubeListBuilder.create(), PartPose.offset(0.0F, -16.3506F, -22.2998F));
        hood.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(0, 161).addBox(-6.4163F, -1.3035F, 0.0F, 12.0104F, 2.616F, 0.0F, N), PartPose.offsetAndRotation(-5.55F, 3.2256F, -10.2002F, -0.7624F, -0.0006F, -0.0411F));
        hood.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(25, 161).addBox(-5.5941F, -1.3035F, 0.0F, 12.0104F, 2.616F, 0.0F, N), PartPose.offsetAndRotation(5.55F, 3.2256F, -10.2002F, -0.7624F, 0.0006F, 0.0411F));
        hood.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(35, 136).addBox(-6.4394F, -2.3468F, 0.0F, 12.6046F, 4.7102F, 0.0F, N), PartPose.offsetAndRotation(-6.15F, 1.8381F, -7.0002F, -1.3703F, 0.0013F, -0.0343F));
        hood.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(61, 136).addBox(-6.1652F, -2.3468F, 0.0F, 12.6046F, 4.7102F, 0.0F, N), PartPose.offsetAndRotation(6.15F, 1.8381F, -7.0002F, -1.3703F, -0.0013F, 0.0343F));
        hood.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(87, 136).addBox(-6.3609F, -2.4255F, 0.0F, 12.7048F, 4.8513F, 0.0F, N), PartPose.offsetAndRotation(-6.325F, 0.7756F, -2.3502F, -1.3206F, 0.0F, -0.0277F));
        hood.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(113, 136).addBox(-6.3439F, -2.4255F, 0.0F, 12.7048F, 4.8513F, 0.0F, N), PartPose.offsetAndRotation(6.325F, 0.7756F, -2.3502F, -1.3206F, 0.0F, 0.0277F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(98, 146).addBox(-6.6F, -12.0F, -33.8F, 13.2F, 2.6F, 1.0F, NSWE)
            .texOffs(248, 160).addBox(-1.2F, -11.8F, -34.15F, 2.4F, 2.0F, 0.75F, NWEDU)
            .texOffs(0, 136).addBox(-8.0F, -7.6F, -33.8F, 16.0F, 3.2F, 1.2F, CubeDeformation.NONE)
            .texOffs(195, 130).addBox(-11.4F, -3.6F, -34.0F, 22.8F, 0.8F, 3.4F, CubeDeformation.NONE)
            .texOffs(87, 154).addBox(-10.4F, -7.0F, -33.7F, 1.8F, 2.2F, 0.9F, CubeDeformation.NONE)
            .texOffs(93, 154).addBox(8.6F, -7.0F, -33.7F, 1.8F, 2.2F, 0.9F, CubeDeformation.NONE)
            .texOffs(33, 154).addBox(-11.1F, -12.0F, -33.7F, 4.0F, 3.0F, 0.9F, CubeDeformation.NONE)
            .texOffs(43, 154).addBox(7.1F, -12.0F, -33.7F, 4.0F, 3.0F, 0.9F, CubeDeformation.NONE)
            .texOffs(46, 141).addBox(-3.4F, -7.9F, -33.85F, 6.8F, 3.8F, 0.3F, NWEDU)
            .texOffs(226, 153).addBox(-3.0F, -7.5F, -34.05F, 6.0F, 3.0F, 0.4F, NWEDU)
            .texOffs(141, 135).addBox(-11.8F, -6.0F, 33.0F, 23.6F, 3.0F, 1.9F, CubeDeformation.NONE)
            .texOffs(61, 141).addBox(-3.4F, -13.3F, 34.0F, 6.8F, 3.8F, 0.3F, NSWED)
            .texOffs(239, 153).addBox(-3.0F, -12.9F, 34.1F, 6.0F, 3.0F, 0.4F, SWEDU)
            .texOffs(0, 64).addBox(-11.9F, -16.6F, -20.2F, 23.8F, 10.6F, 0.6F, CubeDeformation.NONE)
            .texOffs(0, 124).addBox(-11.9F, -18.2F, -24.0F, 23.8F, 1.2F, 4.4F, CubeDeformation.NONE)
            .texOffs(141, 130).addBox(-11.9F, -17.0F, -22.8F, 23.8F, 2.2F, 2.8F, NSWEU)
            .texOffs(0, 146).addBox(-11.9F, -14.8F, -22.8F, 23.8F, 1.6F, 2.0F, NSWU)
            .texOffs(235, 140).addBox(3.0F, -19.2F, -22.0F, 6.0F, 1.6F, 2.7F, NSWED)
            .texOffs(178, 108).addBox(-10.7F, -8.6F, 11.3F, 21.4F, 1.6F, 5.9F, NSU)
            .texOffs(117, 108).addBox(-11.9F, -6.6F, 26.4F, 23.8F, 0.6F, 6.6F, NWEDU)
            .texOffs(0, 109).addBox(-5.0F, -32.2F, -4.0F, 10.0F, 2.2F, 5.6F, NSWEU), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(130, 0).addBox(-29.529F, -11.59F, 0.0F, 56.4359F, 17.518F, 0.0F, N), PartPose.offsetAndRotation(12.0158F, -21.8819F, 4.9333F, 1.5708F, -1.5349F, -1.6854F));
        trim.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(130, 18).addBox(-26.9069F, -11.59F, 0.0F, 56.4359F, 17.518F, 0.0F, N), PartPose.offsetAndRotation(-12.0158F, -21.8819F, 4.9333F, 1.5708F, 1.5349F, 1.6854F));
        trim.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(223, 36).addBox(-9.85F, -6.9456F, 0.0F, 15.4F, 13.8912F, 0.0F, N), PartPose.offsetAndRotation(11.9916F, -24.2771F, -10.95F, -0.1146F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(36, 37).addBox(-5.55F, -6.9456F, 0.0F, 15.4F, 13.8912F, 0.0F, N), PartPose.offsetAndRotation(-11.9916F, -24.2771F, -10.95F, -0.1146F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(67, 37).addBox(-6.6076F, -6.9951F, 0.0F, 13.2135F, 13.8895F, 0.0F, N), PartPose.offsetAndRotation(11.9859F, -24.3271F, 2.7F, 1.5708F, -1.5553F, -1.6854F));
        trim.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(94, 37).addBox(-6.6059F, -6.9951F, 0.0F, 13.2135F, 13.8895F, 0.0F, N), PartPose.offsetAndRotation(-11.9859F, -24.3271F, 2.7F, 1.5708F, 1.5553F, 1.6854F));
        trim.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(187, 36).addBox(-10.3445F, -7.8566F, 0.0F, 17.9001F, 13.4748F, 0.0F, N), PartPose.offsetAndRotation(12.0446F, -23.8171F, 20.88F, 1.5708F, -1.5256F, -1.6854F));
        trim.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(0, 37).addBox(-7.5556F, -7.8566F, 0.0F, 17.9001F, 13.4748F, 0.0F, N), PartPose.offsetAndRotation(-12.0446F, -23.8171F, 20.88F, 1.5708F, 1.5256F, 1.6854F));
        trim.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(80, 0).addBox(-12.3461F, -10.0404F, 0.0F, 24.6921F, 20.0808F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -24.3343F, -18.7996F, -0.5797F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(80, 21).addBox(-12.1158F, -7.6922F, 0.0F, 24.2315F, 15.3844F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -25.3672F, 29.7846F, 2.8651F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-19.9F, -10.7F, 0.0F, 39.8F, 21.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -32.55F, 7.2F, 1.5708F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSWDU), PartPose.offsetAndRotation(11.45F, -6.0F, -21.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(11.45F, -6.0F, -21.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(11.45F, -6.0F, -21.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(11.45F, -6.0F, -21.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(11.45F, -6.0F, -21.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(11.45F, -6.0F, -21.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(11.45F, -6.0F, -21.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSED), PartPose.offsetAndRotation(11.45F, -6.0F, -21.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(0, 22).addBox(-7.1F, -7.1F, 0.0F, 14.2F, 14.2F, 0.0F, N), PartPose.offsetAndRotation(9.2F, -6.0F, -21.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSWDU), PartPose.offsetAndRotation(-11.45F, -6.0F, -21.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-11.45F, -6.0F, -21.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-11.45F, -6.0F, -21.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-11.45F, -6.0F, -21.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-11.45F, -6.0F, -21.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-11.45F, -6.0F, -21.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-11.45F, -6.0F, -21.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSEU), PartPose.offsetAndRotation(-11.45F, -6.0F, -21.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(29, 22).addBox(-7.1F, -7.1F, 0.0F, 14.2F, 14.2F, 0.0F, N), PartPose.offsetAndRotation(-9.2F, -6.0F, -21.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSWD), PartPose.offsetAndRotation(11.45F, -6.0F, 21.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(11.45F, -6.0F, 21.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(11.45F, -6.0F, 21.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(11.45F, -6.0F, 21.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(11.45F, -6.0F, 21.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(11.45F, -6.0F, 21.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(11.45F, -6.0F, 21.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSEDU), PartPose.offsetAndRotation(11.45F, -6.0F, 21.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(129, 36).addBox(-7.1F, -7.1F, 0.0F, 14.2F, 14.2F, 0.0F, N), PartPose.offsetAndRotation(9.2F, -6.0F, 21.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSWU), PartPose.offsetAndRotation(-11.45F, -6.0F, 21.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-11.45F, -6.0F, 21.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-11.45F, -6.0F, 21.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-11.45F, -6.0F, 21.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-11.45F, -6.0F, 21.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-11.45F, -6.0F, 21.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-11.45F, -6.0F, 21.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(214, 145).addBox(-1.6184F, -2.25F, -7.3F, 3.2367F, 4.5F, 0.2F, NSEDU), PartPose.offsetAndRotation(-11.45F, -6.0F, 21.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(158, 36).addBox(-7.1F, -7.1F, 0.0F, 14.2F, 14.2F, 0.0F, N), PartPose.offsetAndRotation(-9.2F, -6.0F, 21.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(73, 154).addBox(-1.4807F, -1.4858F, 0.0F, 3.0348F, 3.0159F, 0.0F, N), PartPose.offsetAndRotation(12.0251F, -10.7353F, -32.5138F, 0.0187F, -0.6475F, -0.2281F));
        trim.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(80, 154).addBox(-1.5541F, -1.4858F, 0.0F, 3.0348F, 3.0159F, 0.0F, N), PartPose.offsetAndRotation(-12.0251F, -10.7353F, -32.5138F, 0.0187F, 0.6475F, 0.2281F));
        trim.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(112, 163).addBox(-2.5606F, -1.4229F, 0.0F, 5.1287F, 2.8842F, 0.0F, N), PartPose.offsetAndRotation(13.368F, -11.66F, -29.6116F, 1.1168F, -1.2323F, -1.2547F));
        trim.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(123, 163).addBox(-2.5681F, -1.4229F, 0.0F, 5.1287F, 2.8842F, 0.0F, N), PartPose.offsetAndRotation(-13.368F, -11.66F, -29.6116F, 1.1168F, 1.2323F, 1.2547F));
        trim.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(30, 164).addBox(-1.35F, -0.95F, 0.8F, 2.7F, 1.9F, 0.12F, SWEDU), PartPose.offsetAndRotation(16.3F, -17.5F, -18.4F, 0.0F, -0.1571F, 0.0F));
        trim.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(54, 164).addBox(-1.35F, -0.95F, 0.8F, 2.7F, 1.9F, 0.12F, SWEDU), PartPose.offsetAndRotation(-16.3F, -17.5F, -18.4F, 0.0F, 0.1571F, 0.0F));
        trim.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(187, 50).addBox(0.0F, 8.0F, -6.0F, 11.9F, 11.6F, 0.6F, NSEU)
            .texOffs(212, 50).addBox(0.0F, -3.75F, -6.0F, 11.9F, 11.75F, 0.6F, NSE)
            .texOffs(0, 51).addBox(0.0F, -15.25F, -6.0F, 11.9F, 11.5F, 0.6F, NSE)
            .texOffs(25, 51).addBox(0.0F, -27.0F, -6.0F, 11.9F, 11.75F, 0.6F, NSED)
            .texOffs(50, 51).addBox(-11.9F, 8.0F, -6.0F, 11.9F, 11.6F, 0.6F, NSWU)
            .texOffs(75, 51).addBox(-11.9F, -3.75F, -6.0F, 11.9F, 11.75F, 0.6F, NSW)
            .texOffs(100, 51).addBox(-11.9F, -15.25F, -6.0F, 11.9F, 11.5F, 0.6F, NSW)
            .texOffs(125, 51).addBox(-11.9F, -27.0F, -6.0F, 11.9F, 11.75F, 0.6F, NSWD)
            .texOffs(58, 22).addBox(-1.9F, 8.0F, -9.2F, 3.8F, 11.4F, 3.2F, NWED)
            .texOffs(221, 123).addBox(-1.7F, 8.0F, -10.5F, 3.4F, 5.5F, 1.3F, NWEDU)
            .texOffs(125, 166).addBox(-0.9F, 14.4F, -9.5F, 1.8F, 2.0F, 0.4F, NWEDU)
            .texOffs(129, 123).addBox(2.9F, 10.3F, -8.4F, 6.2F, 5.2F, 1.4F, WD)
            .texOffs(145, 123).addBox(2.9F, -2.7F, -8.4F, 6.2F, 5.2F, 1.4F, WDU)
            .texOffs(161, 123).addBox(-9.1F, 10.3F, -8.4F, 6.2F, 5.2F, 1.4F, ED)
            .texOffs(177, 123).addBox(-9.1F, -2.7F, -8.4F, 6.2F, 5.2F, 1.4F, WEDU)
            .texOffs(66, 99).addBox(3.7867F, -17.2F, -10.0F, 7.0933F, 6.7F, 1.6F, NWEDU)
            .texOffs(84, 99).addBox(-3.5467F, -17.2F, -10.0F, 7.0933F, 6.7F, 1.6F, NWEDU)
            .texOffs(102, 99).addBox(-10.88F, -17.2F, -10.0F, 7.0933F, 6.7F, 1.6F, NWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(60, 164).addBox(5.0F, -17.6F, -18.95F, 2.0F, 1.6F, 0.75F, SWEDU), PartPose.offsetAndRotation(0.0F, -9.4347F, 5.3573F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(120, 99).addBox(-3.3F, -3.35F, -0.7F, 6.6F, 6.7F, 1.4F, NWEDU), PartPose.offsetAndRotation(6.0F, -9.1F, -13.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(114, 150).addBox(-16.2F, -10.55F, -9.4F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(128, 150).addBox(-16.2F, -10.55F, -3.6F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(142, 150).addBox(-3.2F, -10.55F, -9.4F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(156, 150).addBox(-3.2F, -10.55F, -3.6F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(170, 150).addBox(-16.2F, -10.55F, 2.6F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(184, 150).addBox(-16.2F, -10.55F, 8.4F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(198, 150).addBox(-3.2F, -10.55F, 2.6F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(212, 150).addBox(-3.2F, -10.55F, 8.4F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(241, 87).addBox(-19.0F, -16.8F, 11.45F, 6.75F, 10.4F, 0.5F, NSWDU)
            .texOffs(34, 88).addBox(-12.25F, -16.8F, 11.45F, 6.65F, 10.4F, 0.5F, NSEDU)
            .texOffs(49, 88).addBox(-19.0F, -16.8F, -11.95F, 6.75F, 10.4F, 0.5F, NSWDU)
            .texOffs(64, 88).addBox(-12.25F, -16.8F, -11.95F, 6.65F, 10.4F, 0.5F, NSEDU)
            .texOffs(79, 88).addBox(-3.8F, -16.8F, 11.45F, 6.55F, 10.4F, 0.5F, NSWDU)
            .texOffs(94, 88).addBox(2.75F, -16.8F, 11.45F, 6.65F, 10.4F, 0.5F, NSEDU)
            .texOffs(109, 88).addBox(-3.8F, -16.8F, -11.95F, 6.55F, 10.4F, 0.5F, NSWDU)
            .texOffs(124, 88).addBox(2.75F, -16.8F, -11.95F, 6.65F, 10.4F, 0.5F, NSEDU)
            .texOffs(78, 164).addBox(-2.6F, -9.6F, 11.25F, 2.4F, 2.4F, 0.3F, NWED)
            .texOffs(84, 164).addBox(-2.6F, -9.6F, -11.55F, 2.4F, 2.4F, 0.3F, SWED)
            .texOffs(223, 76).addBox(10.8F, -16.8F, 11.45F, 8.2F, 10.4F, 0.5F, NSWDU)
            .texOffs(0, 88).addBox(19.0F, -16.8F, 11.45F, 8.0F, 10.4F, 0.5F, NSEDU)
            .texOffs(223, 87).addBox(10.8F, -16.8F, -11.95F, 8.2F, 10.4F, 0.5F, NSWDU)
            .texOffs(17, 88).addBox(19.0F, -16.8F, -11.95F, 8.0F, 10.4F, 0.5F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(186, 63).addBox(2.8F, -20.5F, -10.7F, 6.4F, 11.1F, 1.4F, NSWED)
            .texOffs(238, 98).addBox(8.4F, -18.5F, -11.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(244, 98).addBox(2.6F, -18.5F, -11.5F, 1.0F, 7.9F, 2.0F, NSWED)
            .texOffs(124, 141).addBox(3.9F, -24.8F, -10.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE)
            .texOffs(218, 63).addBox(-9.2F, -20.5F, -10.7F, 6.4F, 11.1F, 1.4F, NSWED)
            .texOffs(34, 99).addBox(-3.6F, -18.5F, -11.5F, 1.0F, 7.9F, 2.0F, NSWED)
            .texOffs(40, 99).addBox(-9.4F, -18.5F, -11.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(148, 145).addBox(-8.1F, -24.8F, -10.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 1.9153F, -2.1773F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(66, 108).addBox(-3.3F, -3.35F, -0.7F, 6.6F, 6.7F, 1.4F, NWEDU), PartPose.offsetAndRotation(6.0F, -9.1F, -0.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(202, 63).addBox(2.8F, -20.5F, 2.3F, 6.4F, 11.1F, 1.4F, NSWED)
            .texOffs(250, 98).addBox(8.4F, -18.5F, 1.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(28, 99).addBox(2.6F, -18.5F, 1.5F, 1.0F, 7.9F, 2.0F, NSWED)
            .texOffs(136, 145).addBox(3.9F, -24.8F, 2.1F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE)
            .texOffs(234, 63).addBox(-9.2F, -20.5F, 2.3F, 6.4F, 11.1F, 1.4F, NSWED)
            .texOffs(46, 99).addBox(-3.6F, -18.5F, 1.5F, 1.0F, 7.9F, 2.0F, NSWED)
            .texOffs(52, 99).addBox(-9.4F, -18.5F, 1.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(160, 145).addBox(-8.1F, -24.8F, 2.1F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -0.7876F, -1.8932F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(83, 108).addBox(-3.3F, -3.35F, -0.7F, 6.6F, 6.7F, 1.4F, NEDU), PartPose.offsetAndRotation(-6.0F, -9.1F, -13.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(100, 108).addBox(-3.3F, -3.35F, -0.7F, 6.6F, 6.7F, 1.4F, NWEDU), PartPose.offsetAndRotation(-6.0F, -9.1F, -0.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(237, 50).addBox(3.7867F, -20.0F, 16.2F, 7.0933F, 10.6F, 1.5F, NSWED)
            .texOffs(150, 51).addBox(-3.5467F, -20.0F, 16.2F, 7.0933F, 10.6F, 1.5F, NSWED)
            .texOffs(168, 51).addBox(-10.88F, -20.0F, 16.2F, 7.0933F, 10.6F, 1.5F, NSWED)
            .texOffs(11, 154).addBox(4.5F, -22.6F, 16.3F, 3.8F, 2.6F, 1.2F, NSWED)
            .texOffs(22, 154).addBox(-8.3F, -22.6F, 16.3F, 3.8F, 2.6F, 1.2F, NSWED), PartPose.offsetAndRotation(0.0F, -3.6983F, -1.5872F, -0.2094F, 0.0F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(66, 173).addBox(-7.0F, -12.4F, -34.0F, 14.0F, 0.5F, 1.2F, CubeDeformation.NONE)
            .texOffs(97, 174).addBox(-6.8F, -9.45F, -33.95F, 13.6F, 0.45F, 1.15F, CubeDeformation.NONE)
            .texOffs(160, 166).addBox(-12.0F, -16.3F, -24.1F, 24.0F, 0.45F, 1.4F, NWEDU)
            .texOffs(127, 174).addBox(-7.0F, -14.3F, 34.2F, 14.0F, 0.7F, 0.55F, CubeDeformation.NONE)
            .texOffs(168, 170).addBox(-9.0F, -6.3F, 33.4F, 18.0F, 0.3F, 1.4F, SWED)
            .texOffs(48, 187).addBox(-11.0F, -4.9F, 34.6F, 2.0F, 0.7F, 0.45F, SWEDU)
            .texOffs(53, 188).addBox(9.0F, -4.9F, 34.6F, 2.0F, 0.7F, 0.45F, SWEDU)
            .texOffs(6, 164).addBox(8.0F, -4.0F, 33.9F, 1.2F, 1.2F, 1.6F, CubeDeformation.NONE)
            .texOffs(110, 166).addBox(-0.9F, -19.0F, 31.9F, 1.4F, 1.1F, 1.0F, CubeDeformation.NONE)
            .texOffs(12, 164).addBox(8.5F, -35.2F, -9.8F, 1.0F, 1.2F, 1.6F, CubeDeformation.NONE)
            .texOffs(18, 164).addBox(8.5F, -35.2F, 5.2F, 1.0F, 1.2F, 1.6F, CubeDeformation.NONE)
            .texOffs(24, 164).addBox(8.5F, -35.2F, 20.2F, 1.0F, 1.2F, 1.6F, CubeDeformation.NONE)
            .texOffs(36, 164).addBox(-9.5F, -35.2F, -9.8F, 1.0F, 1.2F, 1.6F, CubeDeformation.NONE)
            .texOffs(42, 164).addBox(-9.5F, -35.2F, 5.2F, 1.0F, 1.2F, 1.6F, CubeDeformation.NONE)
            .texOffs(48, 164).addBox(-9.5F, -35.2F, 20.2F, 1.0F, 1.2F, 1.6F, CubeDeformation.NONE)
            .texOffs(116, 154).addBox(13.64F, -13.75F, -8.3F, 0.08F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(121, 154).addBox(-13.76F, -13.75F, -8.3F, 0.08F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(126, 154).addBox(13.64F, -13.75F, -3.7F, 0.08F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(131, 154).addBox(-13.76F, -13.75F, -3.7F, 0.08F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(204, 188).addBox(-11.9F, -16.6F, -20.1F, 23.8F, 0.4F, 0.22F, WED)
            .texOffs(0, 183).addBox(-8.6F, -14.7F, -20.9F, 5.2F, 1.2F, 0.3F, WEU)
            .texOffs(68, 188).addBox(0.2F, -9.32F, -14.0F, 1.2F, 0.14F, 1.2F, NWED)
            .texOffs(73, 188).addBox(-1.4F, -9.32F, -14.0F, 1.2F, 0.14F, 1.2F, NWED)
            .texOffs(130, 166).addBox(-11.55F, -13.5F, -15.7F, 0.5F, 0.5F, 1.6F, NSED)
            .texOffs(135, 166).addBox(11.05F, -13.5F, -15.7F, 0.5F, 0.5F, 1.6F, NSWD)
            .texOffs(140, 166).addBox(-11.55F, -13.5F, -0.6F, 0.5F, 0.5F, 1.6F, NSED)
            .texOffs(145, 166).addBox(11.05F, -13.5F, -0.6F, 0.5F, 0.5F, 1.6F, NSWD), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(38, 171).addBox(-8.1689F, -0.56F, -0.36F, 16.3378F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.9949F, -24.0739F, -16.1775F, 1.3554F, 0.5543F, 1.4561F));
        trim_detail.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(73, 171).addBox(-8.1689F, -0.56F, -0.36F, 16.3378F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.9949F, -24.0739F, -16.1775F, 1.7862F, 0.5543F, 1.6854F));
        trim_detail.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(50, 177).addBox(-5.6388F, -0.56F, -0.36F, 11.2777F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.8107F, -25.6731F, 26.7339F, -1.5708F, 0.2693F, -1.6854F));
        trim_detail.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(75, 178).addBox(-5.6389F, -0.56F, -0.36F, 11.2777F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.8107F, -25.6731F, 26.7339F, -1.5708F, 0.2693F, -1.4561F));
        trim_detail.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(207, 170).addBox(-8.9091F, -0.56F, -0.36F, 17.8182F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.6305F, -18.5544F, 19.6829F, 1.6856F, -1.5256F, -1.6854F));
        trim_detail.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(0, 171).addBox(-8.9091F, -0.56F, -0.36F, 17.8182F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.6305F, -18.5544F, 19.6829F, 1.456F, -1.5256F, -1.4561F));
        trim_detail.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(0, 169).addBox(-10.0869F, -0.42F, -0.3F, 20.1738F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.5827F, -24.3314F, -18.55F, 1.3627F, 0.5767F, 1.4561F));
        trim_detail.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(42, 169).addBox(-10.0869F, -0.42F, -0.3F, 20.1738F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.5827F, -24.3314F, -18.55F, 1.7789F, 0.5767F, 1.6854F));
        trim_detail.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(108, 172).addBox(-7.7393F, -0.42F, -0.3F, 15.4785F, 0.84F, 0.6F, SWEDU), PartPose.offsetAndRotation(11.4676F, -25.3314F, 29.55F, -1.5708F, -0.2748F, 1.4561F));
        trim_detail.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(141, 172).addBox(-7.7392F, -0.42F, -0.3F, 15.4785F, 0.84F, 0.6F, NWEDU), PartPose.offsetAndRotation(-11.4676F, -25.3314F, 29.55F, -1.5708F, -0.2748F, 1.6854F));
        trim_detail.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(157, 174).addBox(-7.1469F, -0.7F, 0.0F, 14.2938F, 1.4F, 0.0F, N), PartPose.offsetAndRotation(12.3095F, -24.3137F, -4.6F, -1.5708F, 0.0F, 1.4561F));
        trim_detail.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(186, 174).addBox(-7.1469F, -0.7F, 0.0F, 14.2938F, 1.4F, 0.0F, N), PartPose.offsetAndRotation(-12.3095F, -24.3137F, -4.6F, 1.5708F, 0.0F, 1.6854F));
        trim_detail.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(215, 174).addBox(-7.1469F, -0.7F, 0.0F, 14.2938F, 1.4F, 0.0F, N), PartPose.offsetAndRotation(12.3095F, -24.3137F, 10.0F, -1.5708F, 0.0F, 1.4561F));
        trim_detail.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(0, 175).addBox(-7.1469F, -0.7F, 0.0F, 14.2938F, 1.4F, 0.0F, N), PartPose.offsetAndRotation(-12.3095F, -24.3137F, 10.0F, 1.5708F, 0.0F, 1.6854F));
        trim_detail.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(160, 168).addBox(-10.0869F, -0.24F, -0.5F, 20.1738F, 0.48F, 1.0F, NWEDU), PartPose.offsetAndRotation(10.9788F, -24.4F, -18.9F, 1.3627F, 0.5767F, 1.4561F));
        trim_detail.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(203, 168).addBox(-10.0869F, -0.24F, -0.5F, 20.1738F, 0.48F, 1.0F, SWEDU), PartPose.offsetAndRotation(-10.9788F, -24.4F, -18.9F, 1.7789F, 0.5767F, 1.6854F));
        trim_detail.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(174, 172).addBox(-7.7392F, -0.24F, -0.5F, 15.4785F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.8636F, -25.4F, 29.9F, -1.5708F, -0.2748F, 1.4561F));
        trim_detail.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(0, 173).addBox(-7.7393F, -0.24F, -0.5F, 15.4785F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.8636F, -25.4F, 29.9F, -1.5708F, -0.2748F, 1.6854F));
        trim_detail.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(141, 188).addBox(-15.3003F, -0.22F, -0.22F, 30.6007F, 0.44F, 0.44F, NSEDU), PartPose.offsetAndRotation(13.1187F, -17.1114F, -6.1F, 1.4561F, 1.5642F, 1.4561F));
        trim_detail.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(41, 190).addBox(-9.9127F, -0.22F, -0.22F, 19.8256F, 0.44F, 0.44F, NSWDU), PartPose.offsetAndRotation(13.0496F, -17.7114F, 19.1F, 1.456F, 1.52F, 1.4561F));
        trim_detail.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(141, 189).addBox(-15.3004F, -0.22F, -0.22F, 30.6007F, 0.44F, 0.44F, NSEDU), PartPose.offsetAndRotation(-13.1187F, -17.1114F, -6.1F, 1.6854F, 1.5642F, 1.6854F));
        trim_detail.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(82, 190).addBox(-9.9128F, -0.22F, -0.22F, 19.8256F, 0.44F, 0.44F, NSWDU), PartPose.offsetAndRotation(-13.0496F, -17.7114F, 19.1F, 1.6856F, 1.52F, 1.6854F));
        trim_detail.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(123, 190).addBox(-6.8F, -0.2504F, 0.0F, 13.6F, 0.5008F, 0.0F, N), PartPose.offsetAndRotation(13.7842F, -14.6532F, 17.1999F, -0.0539F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(151, 190).addBox(-6.8001F, -0.2504F, 0.0F, 13.6F, 0.5008F, 0.0F, N), PartPose.offsetAndRotation(-13.7842F, -14.6532F, 17.1999F, -0.0539F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(32, 191).addBox(-2.3013F, -0.2504F, 0.0F, 4.6025F, 0.5007F, 0.0F, N), PartPose.offsetAndRotation(13.7278F, -14.6531F, 26.3017F, 3.0891F, -1.5429F, -3.1415F));
        trim_detail.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(42, 191).addBox(-2.3013F, -0.2504F, 0.0F, 4.6025F, 0.5007F, 0.0F, N), PartPose.offsetAndRotation(-13.7278F, -14.6531F, 26.3017F, 3.0891F, 1.5429F, 3.1415F));
        trim_detail.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(154, 166).addBox(-0.3314F, -1.1F, -0.8F, 0.6627F, 2.2F, 0.25F, NSD), PartPose.offsetAndRotation(8.6F, -3.4F, 35.0F, -1.5708F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(154, 166).addBox(-0.3314F, -1.1F, -0.8F, 0.6627F, 2.2F, 0.25F, NSD), PartPose.offsetAndRotation(8.6F, -3.4F, 35.0F, -1.5708F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(154, 166).addBox(-0.3314F, -1.1F, -0.8F, 0.6627F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(8.6F, -3.4F, 35.0F, -1.5708F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(154, 166).addBox(-0.3314F, -1.1F, -0.8F, 0.6627F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(8.6F, -3.4F, 35.0F, -1.5708F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(154, 166).addBox(-0.3314F, -1.1F, -0.8F, 0.6627F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(8.6F, -3.4F, 35.0F, -1.5708F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(154, 166).addBox(-0.3314F, -1.1F, -0.8F, 0.6627F, 2.2F, 0.25F, NSDU), PartPose.offsetAndRotation(8.6F, -3.4F, 35.0F, -1.5708F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(154, 166).addBox(-0.3314F, -1.1F, -0.8F, 0.6627F, 2.2F, 0.25F, NSD), PartPose.offsetAndRotation(8.6F, -3.4F, 35.0F, -1.5708F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(154, 166).addBox(-0.3314F, -1.1F, -0.8F, 0.6627F, 2.2F, 0.25F, NSD), PartPose.offsetAndRotation(8.6F, -3.4F, 35.0F, -1.5708F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(225, 190).addBox(-3.6486F, -0.2F, -0.2F, 7.2973F, 0.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-3.9F, -19.6F, 32.05F, -0.0196F, -0.0686F, 0.2783F));
        trim_detail.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(250, 63).addBox(8.65F, -1.0F, -35.6F, 0.7F, 11.0F, 0.6F, NSWEU)
            .texOffs(253, 63).addBox(8.65F, -12.0F, -35.6F, 0.7F, 11.0F, 0.6F, NSWE)
            .texOffs(250, 75).addBox(8.65F, -23.0F, -35.6F, 0.7F, 11.0F, 0.6F, NSWED)
            .texOffs(253, 75).addBox(-9.35F, -1.0F, -35.6F, 0.7F, 11.0F, 0.6F, NSWEU)
            .texOffs(217, 76).addBox(-9.35F, -12.0F, -35.6F, 0.7F, 11.0F, 0.6F, NSWE)
            .texOffs(220, 76).addBox(-9.35F, -23.0F, -35.6F, 0.7F, 11.0F, 0.6F, NSWED)
            .texOffs(245, 123).addBox(1.55F, 8.4F, -15.1F, 0.9F, 5.6F, 0.7F, NWEDU)
            .texOffs(249, 123).addBox(-2.45F, 8.4F, -15.1F, 0.9F, 5.6F, 0.7F, NWEDU)
            .texOffs(249, 108).addBox(-11.55F, 9.3F, -11.8F, 1.2F, 6.6F, 0.8F, NEDU)
            .texOffs(117, 116).addBox(10.35F, 9.3F, -11.8F, 1.2F, 6.6F, 0.8F, NWDU)
            .texOffs(121, 116).addBox(-11.55F, -5.8F, -11.8F, 1.2F, 6.6F, 0.8F, NEDU)
            .texOffs(125, 116).addBox(10.35F, -5.8F, -11.8F, 1.2F, 6.6F, 0.8F, NWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(210, 186).addBox(-1.032F, -0.35F, -0.55F, 2.064F, 0.7F, 1.1F, NSEDU), PartPose.offsetAndRotation(14.0F, -16.85F, -18.35F, 3.1295F, 0.0485F, 2.8966F));
        trim_detail.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(217, 186).addBox(-1.032F, -0.35F, -0.55F, 2.064F, 0.7F, 1.1F, NSDU), PartPose.offsetAndRotation(-14.0F, -16.85F, -18.35F, 0.0121F, 0.0485F, 0.245F));
        trim_detail.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-13.4F, -3.8F, 13.4F, 13.4F, 1.2F, 0.7F, NSWDU)
            .texOffs(58, 175).addBox(0.0F, -3.8F, 13.4F, 13.4F, 1.2F, 0.7F, NSEDU)
            .texOffs(87, 176).addBox(-13.4F, -3.8F, -14.1F, 13.4F, 1.2F, 0.7F, NSWDU)
            .texOffs(116, 176).addBox(0.0F, -3.8F, -14.1F, 13.4F, 1.2F, 0.7F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(58, 188).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSD), PartPose.offsetAndRotation(6.0F, -16.8F, -18.6F, 0.4174F, -0.131F, 0.2864F));
        trim_detail.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(58, 188).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -16.8F, -18.6F, 0.2675F, -0.3489F, 0.8951F));
        trim_detail.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(58, 188).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -16.8F, -18.6F, 0.0F, -0.4363F, 1.5708F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim = root.getChild("trim");
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(58, 188).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -16.8F, -18.6F, -0.2675F, -0.3489F, 2.2465F));
        trim_detail.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(58, 188).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -16.8F, -18.6F, -0.4174F, -0.131F, 2.8552F));
        trim_detail.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(58, 188).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -16.8F, -18.6F, -0.4174F, 0.131F, -2.8552F));
        trim_detail.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(58, 188).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -16.8F, -18.6F, -0.2675F, 0.3489F, -2.2465F));
        trim_detail.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(58, 188).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -16.8F, -18.6F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(58, 188).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -16.8F, -18.6F, 0.2675F, 0.3489F, -0.8951F));
        trim_detail.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(58, 188).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSD), PartPose.offsetAndRotation(6.0F, -16.8F, -18.6F, 0.4174F, 0.131F, -0.2864F));
        trim_detail.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(156, 166).addBox(5.65F, -19.4F, -18.72F, 0.7F, 2.2F, 0.24F, SWE), PartPose.offsetAndRotation(-10.8F, -30.0985F, -4.2784F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(156, 166).addBox(5.65F, -19.4F, -18.72F, 0.7F, 2.2F, 0.24F, SWE), PartPose.offsetAndRotation(22.8F, -19.2229F, 0.793F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(156, 166).addBox(5.65F, -19.4F, -18.72F, 0.7F, 2.2F, 0.24F, SWE), PartPose.offsetAndRotation(12.0F, -39.8867F, -8.8427F, -0.4363F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(101, 184).addBox(-22.6F, -17.3F, -6.5F, 3.7F, 1.0F, 1.0F, NS), PartPose.offsetAndRotation(0.0F, -9.4347F, 5.3573F, 1.5708F, -1.1345F, -1.5708F));
        trim_detail.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(118, 188).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(7.6F, -7.4F, -18.85F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(121, 188).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(6.0F, -7.4F, -18.85F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(124, 188).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(4.4F, -7.4F, -18.85F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(158, 166).addBox(-0.2F, -0.8F, -0.2F, 0.4F, 1.6F, 0.4F, SWE), PartPose.offsetAndRotation(0.0F, -10.2F, -15.4F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(63, 188).addBox(-0.55F, -0.5F, -0.5F, 1.1F, 1.0F, 1.0F, NSWED), PartPose.offsetAndRotation(0.0F, -11.3F, -15.5F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(132, 182).addBox(3.6F, -21.2F, -10.5F, 4.8F, 0.7F, 1.1F, NSWED)
            .texOffs(254, 186).addBox(6.9F, -22.5F, -10.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(127, 188).addBox(4.7F, -22.5F, -10.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(58, 99).addBox(9.1F, -21.0F, -9.3F, 0.8F, 9.0F, 0.15F, NSWED)
            .texOffs(156, 182).addBox(-8.4F, -21.2F, -10.5F, 4.8F, 0.7F, 1.1F, NSWED)
            .texOffs(133, 188).addBox(-5.1F, -22.5F, -10.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(135, 188).addBox(-7.3F, -22.5F, -10.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(62, 99).addBox(-9.9F, -21.0F, -9.3F, 0.8F, 9.0F, 0.15F, NSWED), PartPose.offsetAndRotation(0.0F, 1.9153F, -2.1773F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(144, 182).addBox(3.6F, -21.2F, 2.5F, 4.8F, 0.7F, 1.1F, NSWED)
            .texOffs(129, 188).addBox(6.9F, -22.5F, 2.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(131, 188).addBox(4.7F, -22.5F, 2.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(60, 99).addBox(9.1F, -21.0F, 3.7F, 0.8F, 9.0F, 0.15F, CubeDeformation.NONE)
            .texOffs(168, 182).addBox(-8.4F, -21.2F, 2.5F, 4.8F, 0.7F, 1.1F, NSWED)
            .texOffs(137, 188).addBox(-5.1F, -22.5F, 2.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(139, 188).addBox(-7.3F, -22.5F, 2.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(64, 99).addBox(-9.9F, -21.0F, 3.7F, 0.8F, 9.0F, 0.15F, NSWED), PartPose.offsetAndRotation(0.0F, -0.7876F, -1.8932F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(111, 184).addBox(-2.0F, -0.65F, -0.2F, 4.0F, 1.3F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -31.2F, -14.0F, 0.1396F, 0.0F, 0.0F));
        PartDefinition axle_front = trim.addOrReplaceChild("axle_front", CubeListBuilder.create()
            .texOffs(115, 130).addBox(-1.6F, -7.5F, -22.5F, 3.2F, 3.0F, 3.0F, NSWEU)
            .texOffs(49, 185).addBox(6.7F, -7.0F, -21.8F, 1.6F, 0.4F, 1.6F, NWU)
            .texOffs(49, 185).addBox(-8.3F, -7.0F, -21.8F, 1.6F, 0.4F, 1.6F, NEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_front.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(49, 185).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWU), PartPose.offsetAndRotation(7.5F, -7.7F, -21.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(49, 185).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWDU), PartPose.offsetAndRotation(7.5F, -8.6F, -21.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(49, 185).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWU), PartPose.offsetAndRotation(7.5F, -9.5F, -21.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(49, 185).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NWEU), PartPose.offsetAndRotation(-7.5F, -7.7F, -21.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(49, 185).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NWEU), PartPose.offsetAndRotation(-7.5F, -8.6F, -21.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(49, 185).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NWU), PartPose.offsetAndRotation(-7.5F, -9.5F, -21.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(82, 158).addBox(-9.0F, -6.6F, -21.6F, 18.0F, 1.2F, 1.2F, NSDU), PartPose.ZERO);
        PartDefinition axle_rear = trim.addOrReplaceChild("axle_rear", CubeListBuilder.create()
            .texOffs(128, 130).addBox(-1.6F, -7.5F, 19.5F, 3.2F, 3.0F, 3.0F, CubeDeformation.NONE)
            .texOffs(49, 185).addBox(6.7F, -7.0F, 20.2F, 1.6F, 0.4F, 1.6F, SWD)
            .texOffs(49, 185).addBox(-8.3F, -7.0F, 20.2F, 1.6F, 0.4F, 1.6F, ED), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_rear.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(49, 185).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, SWD), PartPose.offsetAndRotation(7.5F, -7.7F, 21.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(49, 185).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, SWED), PartPose.offsetAndRotation(7.5F, -8.6F, 21.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(49, 185).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, SWED), PartPose.offsetAndRotation(7.5F, -9.5F, 21.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(49, 185).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NWED), PartPose.offsetAndRotation(-7.5F, -7.7F, 21.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(49, 185).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWED), PartPose.offsetAndRotation(-7.5F, -8.6F, 21.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(49, 185).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWED), PartPose.offsetAndRotation(-7.5F, -9.5F, 21.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(121, 160).addBox(-9.0F, -6.6F, 20.4F, 18.0F, 1.2F, 1.2F, SDU), PartPose.ZERO);
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(111, 154).addBox(1.1251F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(253, 188).addBox(1.2751F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 188).addBox(1.2751F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 188).addBox(1.2751F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 188).addBox(1.2751F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 188).addBox(1.2751F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offset(12.1F, 18.0F, -21.0F));
        wheel_fl.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(169, 76).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(1.95F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(193, 76).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-1.95F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0745F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.1576F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0745F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(1.1576F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0745F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(1.1576F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0745F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(1.1576F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0745F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(1.1576F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0745F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(1.1576F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0745F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.1576F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0745F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(1.1576F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0745F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.1576F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0745F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(1.1576F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0745F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(1.1576F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0745F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.1576F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(233, 108).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(1.3251F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(32, 109).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(0.9751F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(48, 109).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(0.2251F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(150, 166).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(1.6051F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-12.1F, 18.0F, -21.0F));
        wheel_fr.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(169, 76).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-1.95F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(193, 76).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(1.95F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0744F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.1576F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0744F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.1576F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0744F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.1576F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0744F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.1576F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0744F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.1576F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0744F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.1576F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0744F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.1576F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0744F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.1576F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0744F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.1576F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0744F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.1576F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0744F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.1576F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0744F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.1576F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(233, 108).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-1.3251F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(32, 109).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-0.9751F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(48, 109).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-0.2251F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(111, 154).addBox(1.1251F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(253, 188).addBox(1.2751F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 188).addBox(1.2751F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 188).addBox(1.2751F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 188).addBox(1.2751F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 188).addBox(1.2751F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(150, 166).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(-1.6051F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(111, 154).addBox(1.1251F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(253, 188).addBox(1.2751F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 188).addBox(1.2751F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 188).addBox(1.2751F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 188).addBox(1.2751F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 188).addBox(1.2751F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offset(12.1F, 18.0F, 21.0F));
        wheel_rl.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(169, 76).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(1.95F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(193, 76).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-1.95F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0745F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.1576F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0745F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(1.1576F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0745F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(1.1576F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0745F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(1.1576F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0745F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(1.1576F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0745F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(1.1576F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0745F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.1576F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0745F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(1.1576F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0745F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.1576F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0745F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(1.1576F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0745F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(1.1576F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0745F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.1576F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(233, 108).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(1.3251F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(32, 109).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(0.9751F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(48, 109).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(0.2251F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(150, 166).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(1.6051F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-12.1F, 18.0F, 21.0F));
        wheel_rr.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(221, 145).addBox(-1.1935F, -1.65F, -6.0F, 2.3869F, 3.3F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(169, 76).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-1.95F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(193, 76).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(1.95F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0744F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.1576F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0744F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.1576F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0744F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.1576F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0744F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.1576F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0744F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.1576F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0744F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.1576F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0744F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.1576F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0744F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.1576F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0744F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.1576F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0744F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.1576F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0744F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.1576F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(232, 163).addBox(-1.0744F, -0.9124F, -4.01F, 2.149F, 1.8249F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.1576F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(233, 108).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-1.3251F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(32, 109).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-0.9751F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(48, 109).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-0.2251F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(111, 154).addBox(1.1251F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(253, 188).addBox(1.2751F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 188).addBox(1.2751F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 188).addBox(1.2751F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 188).addBox(1.2751F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 188).addBox(1.2751F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(150, 166).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(-1.6051F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(99, 154).addBox(-9.3F, -11.5F, -33.9F, 2.0F, 2.3F, 0.8F, NWEDU)
            .texOffs(105, 154).addBox(7.3F, -11.5F, -33.9F, 2.0F, 2.3F, 0.8F, NWEDU)
            .texOffs(231, 123).addBox(-12.2F, -17.2F, 33.8F, 2.2F, 5.8F, 0.9F, CubeDeformation.NONE)
            .texOffs(238, 123).addBox(10.0F, -17.2F, 33.8F, 2.2F, 5.8F, 0.9F, CubeDeformation.NONE)
            .texOffs(94, 188).addBox(-11.95F, -15.344F, 34.5F, 1.7F, 1.508F, 0.3F, SE)
            .texOffs(98, 188).addBox(10.25F, -15.344F, 34.5F, 1.7F, 1.508F, 0.3F, SE)
            .texOffs(102, 188).addBox(-11.95F, -13.372F, 34.5F, 1.7F, 1.682F, 0.3F, SE)
            .texOffs(106, 188).addBox(10.25F, -13.372F, 34.5F, 1.7F, 1.682F, 0.3F, SE)
            .texOffs(78, 161).addBox(3.4F, -18.9F, -19.65F, 5.2F, 2.4F, 0.4F, SWE)
            .texOffs(0, 154).addBox(-2.3F, -18.5F, -20.0F, 4.6F, 2.9F, 0.5F, NSWED), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(238, 163).addBox(-1.3165F, -1.1931F, 0.0F, 2.7469F, 2.4161F, 0.0F, N), PartPose.offsetAndRotation(12.23F, -10.7165F, -32.5559F, 0.0629F, -0.6746F, -0.2639F));
        lights.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(244, 163).addBox(-1.4304F, -1.1931F, 0.0F, 2.7469F, 2.4161F, 0.0F, N), PartPose.offsetAndRotation(-12.23F, -10.7165F, -32.5559F, 0.0629F, 0.6746F, 0.2639F));
        lights.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(190, 163).addBox(-1.6057F, -1.149F, 0.0F, 3.2434F, 2.3917F, 0.0F, N), PartPose.offsetAndRotation(13.5662F, -11.8179F, -29.2309F, 1.0915F, -1.229F, -1.2061F));
        lights.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(204, 163).addBox(-1.6377F, -1.149F, 0.0F, 3.2434F, 2.3917F, 0.0F, N), PartPose.offsetAndRotation(-13.5662F, -11.8179F, -29.2309F, 1.0915F, 1.229F, 1.2061F));
        lights.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(134, 163).addBox(-2.4512F, -1.1045F, 0.0F, 4.9038F, 2.2118F, 0.0F, N), PartPose.offsetAndRotation(13.6412F, -13.9289F, 31.9162F, 1.6607F, -0.0006F, -1.6137F));
        lights.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(144, 163).addBox(-2.4526F, -1.1045F, 0.0F, 4.9038F, 2.2118F, 0.0F, N), PartPose.offsetAndRotation(-13.6412F, -13.9289F, 31.9162F, 1.6607F, 0.0006F, 1.6137F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(90, 164).addBox(-10.1F, -6.4F, -33.85F, 1.2F, 1.2F, 0.85F, NWEDU)
            .texOffs(95, 164).addBox(8.9F, -6.4F, -33.85F, 1.2F, 1.2F, 0.85F, NWEDU)
            .texOffs(100, 164).addBox(-10.9F, -11.2F, -33.85F, 1.45F, 2.0F, 0.75F, NWEDU)
            .texOffs(105, 164).addBox(9.45F, -11.2F, -33.85F, 1.45F, 2.0F, 0.75F, NWEDU)
            .texOffs(120, 182).addBox(-2.6F, -33.1F, 30.2F, 5.2F, 0.5F, 0.7F, NSWEU)
            .texOffs(110, 188).addBox(17.2F, -17.1F, -19.05F, 0.7F, 0.6F, 1.1F, NEDU)
            .texOffs(114, 188).addBox(-17.9F, -17.1F, -19.05F, 0.7F, 0.6F, 1.1F, NWDU), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(18, 187).addBox(-1.403F, -0.5061F, 0.0F, 2.7681F, 1.0133F, 0.0F, N), PartPose.offsetAndRotation(13.3342F, -11.1162F, -31.131F, -1.4152F, 0.0005F, 1.4691F));
        lights_detail.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(24, 187).addBox(-1.3651F, -0.5061F, 0.0F, 2.7681F, 1.0133F, 0.0F, N), PartPose.offsetAndRotation(-13.3342F, -11.1162F, -31.131F, -1.4152F, -0.0005F, -1.4691F));
        lights_detail.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(80, 191).addBox(-1.1079F, -0.3819F, 0.0F, 2.2185F, 0.7414F, 0.0F, N), PartPose.offsetAndRotation(13.337F, -16.7103F, 31.9137F, -2.9348F, -1.493F, 2.4146F));
        lights_detail.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(85, 191).addBox(-1.1106F, -0.3819F, 0.0F, 2.2185F, 0.7414F, 0.0F, N), PartPose.offsetAndRotation(-13.337F, -16.7103F, 31.9137F, -2.9348F, 1.493F, -2.4146F));
        lights_detail.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(81, 184).addBox(-2.2915F, -0.7144F, 0.0F, 4.5818F, 1.4114F, 0.0F, N), PartPose.offsetAndRotation(13.0942F, -13.7138F, 33.6605F, 2.2321F, -0.003F, -1.6116F));
        lights_detail.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(91, 184).addBox(-2.2903F, -0.7144F, 0.0F, 4.5818F, 1.4114F, 0.0F, N), PartPose.offsetAndRotation(-13.0942F, -13.7138F, 33.6605F, 2.2321F, 0.003F, 1.6116F));
        lights_detail.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(116, 191).addBox(-0.8006F, -0.4512F, 0.0F, 1.6128F, 0.9072F, 0.0F, N), PartPose.offsetAndRotation(12.8168F, -16.4634F, 33.6606F, 2.8835F, -0.8825F, 3.0729F));
        lights_detail.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(120, 191).addBox(-0.8122F, -0.4512F, 0.0F, 1.6128F, 0.9072F, 0.0F, N), PartPose.offsetAndRotation(-12.8168F, -16.4634F, 33.6606F, 2.8835F, 0.8825F, -3.0729F));
    }

    private static void signalL(PartDefinition root) {
        PartDefinition signal_l = root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(0, 164).addBox(10.12F, -15.474F, 34.37F, 1.96F, 1.768F, 0.56F, CubeDeformation.NONE)
            .texOffs(115, 166).addBox(17.07F, -17.23F, -19.18F, 0.96F, 0.86F, 1.36F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        signal_l.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(197, 163).addBox(-1.6057F, -1.1491F, 0.0F, 3.2434F, 2.3917F, 0.0F, N), PartPose.offsetAndRotation(13.6646F, -11.8268F, -29.2464F, 1.0915F, -1.229F, -1.2061F));
    }

    private static void signalR(PartDefinition root) {
        PartDefinition signal_r = root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(250, 163).addBox(-12.08F, -15.474F, 34.37F, 1.96F, 1.768F, 0.56F, CubeDeformation.NONE)
            .texOffs(120, 166).addBox(-18.03F, -17.23F, -19.18F, 0.96F, 0.86F, 1.36F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        signal_r.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(211, 163).addBox(-1.6377F, -1.1491F, 0.0F, 3.2434F, 2.3917F, 0.0F, N), PartPose.offsetAndRotation(-13.6646F, -11.8268F, -29.2464F, 1.0915F, 1.229F, 1.2061F));
    }
}
