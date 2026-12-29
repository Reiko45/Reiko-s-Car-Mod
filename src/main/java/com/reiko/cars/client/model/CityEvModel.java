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
 * City EV: the same model as {@code blockbench/city_ev.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/city_ev.png}, by {@code tools/models/build.py city_ev}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class CityEvModel {
    private static final Set<Direction> ED = EnumSet.of(Direction.EAST, Direction.DOWN);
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
    private static final Set<Direction> S = EnumSet.of(Direction.SOUTH);
    private static final Set<Direction> SD = EnumSet.of(Direction.SOUTH, Direction.DOWN);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SED = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWD = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> SWE = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> SWED = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> W = EnumSet.of(Direction.WEST);

    private CityEvModel() {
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
        signalR(root);
        signalL(root);
        return LayerDefinition.create(mesh, 256, 128);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(73, 79).addBox(-10.2F, -7.4F, -22.0F, 20.4F, 3.2F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(96, 104).addBox(-1.452F, -0.7904F, 0.0F, 2.9904F, 1.5157F, 0.0F, N), PartPose.offsetAndRotation(-10.05F, -3.55F, -21.3F, 0.3314F, 0.6436F, -0.0849F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(102, 104).addBox(-1.5385F, -0.7904F, 0.0F, 2.9904F, 1.5157F, 0.0F, N), PartPose.offsetAndRotation(10.05F, -3.55F, -21.3F, 0.3314F, -0.6436F, 0.0849F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(220, 89).addBox(-2.179F, -1.1677F, 0.0F, 4.0681F, 2.2673F, 0.0F, N), PartPose.offsetAndRotation(-10.775F, -5.95F, -21.3F, 0.694F, -0.0123F, 1.4297F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(229, 89).addBox(-1.8891F, -1.1677F, 0.0F, 4.0681F, 2.2673F, 0.0F, N), PartPose.offsetAndRotation(10.775F, -5.95F, -21.3F, 0.694F, 0.0123F, -1.4297F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(238, 89).addBox(-1.9368F, -1.1103F, 0.0F, 4.2762F, 2.2348F, 0.0F, N), PartPose.offsetAndRotation(-10.925F, -9.4F, -21.3F, -0.6835F, 0.0026F, -1.4942F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(247, 89).addBox(-2.3394F, -1.1103F, 0.0F, 4.2762F, 2.2348F, 0.0F, N), PartPose.offsetAndRotation(10.925F, -9.4F, -21.3F, -0.6835F, -0.0026F, 1.4942F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(36, 104).addBox(-1.901F, -0.9207F, 0.0F, 3.8123F, 1.7632F, 0.0F, N), PartPose.offsetAndRotation(-11.4375F, -3.45F, -18.8F, 0.2703F, 1.3373F, -0.1994F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(44, 104).addBox(-1.9113F, -0.9207F, 0.0F, 3.8123F, 1.7632F, 0.0F, N), PartPose.offsetAndRotation(11.4375F, -3.45F, -18.8F, 0.2703F, -1.3373F, 0.1994F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(227, 74).addBox(-1.8674F, -2.0466F, 0.0F, 3.7588F, 4.0052F, 0.0F, N), PartPose.offsetAndRotation(-12.0125F, -6.15F, -18.8F, 0.1108F, 1.3743F, 0.0171F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(235, 74).addBox(-1.8914F, -2.0466F, 0.0F, 3.7588F, 4.0052F, 0.0F, N), PartPose.offsetAndRotation(12.0125F, -6.15F, -18.8F, 0.1108F, -1.3743F, -0.0171F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(116, 83).addBox(-2.1323F, -1.8259F, 0.0F, 4.5657F, 3.652F, 0.0F, N), PartPose.offsetAndRotation(-12.0375F, -10.15F, -18.8F, -1.4022F, 0.0F, -1.4917F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(126, 83).addBox(-2.4334F, -1.8259F, 0.0F, 4.5657F, 3.652F, 0.0F, N), PartPose.offsetAndRotation(12.0375F, -10.15F, -18.8F, -1.4022F, 0.0F, 1.4917F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(175, 74).addBox(-2.6634F, -2.3381F, 0.0F, 5.2889F, 4.973F, 0.0F, N), PartPose.offsetAndRotation(-12.375F, -10.55F, -14.65F, 1.3655F, 1.4431F, 1.4415F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(186, 74).addBox(-2.6255F, -2.3381F, 0.0F, 5.2889F, 4.973F, 0.0F, N), PartPose.offsetAndRotation(12.375F, -10.55F, -14.65F, 1.3655F, -1.4431F, -1.4415F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(212, 98).addBox(-5.05F, -0.8835F, 0.0F, 10.1F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(-11.975F, -3.4F, -7.15F, 0.4383F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(233, 98).addBox(-5.05F, -0.8835F, 0.0F, 10.1F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(11.975F, -3.4F, -7.15F, 0.4383F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(198, 69).addBox(-5.05F, -2.0039F, 0.0F, 10.1F, 4.0078F, 0.0F, N), PartPose.offsetAndRotation(-12.475F, -6.2F, -7.15F, 0.0624F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(219, 69).addBox(-5.05F, -2.0039F, 0.0F, 10.1F, 4.0078F, 0.0F, N), PartPose.offsetAndRotation(12.475F, -6.2F, -7.15F, 0.0624F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(208, 58).addBox(-5.0995F, -2.4558F, 0.0F, 10.197F, 5.0113F, 0.0F, N), PartPose.offsetAndRotation(-12.425F, -10.65F, -7.15F, 1.5351F, 1.551F, 1.6064F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(229, 58).addBox(-5.0975F, -2.4558F, 0.0F, 10.197F, 5.0113F, 0.0F, N), PartPose.offsetAndRotation(12.425F, -10.65F, -7.15F, 1.5351F, -1.551F, -1.6064F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(42, 100).addBox(-5.05F, -0.8835F, 0.0F, 10.1F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(-11.975F, -3.4F, 2.95F, 0.4383F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(63, 100).addBox(-5.05F, -0.8835F, 0.0F, 10.1F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(11.975F, -3.4F, 2.95F, 0.4383F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(23, 70).addBox(-5.05F, -2.0039F, 0.0F, 10.1F, 4.0078F, 0.0F, N), PartPose.offsetAndRotation(-12.475F, -6.2F, 2.95F, 0.0624F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(44, 70).addBox(-5.05F, -2.0039F, 0.0F, 10.1F, 4.0078F, 0.0F, N), PartPose.offsetAndRotation(12.475F, -6.2F, 2.95F, 0.0624F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(60, 59).addBox(-5.1015F, -2.5555F, 0.0F, 10.201F, 5.2107F, 0.0F, N), PartPose.offsetAndRotation(-12.425F, -10.75F, 2.95F, 1.5365F, 1.551F, 1.605F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(81, 59).addBox(-5.0995F, -2.5555F, 0.0F, 10.201F, 5.2107F, 0.0F, N), PartPose.offsetAndRotation(12.425F, -10.75F, 2.95F, 1.5365F, -1.551F, -1.605F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(42, 102).addBox(-3.0F, -0.8835F, 0.0F, 6.0F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(-11.975F, -3.4F, 11.0F, 0.4383F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(54, 102).addBox(-3.0F, -0.8835F, 0.0F, 6.0F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(11.975F, -3.4F, 11.0F, 0.4383F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(112, 70).addBox(-3.2289F, -2.143F, 0.0F, 6.428F, 4.584F, 0.0F, N), PartPose.offsetAndRotation(-12.475F, -6.35F, 11.0F, 1.6F, 1.4713F, 1.5418F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(0, 73).addBox(-3.1991F, -2.143F, 0.0F, 6.428F, 4.584F, 0.0F, N), PartPose.offsetAndRotation(12.475F, -6.35F, 11.0F, 1.6F, -1.4713F, -1.5418F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(102, 59).addBox(-3.2737F, -2.593F, 0.0F, 6.5473F, 5.186F, 0.0F, N), PartPose.offsetAndRotation(-12.425F, -11.1F, 11.0F, 1.5033F, 1.4711F, 1.5708F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(116, 59).addBox(-3.2737F, -2.593F, 0.0F, 6.5473F, 5.186F, 0.0F, N), PartPose.offsetAndRotation(12.425F, -11.1F, 11.0F, 1.5033F, -1.4711F, -1.5708F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(125, 74).addBox(-3.0606F, -2.2037F, 0.0F, 6.2098F, 4.4061F, 0.0F, N), PartPose.offsetAndRotation(-12.325F, -11.35F, 16.2F, 1.6175F, -0.0002F, 1.6321F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(138, 74).addBox(-3.1492F, -2.2037F, 0.0F, 6.2098F, 4.4061F, 0.0F, N), PartPose.offsetAndRotation(12.325F, -11.35F, 16.2F, 1.6175F, 0.0002F, -1.6321F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(120, 104).addBox(-1.3578F, -0.898F, 0.0F, 2.7232F, 1.7845F, 0.0F, N), PartPose.offsetAndRotation(-11.3875F, -3.7F, 19.6F, 2.9596F, 1.1839F, 2.4943F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(126, 104).addBox(-1.3653F, -0.898F, 0.0F, 2.7232F, 1.7845F, 0.0F, N), PartPose.offsetAndRotation(11.3875F, -3.7F, 19.6F, 2.9596F, -1.1839F, -2.4943F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(200, 89).addBox(-2.3136F, -1.2504F, 0.0F, 4.7384F, 2.5318F, 0.0F, N), PartPose.offsetAndRotation(-11.9625F, -6.55F, 19.6F, -1.8493F, 0.0072F, -1.6641F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(210, 89).addBox(-2.4248F, -1.2504F, 0.0F, 4.7384F, 2.5318F, 0.0F, N), PartPose.offsetAndRotation(11.9625F, -6.55F, 19.6F, -1.8493F, -0.0072F, 1.6641F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(243, 83).addBox(-2.9917F, -1.2221F, 0.0F, 6.2099F, 2.4459F, 0.0F, N), PartPose.offsetAndRotation(-11.9875F, -11.4F, 19.6F, 1.7612F, -0.0003F, 1.6287F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(238, 86).addBox(-3.2182F, -1.2221F, 0.0F, 6.2099F, 2.4459F, 0.0F, N), PartPose.offsetAndRotation(11.9875F, -11.4F, 19.6F, 1.7612F, 0.0003F, -1.6287F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(186, 106).addBox(-1.2546F, -0.8207F, 0.0F, 2.4725F, 1.5485F, 0.0F, N), PartPose.offsetAndRotation(-11.4125F, -14.8F, 19.6F, -2.9531F, 1.4104F, -2.3484F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(191, 106).addBox(-1.2179F, -0.8207F, 0.0F, 2.4725F, 1.5485F, 0.0F, N), PartPose.offsetAndRotation(11.4125F, -14.8F, 19.6F, -2.9531F, -1.4104F, 2.3484F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(196, 106).addBox(-1.0811F, -0.9316F, 0.0F, 2.1415F, 1.7703F, 0.0F, N), PartPose.offsetAndRotation(-10.3F, -4.15F, 21.4F, -3.0012F, 0.7055F, 2.8663F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(201, 106).addBox(-1.0604F, -0.9316F, 0.0F, 2.1415F, 1.7703F, 0.0F, N), PartPose.offsetAndRotation(10.3F, -4.15F, 21.4F, -3.0012F, -0.7055F, -2.8663F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(9, 103).addBox(-2.0846F, -0.95F, 0.0F, 4.2295F, 1.854F, 0.0F, N), PartPose.offsetAndRotation(-10.975F, -6.95F, 21.4F, -2.4155F, -0.0074F, -1.6958F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(18, 103).addBox(-2.1449F, -0.95F, 0.0F, 4.2295F, 1.854F, 0.0F, N), PartPose.offsetAndRotation(10.975F, -6.95F, 21.4F, -2.4155F, 0.0074F, 1.6958F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(66, 102).addBox(-2.5654F, -0.8881F, 0.0F, 5.009F, 1.7851F, 0.0F, N), PartPose.offsetAndRotation(-11.1F, -11.4F, 21.4F, 2.4F, -0.0012F, 1.6319F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(77, 102).addBox(-2.4436F, -0.8881F, 0.0F, 5.009F, 1.7851F, 0.0F, N), PartPose.offsetAndRotation(11.1F, -11.4F, 21.4F, 2.4F, 0.0012F, -1.6319F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(252, 104).addBox(-0.9687F, -0.7374F, 0.0F, 1.9059F, 1.5645F, 0.0F, N), PartPose.offsetAndRotation(-10.6F, -14.45F, 21.4F, 3.1007F, 0.7142F, -2.7101F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(246, 106).addBox(-0.9371F, -0.7374F, 0.0F, 1.9059F, 1.5645F, 0.0F, N), PartPose.offsetAndRotation(10.6F, -14.45F, 21.4F, 3.1007F, -0.7142F, 2.7101F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(0, 68).addBox(-5.7089F, -2.2092F, 0.0F, 11.3178F, 4.4181F, 0.0F, N), PartPose.offsetAndRotation(-5.6F, -15.375F, 16.2F, -1.4809F, 0.0F, -0.0312F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(131, 69).addBox(-5.6089F, -2.2092F, 0.0F, 11.3178F, 4.4181F, 0.0F, N), PartPose.offsetAndRotation(5.6F, -15.375F, 16.2F, -1.4809F, 0.0F, 0.0312F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(142, 89).addBox(-5.6031F, -1.2003F, 0.0F, 11.1071F, 2.4004F, 0.0F, N), PartPose.offsetAndRotation(-5.5F, -15.5875F, 19.6F, -1.5618F, 0.0F, -0.0341F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(165, 89).addBox(-5.504F, -1.2003F, 0.0F, 11.1071F, 2.4004F, 0.0F, N), PartPose.offsetAndRotation(5.5F, -15.5875F, 19.6F, -1.5618F, 0.0F, 0.0341F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(30, 79).addBox(-10.6F, -2.0F, 0.0F, 21.2F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -7.0F, 22.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(42, 65).addBox(-10.6F, -2.3F, 0.0F, 21.2F, 4.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -11.3F, 22.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(0, 45).addBox(-7.7829F, -2.8342F, 0.0F, 17.2612F, 9.8682F, 0.0F, N), PartPose.offsetAndRotation(10.9794F, -18.8926F, -7.6267F, 1.5708F, -0.4871F, -1.717F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(35, 45).addBox(-9.4783F, -2.8342F, 0.0F, 17.2612F, 9.8682F, 0.0F, N), PartPose.offsetAndRotation(-10.9794F, -18.8926F, -7.6267F, 1.5708F, 0.4871F, 1.717F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(186, 28).addBox(-6.4943F, -5.4667F, 0.0F, 13.2786F, 10.9333F, 0.0F, N), PartPose.offsetAndRotation(10.761F, -20.375F, 3.0F, -1.5708F, 0.0F, 1.4246F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(43, 33).addBox(-6.4944F, -5.4667F, 0.0F, 13.2786F, 10.9333F, 0.0F, N), PartPose.offsetAndRotation(-10.761F, -20.375F, 3.0F, 1.5708F, 0.0F, 1.717F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(124, 28).addBox(-8.7841F, -3.426F, 0.0F, 15.3114F, 10.7069F, 0.0F, N), PartPose.offsetAndRotation(10.8623F, -19.6874F, 14.0667F, -1.5708F, -0.3923F, 1.4246F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(155, 28).addBox(-6.5273F, -3.426F, 0.0F, 15.3114F, 10.7069F, 0.0F, N), PartPose.offsetAndRotation(-10.8623F, -19.6874F, 14.0667F, -1.5708F, 0.3923F, -1.4246F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(36, 87).addBox(-7.203F, -1.4353F, 0.0F, 14.4059F, 2.8705F, 0.0F, N), PartPose.offsetAndRotation(10.25F, -20.45F, -10.0F, 0.0F, 0.4916F, 1.5708F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(65, 87).addBox(-7.203F, -1.4353F, 0.0F, 14.4059F, 2.8705F, 0.0F, N), PartPose.offsetAndRotation(-10.25F, -20.45F, -10.0F, 0.0F, 0.4916F, 1.5708F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(94, 87).addBox(-5.9615F, -1.3101F, 0.0F, 11.9231F, 2.6202F, 0.0F, N), PartPose.offsetAndRotation(10.1248F, -21.3F, 17.1F, -3.1416F, -0.3961F, 1.5708F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(118, 87).addBox(-5.9615F, -1.3101F, 0.0F, 11.9231F, 2.6202F, 0.0F, N), PartPose.offsetAndRotation(-10.1248F, -21.3F, 17.1F, -3.1416F, -0.3961F, 1.5708F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(217, 92).addBox(-9.6F, -4.2F, -22.0F, 19.2F, 1.2F, 0.0F, N)
            .texOffs(0, 93).addBox(-10.0F, -11.6F, -22.0F, 20.0F, 1.2F, 0.0F, N)
            .texOffs(44, 109).addBox(-9.2F, -12.0F, -22.0F, 18.4F, 0.4F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(108, 104).addBox(-1.3102F, -0.7361F, 0.0F, 2.6478F, 1.4336F, 0.0F, N), PartPose.offsetAndRotation(-10.4F, -11.675F, -21.3F, 0.0621F, 0.5886F, 0.7193F));
        body_detail.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(114, 104).addBox(-1.3376F, -0.7361F, 0.0F, 2.6478F, 1.4336F, 0.0F, N), PartPose.offsetAndRotation(10.4F, -11.675F, -21.3F, 0.0621F, -0.5886F, -0.7193F));
        body_detail.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(52, 104).addBox(-1.8922F, -0.6927F, 0.0F, 3.8041F, 1.3744F, 0.0F, N), PartPose.offsetAndRotation(-11.4375F, -12.725F, -18.8F, 0.2914F, 1.3299F, 0.9943F));
        body_detail.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(60, 104).addBox(-1.9119F, -0.6927F, 0.0F, 3.8041F, 1.3744F, 0.0F, N), PartPose.offsetAndRotation(11.4375F, -12.725F, -18.8F, 0.2914F, -1.3299F, -0.9943F));
        body_detail.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(185, 102).addBox(-2.4229F, -0.6876F, 0.0F, 4.8458F, 1.3752F, 0.0F, N), PartPose.offsetAndRotation(-11.725F, -13.4F, -14.65F, 0.6419F, 1.4421F, 1.4056F));
        body_detail.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(195, 102).addBox(-2.4229F, -0.6876F, 0.0F, 4.8458F, 1.3752F, 0.0F, N), PartPose.offsetAndRotation(11.725F, -13.4F, -14.65F, 0.6419F, -1.4421F, -1.4056F));
        body_detail.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(240, 108).addBox(-2.556F, -0.0501F, 0.0F, 5.0122F, 0.1007F, 0.0F, N), PartPose.offsetAndRotation(-12.425F, -10.65F, -12.25F, 1.6419F, -0.0001F, 1.6421F));
        body_detail.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(135, 109).addBox(-2.4562F, -0.0501F, 0.0F, 5.0122F, 0.1007F, 0.0F, N), PartPose.offsetAndRotation(12.425F, -10.65F, -12.25F, 1.6419F, 0.0001F, -1.6421F));
        body_detail.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(196, 109).addBox(-0.7622F, -0.0851F, 0.0F, 1.5243F, 0.1702F, 0.0F, N), PartPose.offsetAndRotation(-11.775F, -13.6F, -12.25F, 2.5137F, 0.0F, 2.3306F));
        body_detail.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(200, 109).addBox(-0.7622F, -0.0851F, 0.0F, 1.5243F, 0.1702F, 0.0F, N), PartPose.offsetAndRotation(11.775F, -13.6F, -12.25F, 2.5137F, 0.0F, -2.3306F));
        body_detail.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(0, 99).addBox(-5.0609F, -0.6896F, 0.0F, 10.1218F, 1.3792F, 0.0F, N), PartPose.offsetAndRotation(-11.775F, -13.6F, -7.15F, 0.8109F, 1.551F, 1.5708F));
        body_detail.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(21, 99).addBox(-5.0609F, -0.6896F, 0.0F, 10.1218F, 1.3792F, 0.0F, N), PartPose.offsetAndRotation(11.775F, -13.6F, -7.15F, 0.8109F, -1.551F, -1.5708F));
        body_detail.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(84, 100).addBox(-5.0609F, -0.6896F, 0.0F, 10.1218F, 1.3792F, 0.0F, N), PartPose.offsetAndRotation(-11.775F, -13.8F, 2.95F, 0.8109F, 1.551F, 1.5708F));
        body_detail.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(105, 100).addBox(-5.0609F, -0.6896F, 0.0F, 10.1218F, 1.3792F, 0.0F, N), PartPose.offsetAndRotation(11.775F, -13.8F, 2.95F, 0.8109F, -1.551F, -1.5708F));
        body_detail.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(16, 101).addBox(-3.0647F, -0.6879F, 0.0F, 6.1294F, 1.3757F, 0.0F, N), PartPose.offsetAndRotation(-11.775F, -14.2F, 11.0F, 0.8085F, 1.4711F, 1.5708F));
        body_detail.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(29, 101).addBox(-3.0647F, -0.6879F, 0.0F, 6.1294F, 1.3757F, 0.0F, N), PartPose.offsetAndRotation(11.775F, -14.2F, 11.0F, 0.8085F, -1.4711F, -1.5708F));
        body_detail.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(205, 102).addBox(-2.278F, -0.6864F, 0.0F, 4.5561F, 1.3728F, 0.0F, N), PartPose.offsetAndRotation(-11.675F, -14.7F, 16.2F, 1.2732F, 1.4695F, 2.0344F));
        body_detail.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(215, 102).addBox(-2.278F, -0.6864F, 0.0F, 4.5561F, 1.3728F, 0.0F, N), PartPose.offsetAndRotation(11.675F, -14.7F, 16.2F, 1.2732F, -1.4695F, -2.0344F));
        body_detail.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(168, 98).addBox(-5.1399F, -0.6761F, 0.0F, 10.9073F, 1.3633F, 0.0F, N), PartPose.offsetAndRotation(-5.125F, -15.3F, 21.4F, 2.0509F, 0.001F, 3.1031F));
        body_detail.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(190, 98).addBox(-5.7674F, -0.6761F, 0.0F, 10.9073F, 1.3633F, 0.0F, N), PartPose.offsetAndRotation(5.125F, -15.3F, 21.4F, 2.0509F, -0.001F, -3.1031F));
        body_detail.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(175, 92).addBox(-10.3F, -0.6F, 0.0F, 20.6F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -14.2F, 22.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(201, 108).addBox(-9.6F, -0.2667F, 0.0F, 19.2F, 0.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -14.9333F, 22.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(62, 96).addBox(-7.2634F, -0.3F, -0.3F, 14.5268F, 0.6F, 0.6F, NSWED), PartPose.offsetAndRotation(10.57F, -20.45F, -10.0F, 1.266F, 0.4871F, 1.4246F));
        body_detail.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(93, 96).addBox(-7.2634F, -0.3F, -0.3F, 14.5268F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.57F, -20.45F, -10.0F, 1.8756F, 0.4871F, 1.717F));
        body_detail.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(26, 97).addBox(-6.0163F, -0.3F, -0.3F, 12.0327F, 0.6F, 0.6F, NWEDU), PartPose.offsetAndRotation(10.4448F, -21.3F, 17.1F, -1.5708F, -0.3923F, 1.4246F));
        body_detail.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(52, 98).addBox(-6.0163F, -0.3F, -0.3F, 12.0327F, 0.6F, 0.6F, SWEDU), PartPose.offsetAndRotation(-10.4448F, -21.3F, 17.1F, -1.5708F, -0.3923F, 1.717F));
        body_detail.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(156, 104).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSWDU), PartPose.offsetAndRotation(12.3F, -5.0F, -14.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(162, 104).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.3F, -5.0F, -14.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(168, 104).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.3F, -5.0F, -14.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(174, 104).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.3F, -5.0F, -14.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(180, 104).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.3F, -5.0F, -14.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(186, 104).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.3F, -5.0F, -14.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(192, 104).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.3F, -5.0F, -14.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(198, 104).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.3F, -5.0F, -14.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(204, 104).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.3F, -5.0F, -14.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(210, 104).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.3F, -5.0F, -14.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(216, 104).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSEDU), PartPose.offsetAndRotation(12.3F, -5.0F, -14.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(222, 104).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSWDU), PartPose.offsetAndRotation(-12.3F, -5.0F, -14.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(228, 104).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.3F, -5.0F, -14.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(234, 104).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.3F, -5.0F, -14.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(240, 104).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.3F, -5.0F, -14.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(246, 104).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.3F, -5.0F, -14.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.3F, -5.0F, -14.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(6, 105).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.3F, -5.0F, -14.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(12, 105).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.3F, -5.0F, -14.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(18, 105).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.3F, -5.0F, -14.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(24, 105).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.3F, -5.0F, -14.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(30, 105).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSEDU), PartPose.offsetAndRotation(-12.3F, -5.0F, -14.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(36, 106).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSWDU), PartPose.offsetAndRotation(12.3F, -5.0F, 14.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(42, 106).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.3F, -5.0F, 14.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(48, 106).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.3F, -5.0F, 14.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(54, 106).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NDU), PartPose.offsetAndRotation(12.3F, -5.0F, 14.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(60, 106).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NDU), PartPose.offsetAndRotation(12.3F, -5.0F, 14.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(66, 106).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NDU), PartPose.offsetAndRotation(12.3F, -5.0F, 14.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(72, 106).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NDU), PartPose.offsetAndRotation(12.3F, -5.0F, 14.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(78, 106).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NDU), PartPose.offsetAndRotation(12.3F, -5.0F, 14.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(84, 106).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.3F, -5.0F, 14.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(90, 106).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.3F, -5.0F, 14.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(96, 106).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSEDU), PartPose.offsetAndRotation(12.3F, -5.0F, 14.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(102, 106).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSWDU), PartPose.offsetAndRotation(-12.3F, -5.0F, 14.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(108, 106).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.3F, -5.0F, 14.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(114, 106).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.3F, -5.0F, 14.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(120, 106).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.3F, -5.0F, 14.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(126, 106).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, SDU), PartPose.offsetAndRotation(-12.3F, -5.0F, 14.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(132, 106).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, SDU), PartPose.offsetAndRotation(-12.3F, -5.0F, 14.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(138, 106).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, SDU), PartPose.offsetAndRotation(-12.3F, -5.0F, 14.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(144, 106).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.3F, -5.0F, 14.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(150, 106).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.3F, -5.0F, 14.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(156, 106).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.3F, -5.0F, 14.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(162, 106).addBox(-1.0111F, -6.45F, -0.45F, 2.0222F, 0.6F, 0.9F, NSEDU), PartPose.offsetAndRotation(-12.3F, -5.0F, 14.0F, -1.5708F, -0.0159F, 1.5708F));
        PartDefinition hood = body.addOrReplaceChild("hood", CubeListBuilder.create(), PartPose.offset(0.0F, -14.5508F, -12.2999F));
        hood.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(124, 98).addBox(-5.7794F, -0.9651F, 0.0F, 10.8074F, 1.9506F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, 2.1008F, -9.0001F, -0.8107F, 0.0015F, -0.0386F));
        hood.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(146, 98).addBox(-5.028F, -0.9651F, 0.0F, 10.8074F, 1.9506F, 0.0F, N), PartPose.offsetAndRotation(5.0F, 2.1008F, -9.0001F, -0.8107F, -0.0015F, 0.0386F));
        hood.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(0, 78).addBox(-5.6921F, -1.8319F, 0.0F, 11.2054F, 3.6696F, 0.0F, N), PartPose.offsetAndRotation(-5.5F, 1.1133F, -6.5001F, -1.3837F, 0.0005F, -0.034F));
        hood.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(187, 79).addBox(-5.5133F, -1.8319F, 0.0F, 11.2054F, 3.6696F, 0.0F, N), PartPose.offsetAndRotation(5.5F, 1.1133F, -6.5001F, -1.3837F, -0.0005F, 0.034F));
        hood.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(85, 65).addBox(-5.6684F, -2.3692F, 0.0F, 11.3054F, 4.7385F, 0.0F, N), PartPose.offsetAndRotation(-5.625F, 0.4758F, -2.3501F, -1.4436F, 0.0F, -0.0311F));
        hood.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(108, 65).addBox(-5.637F, -2.3692F, 0.0F, 11.3054F, 4.7385F, 0.0F, N), PartPose.offsetAndRotation(5.625F, 0.4758F, -2.3501F, -1.4436F, 0.0F, 0.0311F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(154, 69).addBox(0.0F, -10.6F, -22.35F, 9.6F, 3.6F, 0.95F, NSEDU)
            .texOffs(176, 69).addBox(-9.6F, -10.6F, -22.35F, 9.6F, 3.6F, 0.95F, NSWDU)
            .texOffs(0, 90).addBox(-1.3F, -9.7F, -22.6F, 2.6F, 1.8F, 0.4F, NWEDU)
            .texOffs(155, 79).addBox(-7.4F, -5.6F, -22.3F, 14.8F, 2.0F, 1.1F, CubeDeformation.NONE)
            .texOffs(77, 75).addBox(-9.6F, -3.1F, -22.4F, 19.2F, 0.7F, 2.6F, CubeDeformation.NONE)
            .texOffs(240, 69).addBox(-3.4F, -6.6F, -22.35F, 6.8F, 3.8F, 0.3F, NSWED)
            .texOffs(90, 83).addBox(-3.0F, -6.2F, -22.55F, 6.0F, 3.0F, 0.4F, NWEDU)
            .texOffs(114, 79).addBox(-9.4F, -5.0F, 21.0F, 18.8F, 2.2F, 1.6F, CubeDeformation.NONE)
            .texOffs(83, 70).addBox(-3.4F, -10.1F, 21.8F, 6.8F, 3.8F, 0.3F, NSWE)
            .texOffs(103, 83).addBox(-3.0F, -9.7F, 21.9F, 6.0F, 3.0F, 0.4F, SWEDU)
            .texOffs(150, 39).addBox(-10.6F, -13.2F, -11.0F, 21.2F, 9.2F, 0.6F, NSWEU)
            .texOffs(156, 58).addBox(-10.6F, -14.8F, -13.4F, 21.2F, 1.2F, 4.4F, CubeDeformation.NONE)
            .texOffs(149, 64).addBox(-10.6F, -13.6F, -12.2F, 21.2F, 2.2F, 2.8F, NSWE)
            .texOffs(30, 75).addBox(-10.6F, -11.4F, -12.2F, 21.2F, 1.6F, 2.0F, NSWEU)
            .texOffs(65, 70).addBox(3.0F, -15.8F, -11.4F, 6.0F, 1.6F, 2.7F, NSWED)
            .texOffs(0, 0).addBox(-10.6F, -14.8F, 9.4F, 21.2F, 10.8F, 11.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(147, 0).addBox(-16.9823F, -8.8383F, 0.0F, 32.845F, 13.4788F, 0.0F, N), PartPose.offsetAndRotation(10.5822F, -18.5011F, 3.3667F, 1.5708F, -1.5178F, -1.717F));
        trim.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(147, 14).addBox(-15.8627F, -8.8383F, 0.0F, 32.845F, 13.4788F, 0.0F, N), PartPose.offsetAndRotation(-10.5822F, -18.5011F, 3.3667F, 1.5708F, 1.5178F, 1.717F));
        trim.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(213, 26).addBox(-9.8F, -5.3571F, 0.0F, 16.8F, 10.7144F, 0.0F, N), PartPose.offsetAndRotation(10.5742F, -20.2709F, -1.6F, -0.1462F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(90, 28).addBox(-7.0F, -5.3571F, 0.0F, 16.8F, 10.7144F, 0.0F, N), PartPose.offsetAndRotation(-10.5742F, -20.2709F, -1.6F, -0.1462F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(156, 49).addBox(-5.2965F, -3.92F, 0.0F, 10.5122F, 8.4F, 0.0F, N), PartPose.offsetAndRotation(10.5654F, -20.3309F, 11.48F, -1.5708F, 0.0F, 1.4246F));
        trim.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(70, 50).addBox(-5.2157F, -3.92F, 0.0F, 10.5122F, 8.4F, 0.0F, N), PartPose.offsetAndRotation(-10.5654F, -20.3309F, 11.48F, -1.5708F, 0.0F, -1.4246F));
        trim.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(103, 0).addBox(-10.8853F, -7.2029F, 0.0F, 21.7705F, 14.4059F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -20.3934F, -9.8942F, -0.4916F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(0, 22).addBox(-10.6349F, -5.9615F, 0.0F, 21.2698F, 11.9231F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -21.2537F, 16.9893F, 2.7455F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(164, 100).addBox(-4.25F, -0.898F, 0.0F, 8.5F, 1.796F, 0.0F, N), PartPose.offsetAndRotation(-9.1F, -27.4625F, -0.15F, -0.8939F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(181, 100).addBox(-4.25F, -0.898F, 0.0F, 8.5F, 1.796F, 0.0F, N), PartPose.offsetAndRotation(9.1F, -27.4625F, -0.15F, -0.8939F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(210, 79).addBox(-4.25F, -1.5117F, 0.0F, 8.5F, 3.0233F, 0.0F, N), PartPose.offsetAndRotation(-6.9F, -28.2125F, -0.15F, -1.4464F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(227, 79).addBox(-4.25F, -1.5117F, 0.0F, 8.5F, 3.0233F, 0.0F, N), PartPose.offsetAndRotation(6.9F, -28.2125F, -0.15F, -1.6952F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(92, 50).addBox(-5.4F, -4.25F, 0.0F, 10.8F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -28.4F, -0.15F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(198, 100).addBox(-4.25F, -0.898F, 0.0F, 8.5F, 1.796F, 0.0F, N), PartPose.offsetAndRotation(-9.1F, -27.4625F, 8.35F, -0.8939F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(215, 100).addBox(-4.25F, -0.898F, 0.0F, 8.5F, 1.796F, 0.0F, N), PartPose.offsetAndRotation(9.1F, -27.4625F, 8.35F, -0.8939F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(0, 82).addBox(-4.25F, -1.5117F, 0.0F, 8.5F, 3.0233F, 0.0F, N), PartPose.offsetAndRotation(-6.9F, -28.2125F, 8.35F, -1.4464F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(17, 83).addBox(-4.25F, -1.5117F, 0.0F, 8.5F, 3.0233F, 0.0F, N), PartPose.offsetAndRotation(6.9F, -28.2125F, 8.35F, -1.6952F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(114, 50).addBox(-5.4F, -4.25F, 0.0F, 10.8F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -28.4F, 8.35F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(203, 83).addBox(-9.8F, -1.3601F, 0.0F, 19.6F, 2.7203F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -27.6F, -5.5F, -0.942F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(162, 86).addBox(-9.8F, -1.3601F, 0.0F, 19.6F, 2.7203F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -27.6F, 13.7F, 2.1996F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(65, 0).addBox(-9.3F, -10.0F, 0.0F, 18.6F, 20.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -26.55F, 4.1F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSWDU), PartPose.offsetAndRotation(10.25F, -5.0F, -14.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.25F, -5.0F, -14.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.25F, -5.0F, -14.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.25F, -5.0F, -14.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.25F, -5.0F, -14.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.25F, -5.0F, -14.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.25F, -5.0F, -14.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(10.25F, -5.0F, -14.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(213, 0).addBox(-6.1F, -6.1F, 0.0F, 12.2F, 12.2F, 0.0F, N), PartPose.offsetAndRotation(8.2F, -5.0F, -14.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSWDU), PartPose.offsetAndRotation(-10.25F, -5.0F, -14.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.25F, -5.0F, -14.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.25F, -5.0F, -14.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.25F, -5.0F, -14.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.25F, -5.0F, -14.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.25F, -5.0F, -14.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.25F, -5.0F, -14.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(-10.25F, -5.0F, -14.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(213, 13).addBox(-6.1F, -6.1F, 0.0F, 12.2F, 12.2F, 0.0F, N), PartPose.offsetAndRotation(-8.2F, -5.0F, -14.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSWDU), PartPose.offsetAndRotation(10.25F, -5.0F, 14.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.25F, -5.0F, 14.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.25F, -5.0F, 14.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NS), PartPose.offsetAndRotation(10.25F, -5.0F, 14.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NS), PartPose.offsetAndRotation(10.25F, -5.0F, 14.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NS), PartPose.offsetAndRotation(10.25F, -5.0F, 14.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NS), PartPose.offsetAndRotation(10.25F, -5.0F, 14.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(10.25F, -5.0F, 14.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(103, 15).addBox(-6.1F, -6.1F, 0.0F, 12.2F, 12.2F, 0.0F, N), PartPose.offsetAndRotation(8.2F, -5.0F, 14.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSWDU), PartPose.offsetAndRotation(-10.25F, -5.0F, 14.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.25F, -5.0F, 14.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.25F, -5.0F, 14.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NS), PartPose.offsetAndRotation(-10.25F, -5.0F, 14.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NS), PartPose.offsetAndRotation(-10.25F, -5.0F, 14.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, S), PartPose.offsetAndRotation(-10.25F, -5.0F, 14.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NS), PartPose.offsetAndRotation(-10.25F, -5.0F, 14.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(243, 74).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(-10.25F, -5.0F, 14.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(65, 20).addBox(-6.1F, -6.1F, 0.0F, 12.2F, 12.2F, 0.0F, N), PartPose.offsetAndRotation(-8.2F, -5.0F, 14.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(197, 64).addBox(-9.2F, -0.35F, -1.9F, 18.4F, 0.7F, 3.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -26.95F, 15.5F, -0.1047F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(216, 106).addBox(-1.005F, -0.8004F, 0.0F, 2.0096F, 1.6007F, 0.0F, N), PartPose.offsetAndRotation(12.3678F, -11.4078F, -16.2028F, -1.5426F, 0.0F, 1.4932F));
        trim.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(136, 83).addBox(-1.2F, -0.9F, -0.65F, 2.4F, 1.8F, 1.3F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.5F, -15.3F, -9.9F, 0.0F, -0.1571F, 0.0F));
        trim.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(144, 83).addBox(-1.2F, -0.9F, -0.65F, 2.4F, 1.8F, 1.3F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.5F, -15.3F, -9.9F, 0.0F, 0.1571F, 0.0F));
        trim.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(0, 34).addBox(0.0F, 0.5F, -4.0F, 10.6F, 9.9F, 0.6F, NSEU)
            .texOffs(213, 37).addBox(0.0F, -9.6F, -4.0F, 10.6F, 10.1F, 0.6F, NSED)
            .texOffs(70, 39).addBox(-10.6F, 0.5F, -4.0F, 10.6F, 9.9F, 0.6F, NSWU)
            .texOffs(93, 39).addBox(-10.6F, -9.6F, -4.0F, 10.6F, 10.1F, 0.6F, NSWD)
            .texOffs(16, 55).addBox(2.9F, -2.7F, -5.4F, 5.8F, 5.2F, 1.4F, W)
            .texOffs(31, 55).addBox(-8.7F, -2.7F, -5.4F, 5.8F, 5.2F, 1.4F, ED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(19, 90).addBox(5.0F, -14.2F, -6.35F, 2.0F, 1.6F, 0.75F, NSWED), PartPose.offsetAndRotation(0.0F, -3.7912F, 5.1009F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(178, 49).addBox(-3.1F, -3.35F, -0.7F, 6.2F, 6.7F, 1.4F, NWEDU), PartPose.offsetAndRotation(5.8F, -6.1F, -0.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(34, 83).addBox(-3.2F, -7.55F, -9.0F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(48, 83).addBox(-3.2F, -7.55F, -3.6F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(62, 83).addBox(-3.2F, -7.55F, 2.6F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(76, 83).addBox(-3.2F, -7.55F, 8.0F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(23, 34).addBox(-10.2F, -14.4F, 10.15F, 7.95F, 9.8F, 0.5F, NSWDU)
            .texOffs(236, 37).addBox(-2.25F, -14.4F, 10.15F, 7.85F, 9.8F, 0.5F, NSEDU)
            .texOffs(116, 39).addBox(-10.2F, -14.4F, -10.65F, 7.95F, 9.8F, 0.5F, NSWDU)
            .texOffs(133, 39).addBox(-2.25F, -14.4F, -10.65F, 7.85F, 9.8F, 0.5F, NSEDU)
            .texOffs(25, 90).addBox(-9.0F, -7.8F, 9.95F, 2.4F, 2.4F, 0.3F, NED)
            .texOffs(31, 90).addBox(-9.0F, -7.8F, -10.25F, 2.4F, 2.4F, 0.3F, SED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(238, 0).addBox(2.8F, -17.5F, 2.3F, 6.0F, 11.1F, 1.4F, NSWED)
            .texOffs(234, 48).addBox(8.0F, -15.5F, 1.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(240, 48).addBox(2.6F, -15.5F, 1.5F, 1.0F, 7.9F, 2.0F, NSWED)
            .texOffs(151, 74).addBox(3.7F, -21.8F, 2.1F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE)
            .texOffs(238, 13).addBox(-8.8F, -17.5F, 2.3F, 6.0F, 11.1F, 1.4F, NSWED)
            .texOffs(246, 48).addBox(-3.6F, -15.5F, 1.5F, 1.0F, 7.9F, 2.0F, NSWED)
            .texOffs(150, 49).addBox(-9.0F, -15.5F, 1.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(163, 74).addBox(-7.9F, -21.8F, 2.1F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -0.722F, -1.2694F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(0, 55).addBox(-3.1F, -3.35F, -0.7F, 6.2F, 6.7F, 1.4F, NEDU), PartPose.offsetAndRotation(-5.8F, -6.1F, -0.15F, -1.6232F, 0.0F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(250, 106).addBox(-10.0F, -6.8F, -21.95F, 1.1F, 0.8F, 0.75F, NSEU)
            .texOffs(0, 107).addBox(8.9F, -6.8F, -21.95F, 1.1F, 0.8F, 0.75F, NSWDU)
            .texOffs(87, 90).addBox(-10.6F, -14.2F, -13.8F, 21.2F, 0.45F, 1.4F, NWEDU)
            .texOffs(206, 106).addBox(-8.8F, -4.2F, 22.3F, 1.8F, 0.6F, 0.45F, SWEDU)
            .texOffs(211, 106).addBox(7.0F, -4.2F, 22.3F, 1.8F, 0.6F, 0.45F, SWEDU)
            .texOffs(152, 83).addBox(12.34F, -11.75F, 2.9F, 0.08F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(157, 83).addBox(-12.46F, -11.75F, 2.9F, 0.08F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(158, 108).addBox(-10.6F, -13.2F, -9.5F, 21.2F, 0.4F, 0.22F, SWD)
            .texOffs(168, 106).addBox(8.1F, -12.95F, -9.5F, 2.2F, 1.1F, 0.35F, SWD)
            .texOffs(174, 106).addBox(-10.3F, -12.95F, -9.5F, 2.2F, 1.1F, 0.35F, SED)
            .texOffs(180, 106).addBox(-4.7F, -12.95F, -9.5F, 2.2F, 1.1F, 0.35F, SWED)
            .texOffs(132, 102).addBox(-8.6F, -11.3F, -10.3F, 5.2F, 1.2F, 0.3F, SWE)
            .texOffs(67, 90).addBox(-10.25F, -11.7F, -5.7F, 0.5F, 0.5F, 1.6F, NSED)
            .texOffs(72, 90).addBox(9.75F, -11.7F, -5.7F, 0.5F, 0.5F, 1.6F, NSWD), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(178, 96).addBox(-6.0448F, -0.56F, -0.36F, 12.0896F, 1.12F, 0.72F, NSWEU), PartPose.offsetAndRotation(10.5806F, -20.0904F, -8.264F, 1.2629F, 0.4816F, 1.4246F));
        trim_detail.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(204, 96).addBox(-6.0448F, -0.56F, -0.36F, 12.0896F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.5806F, -20.0904F, -8.264F, 1.8787F, 0.4816F, 1.717F));
        trim_detail.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(232, 100).addBox(-3.4319F, -0.56F, -0.36F, 6.864F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.2534F, -22.3115F, 13.6537F, -1.5708F, 0.4202F, -1.717F));
        trim_detail.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(0, 101).addBox(-3.432F, -0.56F, -0.36F, 6.864F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.2534F, -22.3115F, 13.6537F, -1.5708F, 0.4202F, -1.4246F));
        trim_detail.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(126, 100).addBox(-4.2194F, -0.56F, -0.36F, 8.4388F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.191F, -15.9462F, 11.164F, 1.7177F, -1.4748F, -1.717F));
        trim_detail.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(145, 100).addBox(-4.2194F, -0.56F, -0.36F, 8.4388F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.191F, -15.9462F, 11.164F, 1.4239F, -1.4748F, -1.4246F));
        trim_detail.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(0, 95).addBox(-7.2634F, -0.42F, -0.3F, 14.5268F, 0.84F, 0.6F, NSWDU), PartPose.offsetAndRotation(10.1564F, -20.3626F, -9.65F, 1.266F, 0.4871F, 1.4246F));
        trim_detail.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(31, 95).addBox(-7.2634F, -0.42F, -0.3F, 14.5268F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.1564F, -20.3626F, -9.65F, 1.8756F, 0.4871F, 1.717F));
        trim_detail.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(230, 96).addBox(-6.0163F, -0.42F, -0.3F, 12.0327F, 0.84F, 0.6F, SWEDU), PartPose.offsetAndRotation(10.0312F, -21.2126F, 16.75F, -1.5708F, -0.3923F, 1.4246F));
        trim_detail.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(0, 97).addBox(-6.0163F, -0.42F, -0.3F, 12.0327F, 0.84F, 0.6F, NWEDU), PartPose.offsetAndRotation(-10.0312F, -21.2126F, 16.75F, -1.5708F, -0.3923F, 1.717F));
        trim_detail.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(120, 94).addBox(-7.2634F, -0.24F, -0.5F, 14.5268F, 0.48F, 1.0F, NWEDU), PartPose.offsetAndRotation(9.55F, -20.45F, -10.0F, 1.266F, 0.4871F, 1.4246F));
        trim_detail.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(152, 94).addBox(-7.2634F, -0.24F, -0.5F, 14.5268F, 0.48F, 1.0F, SWEDU), PartPose.offsetAndRotation(-9.55F, -20.45F, -10.0F, 1.8756F, 0.4871F, 1.717F));
        trim_detail.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(124, 96).addBox(-6.0163F, -0.24F, -0.5F, 12.0327F, 0.48F, 1.0F, NSEDU), PartPose.offsetAndRotation(9.4248F, -21.3F, 17.1F, -1.5708F, -0.3923F, 1.4246F));
        trim_detail.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(151, 96).addBox(-6.0163F, -0.24F, -0.5F, 12.0327F, 0.48F, 1.0F, NSEDU), PartPose.offsetAndRotation(-9.4248F, -21.3F, 17.1F, -1.5708F, -0.3923F, 1.717F));
        trim_detail.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(44, 108).addBox(-13.8075F, -0.22F, -0.22F, 27.615F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.6296F, -15.1646F, 2.0F, 1.4245F, 1.5378F, 1.4246F));
        trim_detail.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(101, 108).addBox(-13.8074F, -0.22F, -0.22F, 27.615F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.6296F, -15.1646F, 2.0F, 1.7171F, 1.5378F, 1.717F));
        trim_detail.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(132, 104).addBox(-1.5345F, -0.4574F, 0.0F, 2.8811F, 1.3723F, 0.0F, N), PartPose.offsetAndRotation(9.3333F, -27.2417F, -5.1333F, 1.5159F, -0.8689F, -2.4228F));
        trim_detail.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(88, 102).addBox(-2.6136F, -0.9484F, 0.0F, 5.173F, 1.4227F, 0.0F, N), PartPose.offsetAndRotation(7.8667F, -27.7417F, -5.1333F, -1.0782F, 0.4393F, 0.3488F));
        trim_detail.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(138, 104).addBox(-1.3466F, -0.4574F, 0.0F, 2.8811F, 1.3723F, 0.0F, N), PartPose.offsetAndRotation(-9.3333F, -27.2417F, -5.1333F, 1.5159F, 0.8689F, 2.4228F));
        trim_detail.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(99, 102).addBox(-2.5594F, -0.9484F, 0.0F, 5.173F, 1.4227F, 0.0F, N), PartPose.offsetAndRotation(-7.8667F, -27.7417F, -5.1333F, -1.0782F, -0.4393F, -0.3488F));
        trim_detail.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(144, 104).addBox(-1.3465F, -0.4574F, 0.0F, 2.8811F, 1.3723F, 0.0F, N), PartPose.offsetAndRotation(9.3333F, -27.2417F, 13.3333F, -1.6257F, -0.8689F, 0.7188F));
        trim_detail.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(110, 102).addBox(-2.5595F, -0.9484F, 0.0F, 5.173F, 1.4227F, 0.0F, N), PartPose.offsetAndRotation(7.8667F, -27.7417F, 13.3333F, 2.0634F, 0.4393F, -2.7928F));
        trim_detail.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(150, 104).addBox(-1.5345F, -0.4574F, 0.0F, 2.8811F, 1.3723F, 0.0F, N), PartPose.offsetAndRotation(-9.3333F, -27.2417F, 13.3333F, -1.6257F, 0.8689F, -0.7188F));
        trim_detail.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(121, 102).addBox(-2.6135F, -0.9484F, 0.0F, 5.173F, 1.4227F, 0.0F, N), PartPose.offsetAndRotation(-7.8667F, -27.7417F, 13.3333F, 2.0634F, -0.4393F, 2.7928F));
        trim_detail.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(78, 98).addBox(-5.5593F, -0.7F, 0.0F, 11.1187F, 1.4F, 0.0F, N), PartPose.offsetAndRotation(10.8908F, -20.3175F, 6.2F, -1.5708F, 0.0F, 1.4246F));
        trim_detail.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(101, 98).addBox(-5.5593F, -0.7F, 0.0F, 11.1187F, 1.4F, 0.0F, N), PartPose.offsetAndRotation(-10.8908F, -20.3175F, 6.2F, 1.5708F, 0.0F, 1.717F));
        trim_detail.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(87, 92).addBox(-10.5F, -0.45F, -0.45F, 21.0F, 0.9F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(9.864F, -26.6029F, 4.1F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(131, 92).addBox(-10.5F, -0.45F, -0.45F, 21.0F, 0.9F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(-9.864F, -26.6029F, 4.1F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(253, 20).addBox(7.25F, -4.25F, -28.8F, 0.7F, 8.25F, 0.6F, NSWEU)
            .texOffs(253, 29).addBox(7.25F, -12.4F, -28.8F, 0.7F, 8.15F, 0.6F, NWED)
            .texOffs(253, 38).addBox(-7.95F, -4.25F, -28.8F, 0.7F, 8.25F, 0.6F, NSWEU)
            .texOffs(253, 47).addBox(-7.95F, -12.4F, -28.8F, 0.7F, 8.15F, 0.6F, NSWED)
            .texOffs(136, 50).addBox(-10.25F, -0.7F, -10.0F, 1.2F, 6.6F, 0.8F, NEDU)
            .texOffs(140, 50).addBox(9.05F, -0.7F, -10.0F, 1.2F, 6.6F, 0.8F, NWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(251, 108).addBox(-1.0086F, -0.4058F, 0.0F, 2.0171F, 0.8115F, 0.0F, N), PartPose.offsetAndRotation(12.2755F, -11.4078F, -17.4168F, -1.4023F, 0.0F, 1.4915F));
        trim_detail.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(164, 109).addBox(2.7F, -11.65F, -12.95F, 2.6F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(171, 109).addBox(2.7F, -11.65F, 12.5F, 2.6F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(184, 94).addBox(-7.6F, -3.6F, 12.1F, 15.2F, 1.2F, 0.7F, CubeDeformation.NONE)
            .texOffs(216, 94).addBox(-7.6F, -3.6F, -12.8F, 15.2F, 1.2F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(0, 109).addBox(-8.0F, -0.4261F, 0.0F, 16.0F, 0.8522F, 0.0F, N), PartPose.offsetAndRotation(12.3095F, -3.9655F, 0.0F, 0.3519F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(81, 109).addBox(-8.0F, -0.4261F, 0.0F, 16.0F, 0.8522F, 0.0F, N), PartPose.offsetAndRotation(-12.3095F, -3.9655F, 0.0F, 0.3519F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(82, 104).addBox(-1.032F, -0.35F, -0.55F, 2.064F, 0.7F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.6F, -14.65F, -9.85F, 3.1295F, 0.0485F, 2.8966F));
        trim_detail.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(221, 106).addBox(-0.9F, -0.65F, -1.05F, 1.8F, 1.25F, 0.4F, NWEDU)
            .texOffs(226, 106).addBox(-0.95F, -0.65F, 0.65F, 1.9F, 1.3F, 0.12F, SWEDU), PartPose.offsetAndRotation(14.5F, -15.3F, -9.9F, 0.0F, -0.1571F, 0.0F));
        trim_detail.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(89, 104).addBox(-1.032F, -0.35F, -0.55F, 2.064F, 0.7F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.6F, -14.65F, -9.85F, 0.0121F, 0.0485F, 0.245F));
        trim_detail.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(231, 106).addBox(-0.9F, -0.65F, -1.05F, 1.8F, 1.25F, 0.4F, NWEDU)
            .texOffs(236, 106).addBox(-0.95F, -0.65F, 0.65F, 1.9F, 1.3F, 0.12F, SWEDU), PartPose.offsetAndRotation(-14.5F, -15.3F, -9.9F, 0.0F, 0.1571F, 0.0F));
        trim_detail.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(241, 106).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -13.4F, -6.0F, 0.4174F, -0.131F, 0.2864F));
        trim_detail.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(241, 106).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -13.4F, -6.0F, 0.2675F, -0.3489F, 0.8951F));
        trim_detail.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(241, 106).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -13.4F, -6.0F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(241, 106).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -13.4F, -6.0F, -0.2675F, -0.3489F, 2.2465F));
        trim_detail.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(241, 106).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSU), PartPose.offsetAndRotation(6.0F, -13.4F, -6.0F, -0.4174F, -0.131F, 2.8552F));
        trim_detail.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(241, 106).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -13.4F, -6.0F, -0.4174F, 0.131F, -2.8552F));
        trim_detail.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(241, 106).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -13.4F, -6.0F, -0.2675F, 0.3489F, -2.2465F));
        trim_detail.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(241, 106).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -13.4F, -6.0F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(241, 106).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -13.4F, -6.0F, 0.2675F, 0.3489F, -0.8951F));
        trim_detail.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(241, 106).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -13.4F, -6.0F, 0.4174F, 0.131F, -0.2864F));
        trim_detail.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(85, 90).addBox(5.65F, -16.0F, -6.12F, 0.7F, 2.2F, 0.24F, NSWE), PartPose.offsetAndRotation(-7.4F, -21.3736F, -3.0979F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(85, 90).addBox(5.65F, -16.0F, -6.12F, 0.7F, 2.2F, 0.24F, NSE), PartPose.offsetAndRotation(19.4F, -10.4979F, 1.9736F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(85, 90).addBox(5.65F, -16.0F, -6.12F, 0.7F, 2.2F, 0.24F, NSWE), PartPose.offsetAndRotation(12.0F, -28.0802F, -6.2252F, -0.4363F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(235, 102).addBox(-10.0F, -13.9F, -6.5F, 3.7F, 1.0F, 1.0F, NSD), PartPose.offsetAndRotation(0.0F, -3.7912F, 5.1009F, 1.5708F, -1.1345F, -1.5708F));
        trim_detail.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(178, 109).addBox(6.4F, -13.55F, -7.6F, 2.0F, 0.25F, 0.3F, SEDU)
            .texOffs(183, 109).addBox(3.6F, -13.55F, -7.6F, 2.0F, 0.25F, 0.3F, SWD), PartPose.offsetAndRotation(0.0F, -3.7912F, 5.1009F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(29, 107).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWD), PartPose.offsetAndRotation(7.6F, -5.4F, -9.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(32, 107).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(6.0F, -5.4F, -9.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(35, 108).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(4.4F, -5.4F, -9.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(143, 102).addBox(3.6F, -18.2F, 2.5F, 4.4F, 0.7F, 1.1F, NSWED)
            .texOffs(254, 106).addBox(6.7F, -19.5F, 2.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(38, 108).addBox(4.5F, -19.5F, 2.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(253, 0).addBox(8.7F, -18.0F, 3.7F, 0.8F, 9.0F, 0.15F, CubeDeformation.NONE)
            .texOffs(154, 102).addBox(-8.0F, -18.2F, 2.5F, 4.4F, 0.7F, 1.1F, NSWED)
            .texOffs(40, 108).addBox(-4.9F, -19.5F, 2.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(42, 108).addBox(-7.1F, -19.5F, 2.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(253, 10).addBox(-9.5F, -18.0F, 3.7F, 0.8F, 9.0F, 0.15F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -0.722F, -1.2694F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(27, 103).addBox(-2.0F, -0.65F, -0.2F, 4.0F, 1.3F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -25.4F, -7.4F, 0.1396F, 0.0F, 0.0F));
        PartDefinition axle_front = trim.addOrReplaceChild("axle_front", CubeListBuilder.create()
            .texOffs(16, 62).addBox(-1.6F, -6.5F, -15.5F, 3.2F, 3.0F, 3.0F, NSWEU)
            .texOffs(75, 104).addBox(5.9F, -6.0F, -14.8F, 1.6F, 0.4F, 1.6F, NSWU)
            .texOffs(75, 104).addBox(-7.5F, -6.0F, -14.8F, 1.6F, 0.4F, 1.6F, NSEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_front.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(75, 104).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(6.7F, -6.7F, -14.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(75, 104).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(6.7F, -7.6F, -14.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(75, 104).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, SWEU), PartPose.offsetAndRotation(6.7F, -8.5F, -14.0F, 0.0F, -1.0472F, 0.0F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim = root.getChild("trim");
        PartDefinition axle_front = root.getChild("trim").getChild("axle_front");
        axle_front.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(75, 104).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-6.7F, -6.7F, -14.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(75, 104).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-6.7F, -7.6F, -14.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(75, 104).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NWEU), PartPose.offsetAndRotation(-6.7F, -8.5F, -14.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(202, 86).addBox(-8.2F, -5.6F, -14.6F, 16.4F, 1.2F, 1.2F, NSWEU), PartPose.ZERO);
        trim.addOrReplaceChild("axle_rear", CubeListBuilder.create()
            .texOffs(29, 62).addBox(-1.6F, -6.5F, 12.5F, 3.2F, 3.0F, 3.0F, NSWEU), PartPose.offset(0.0F, 0.0F, 0.0F));
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(77, 90).addBox(1.35F, -0.66F, -0.66F, 0.48F, 1.32F, 1.32F, NSEDU)
            .texOffs(32, 109).addBox(1.5F, -1.1411F, 0.5183F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(32, 109).addBox(1.5F, 0.1871F, 0.9499F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(32, 109).addBox(1.5F, 1.008F, -0.18F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(32, 109).addBox(1.5F, 0.1871F, -1.3099F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(32, 109).addBox(1.5F, -1.1411F, -0.8783F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offset(10.9F, 19.0F, -14.0F));
        wheel_fl.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(194, 48).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(214, 48).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, -1.5708F, -1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, -1.5708F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, -1.5708F, -0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NSDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, -1.5708F, 0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, -1.5708F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, -1.5708F, 1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, 1.5708F, 1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, 1.5708F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, 1.5708F, 0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, 1.5708F, -0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, 1.5708F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, 1.5708F, -1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(46, 55).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(1.55F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(136, 58).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(0.45F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(20, 107).addBox(-0.38F, -0.462F, -0.462F, 0.4F, 0.924F, 0.924F, NSEDU), PartPose.offsetAndRotation(1.83F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-10.9F, 19.0F, -14.0F));
        wheel_fr.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(194, 48).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(214, 48).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, 1.5708F, 1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, 1.5708F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, 1.5708F, 0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NSDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, 1.5708F, -0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, 1.5708F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, 1.5708F, -1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, -1.5708F, -1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, -1.5708F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, -1.5708F, -0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, -1.5708F, 0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, -1.5708F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, -1.5708F, 1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(46, 55).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-1.55F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(136, 58).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(-0.45F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(77, 90).addBox(1.35F, -0.66F, -0.66F, 0.48F, 1.32F, 1.32F, NSEDU)
            .texOffs(32, 109).addBox(1.5F, -1.1411F, 0.5183F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(32, 109).addBox(1.5F, 0.1871F, 0.9499F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(32, 109).addBox(1.5F, 1.008F, -0.18F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(32, 109).addBox(1.5F, 0.1871F, -1.3099F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(32, 109).addBox(1.5F, -1.1411F, -0.8783F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(20, 107).addBox(-0.38F, -0.462F, -0.462F, 0.4F, 0.924F, 0.924F, NSEDU), PartPose.offsetAndRotation(-1.83F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(77, 90).addBox(1.35F, -0.66F, -0.66F, 0.48F, 1.32F, 1.32F, NSEDU)
            .texOffs(32, 109).addBox(1.5F, -1.1411F, 0.5183F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(32, 109).addBox(1.5F, 0.1871F, 0.9499F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(32, 109).addBox(1.5F, 1.008F, -0.18F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(32, 109).addBox(1.5F, 0.1871F, -1.3099F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(32, 109).addBox(1.5F, -1.1411F, -0.8783F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offset(10.9F, 19.0F, 14.0F));
        wheel_rl.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(194, 48).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(214, 48).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, -1.5708F, -1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, -1.5708F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, -1.5708F, -0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NSDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, -1.5708F, 0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, -1.5708F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, -1.5708F, 1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, 1.5708F, 1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, 1.5708F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, 1.5708F, 0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, 1.5708F, -0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, 1.5708F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, 1.5708F, -1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(46, 55).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(1.55F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(136, 58).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(0.45F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(20, 107).addBox(-0.38F, -0.462F, -0.462F, 0.4F, 0.924F, 0.924F, NSEDU), PartPose.offsetAndRotation(1.83F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-10.9F, 19.0F, 14.0F));
        wheel_rr.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(23, 75).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(194, 48).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(214, 48).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, 1.5708F, 1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, 1.5708F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, 1.5708F, 0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NSDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, 1.5708F, -0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, 1.5708F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, 1.5708F, -1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, -1.5708F, -1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, -1.5708F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, -1.5708F, -0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, -1.5708F, 0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, -1.5708F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(68, 104).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, -1.5708F, 1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(46, 55).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-1.55F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(136, 58).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(-0.45F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(77, 90).addBox(1.35F, -0.66F, -0.66F, 0.48F, 1.32F, 1.32F, NSEDU)
            .texOffs(32, 109).addBox(1.5F, -1.1411F, 0.5183F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(32, 109).addBox(1.5F, 0.1871F, 0.9499F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(32, 109).addBox(1.5F, 1.008F, -0.18F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(32, 109).addBox(1.5F, 0.1871F, -1.3099F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(32, 109).addBox(1.5F, -1.1411F, -0.8783F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(20, 107).addBox(-0.38F, -0.462F, -0.462F, 0.4F, 0.924F, 0.924F, NSEDU), PartPose.offsetAndRotation(-1.83F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(7, 90).addBox(5.9F, -10.1F, -22.5F, 2.6F, 2.6F, 0.0F, N)
            .texOffs(13, 90).addBox(-8.5F, -10.1F, -22.5F, 2.6F, 2.6F, 0.0F, N)
            .texOffs(188, 89).addBox(3.4F, -15.5F, -9.05F, 5.2F, 2.4F, 0.4F, SWE)
            .texOffs(244, 79).addBox(-2.3F, -15.1F, -9.4F, 4.6F, 2.9F, 0.5F, NSWED), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(98, 70).addBox(-3.2F, -2.0F, -0.2F, 6.4F, 4.0F, 0.4F, NSWED), PartPose.offsetAndRotation(0.0F, -15.6F, -9.0F, 0.1396F, 0.0F, 0.0F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(113, 109).addBox(-5.2F, -8.95F, -22.45F, 10.4F, 0.35F, 0.25F, N)
            .texOffs(80, 94).addBox(-9.4F, -12.5F, 21.6F, 18.8F, 0.6F, 0.8F, SWEDU)
            .texOffs(4, 107).addBox(-6.3F, -11.2F, 21.7F, 1.1F, 1.0F, 0.7F, SWEDU)
            .texOffs(8, 107).addBox(5.2F, -11.2F, 21.7F, 1.1F, 1.0F, 0.7F, SWEDU)
            .texOffs(23, 107).addBox(-8.5F, -11.1F, 22.2F, 1.0F, 1.0F, 0.35F, SWEDU)
            .texOffs(26, 107).addBox(7.5F, -11.1F, 22.2F, 1.0F, 1.0F, 0.35F, SWEDU)
            .texOffs(225, 102).addBox(-2.2F, -26.7F, 16.9F, 4.4F, 0.5F, 0.6F, NSWEU)
            .texOffs(12, 107).addBox(15.0F, -15.2F, -10.55F, 0.7F, 0.6F, 1.1F, NWEDU)
            .texOffs(16, 107).addBox(-15.7F, -15.2F, -10.55F, 0.7F, 0.6F, 1.1F, NSWDU), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(204, 109).addBox(-0.5361F, -1.65F, -0.25F, 1.0722F, 0.4F, 0.5F, NDU), PartPose.offsetAndRotation(7.2F, -8.8F, -22.4F, 0.0F, 0.0F, 0.3142F));
        lights_detail.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(204, 109).addBox(-0.5361F, -1.65F, -0.25F, 1.0722F, 0.4F, 0.5F, NDU), PartPose.offsetAndRotation(7.2F, -8.8F, -22.4F, 0.0F, 0.0F, 0.9425F));
        lights_detail.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(204, 109).addBox(-0.5361F, -1.65F, -0.25F, 1.0722F, 0.4F, 0.5F, NDU), PartPose.offsetAndRotation(7.2F, -8.8F, -22.4F, 0.0F, 0.0F, 1.5708F));
        lights_detail.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(204, 109).addBox(-0.5361F, -1.65F, -0.25F, 1.0722F, 0.4F, 0.5F, NDU), PartPose.offsetAndRotation(7.2F, -8.8F, -22.4F, 0.0F, 0.0F, 2.1991F));
        lights_detail.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(204, 109).addBox(-0.5361F, -1.65F, -0.25F, 1.0722F, 0.4F, 0.5F, NDU), PartPose.offsetAndRotation(7.2F, -8.8F, -22.4F, 0.0F, 0.0F, 2.8274F));
        lights_detail.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(204, 109).addBox(-0.5361F, -1.65F, -0.25F, 1.0722F, 0.4F, 0.5F, NDU), PartPose.offsetAndRotation(7.2F, -8.8F, -22.4F, 0.0F, 0.0F, -2.8274F));
        lights_detail.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(204, 109).addBox(-0.5361F, -1.65F, -0.25F, 1.0722F, 0.4F, 0.5F, NDU), PartPose.offsetAndRotation(7.2F, -8.8F, -22.4F, 0.0F, 0.0F, -2.1991F));
        lights_detail.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(204, 109).addBox(-0.5361F, -1.65F, -0.25F, 1.0722F, 0.4F, 0.5F, NDU), PartPose.offsetAndRotation(7.2F, -8.8F, -22.4F, 0.0F, 0.0F, -1.5708F));
        lights_detail.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(204, 109).addBox(-0.5361F, -1.65F, -0.25F, 1.0722F, 0.4F, 0.5F, NDU), PartPose.offsetAndRotation(7.2F, -8.8F, -22.4F, 0.0F, 0.0F, -0.9425F));
        lights_detail.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(204, 109).addBox(-0.5361F, -1.65F, -0.25F, 1.0722F, 0.4F, 0.5F, NDU), PartPose.offsetAndRotation(7.2F, -8.8F, -22.4F, 0.0F, 0.0F, -0.3142F));
        lights_detail.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(204, 109).addBox(-0.5361F, -1.65F, -0.25F, 1.0722F, 0.4F, 0.5F, NDU), PartPose.offsetAndRotation(-7.2F, -8.8F, -22.4F, 0.0F, 0.0F, 0.3142F));
        lights_detail.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(204, 109).addBox(-0.5361F, -1.65F, -0.25F, 1.0722F, 0.4F, 0.5F, NDU), PartPose.offsetAndRotation(-7.2F, -8.8F, -22.4F, 0.0F, 0.0F, 0.9425F));
        lights_detail.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(204, 109).addBox(-0.5361F, -1.65F, -0.25F, 1.0722F, 0.4F, 0.5F, NDU), PartPose.offsetAndRotation(-7.2F, -8.8F, -22.4F, 0.0F, 0.0F, 1.5708F));
        lights_detail.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(204, 109).addBox(-0.5361F, -1.65F, -0.25F, 1.0722F, 0.4F, 0.5F, NDU), PartPose.offsetAndRotation(-7.2F, -8.8F, -22.4F, 0.0F, 0.0F, 2.1991F));
        lights_detail.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(204, 109).addBox(-0.5361F, -1.65F, -0.25F, 1.0722F, 0.4F, 0.5F, NDU), PartPose.offsetAndRotation(-7.2F, -8.8F, -22.4F, 0.0F, 0.0F, 2.8274F));
        lights_detail.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(204, 109).addBox(-0.5361F, -1.65F, -0.25F, 1.0722F, 0.4F, 0.5F, NDU), PartPose.offsetAndRotation(-7.2F, -8.8F, -22.4F, 0.0F, 0.0F, -2.8274F));
        lights_detail.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(204, 109).addBox(-0.5361F, -1.65F, -0.25F, 1.0722F, 0.4F, 0.5F, NDU), PartPose.offsetAndRotation(-7.2F, -8.8F, -22.4F, 0.0F, 0.0F, -2.1991F));
        lights_detail.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(204, 109).addBox(-0.5361F, -1.65F, -0.25F, 1.0722F, 0.4F, 0.5F, NDU), PartPose.offsetAndRotation(-7.2F, -8.8F, -22.4F, 0.0F, 0.0F, -1.5708F));
        lights_detail.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(204, 109).addBox(-0.5361F, -1.65F, -0.25F, 1.0722F, 0.4F, 0.5F, NDU), PartPose.offsetAndRotation(-7.2F, -8.8F, -22.4F, 0.0F, 0.0F, -0.9425F));
        lights_detail.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(204, 109).addBox(-0.5361F, -1.65F, -0.25F, 1.0722F, 0.4F, 0.5F, NDU), PartPose.offsetAndRotation(-7.2F, -8.8F, -22.4F, 0.0F, 0.0F, -0.3142F));
        lights_detail.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(81, 90).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 1.5F, 0.6F, S), PartPose.offsetAndRotation(8.0F, -10.6F, 22.1F, 0.0F, 0.0F, 0.3142F));
        lights_detail.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(81, 90).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 1.5F, 0.6F, SD), PartPose.offsetAndRotation(8.0F, -10.6F, 22.1F, 0.0F, 0.0F, 0.9425F));
        lights_detail.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(81, 90).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 1.5F, 0.6F, SD), PartPose.offsetAndRotation(8.0F, -10.6F, 22.1F, 0.0F, 0.0F, 1.5708F));
        lights_detail.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(81, 90).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 1.5F, 0.6F, NSD), PartPose.offsetAndRotation(8.0F, -10.6F, 22.1F, 0.0F, 0.0F, 2.1991F));
        lights_detail.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(81, 90).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 1.5F, 0.6F, NSD), PartPose.offsetAndRotation(8.0F, -10.6F, 22.1F, 0.0F, 0.0F, 2.8274F));
        lights_detail.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(81, 90).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 1.5F, 0.6F, NSD), PartPose.offsetAndRotation(8.0F, -10.6F, 22.1F, 0.0F, 0.0F, -2.8274F));
        lights_detail.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(81, 90).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 1.5F, 0.6F, NSD), PartPose.offsetAndRotation(8.0F, -10.6F, 22.1F, 0.0F, 0.0F, -2.1991F));
        lights_detail.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(81, 90).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 1.5F, 0.6F, SD), PartPose.offsetAndRotation(8.0F, -10.6F, 22.1F, 0.0F, 0.0F, -1.5708F));
        lights_detail.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(81, 90).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 1.5F, 0.6F, SD), PartPose.offsetAndRotation(8.0F, -10.6F, 22.1F, 0.0F, 0.0F, -0.9425F));
        lights_detail.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(81, 90).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 1.5F, 0.6F, S), PartPose.offsetAndRotation(8.0F, -10.6F, 22.1F, 0.0F, 0.0F, -0.3142F));
        lights_detail.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(81, 90).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 1.5F, 0.6F, S), PartPose.offsetAndRotation(-8.0F, -10.6F, 22.1F, 0.0F, 0.0F, 0.3142F));
        lights_detail.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(81, 90).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 1.5F, 0.6F, SD), PartPose.offsetAndRotation(-8.0F, -10.6F, 22.1F, 0.0F, 0.0F, 0.9425F));
        lights_detail.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(81, 90).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 1.5F, 0.6F, SD), PartPose.offsetAndRotation(-8.0F, -10.6F, 22.1F, 0.0F, 0.0F, 1.5708F));
        lights_detail.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(81, 90).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 1.5F, 0.6F, NSD), PartPose.offsetAndRotation(-8.0F, -10.6F, 22.1F, 0.0F, 0.0F, 2.1991F));
        lights_detail.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(81, 90).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 1.5F, 0.6F, NSD), PartPose.offsetAndRotation(-8.0F, -10.6F, 22.1F, 0.0F, 0.0F, 2.8274F));
        lights_detail.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(81, 90).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 1.5F, 0.6F, NSD), PartPose.offsetAndRotation(-8.0F, -10.6F, 22.1F, 0.0F, 0.0F, -2.8274F));
        lights_detail.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(81, 90).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 1.5F, 0.6F, NSD), PartPose.offsetAndRotation(-8.0F, -10.6F, 22.1F, 0.0F, 0.0F, -2.1991F));
        lights_detail.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(81, 90).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 1.5F, 0.6F, NSD), PartPose.offsetAndRotation(-8.0F, -10.6F, 22.1F, 0.0F, 0.0F, -1.5708F));
        lights_detail.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(81, 90).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 1.5F, 0.6F, SD), PartPose.offsetAndRotation(-8.0F, -10.6F, 22.1F, 0.0F, 0.0F, -0.9425F));
        lights_detail.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(81, 90).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 1.5F, 0.6F, S), PartPose.offsetAndRotation(-8.0F, -10.6F, 22.1F, 0.0F, 0.0F, -0.3142F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(37, 90).addBox(-10.13F, -6.93F, -22.08F, 1.36F, 1.06F, 1.01F, CubeDeformation.NONE)
            .texOffs(47, 90).addBox(-6.43F, -11.33F, 21.57F, 1.36F, 1.26F, 0.96F, CubeDeformation.NONE)
            .texOffs(62, 90).addBox(-15.83F, -15.33F, -10.68F, 0.96F, 0.86F, 1.36F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(42, 90).addBox(8.77F, -6.93F, -22.08F, 1.36F, 1.06F, 1.01F, CubeDeformation.NONE)
            .texOffs(52, 90).addBox(5.07F, -11.33F, 21.57F, 1.36F, 1.26F, 0.96F, CubeDeformation.NONE)
            .texOffs(57, 90).addBox(14.87F, -15.33F, -10.68F, 0.96F, 0.86F, 1.36F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }
}
