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
 * Off-Roader: the same model as {@code blockbench/off_roader.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/off_roader.png}, by {@code tools/models/build.py off_roader}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class OffRoaderModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> DU = EnumSet.of(Direction.DOWN, Direction.UP);
    private static final Set<Direction> ED = EnumSet.of(Direction.EAST, Direction.DOWN);
    private static final Set<Direction> EDU = EnumSet.of(Direction.EAST, Direction.DOWN, Direction.UP);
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
    private static final Set<Direction> NSWE = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> NSWED = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NSWEU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> NSWU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> NWD = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWE = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> NWED = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> S = EnumSet.of(Direction.SOUTH);
    private static final Set<Direction> SD = EnumSet.of(Direction.SOUTH, Direction.DOWN);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SE = EnumSet.of(Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> SED = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SU = EnumSet.of(Direction.SOUTH, Direction.UP);
    private static final Set<Direction> SW = EnumSet.of(Direction.SOUTH, Direction.WEST);
    private static final Set<Direction> SWD = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> SWDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWE = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> SWED = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> U = EnumSet.of(Direction.UP);
    private static final Set<Direction> W = EnumSet.of(Direction.WEST);
    private static final Set<Direction> WD = EnumSet.of(Direction.WEST, Direction.DOWN);
    private static final Set<Direction> WEDU = EnumSet.of(Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);

    private OffRoaderModel() {
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        body(root);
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
        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 140).addBox(-13.2F, -13.0F, -28.4F, 26.4F, 4.0F, 0.0F, N)
            .texOffs(23, 120).addBox(-13.2F, -17.2F, -28.4F, 26.4F, 4.2F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(152, 178).addBox(-4.8047F, -0.8189F, 0.0F, 9.6094F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(-13.275F, -7.6F, -22.8F, 0.2153F, 1.55F, 0.0F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(121, 124).addBox(-4.8036F, -2.0039F, 0.0F, 9.6073F, 4.0078F, 0.0F, N), PartPose.offsetAndRotation(-13.575F, -10.4F, -22.8F, 0.0624F, 1.55F, 0.0F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(141, 124).addBox(-4.8036F, -2.0039F, 0.0F, 9.6073F, 4.0078F, 0.0F, N), PartPose.offsetAndRotation(13.575F, -10.4F, -22.8F, 0.0624F, -1.55F, 0.0F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(150, 113).addBox(-4.8848F, -2.7294F, 0.0F, 9.765F, 5.6084F, 0.0F, N), PartPose.offsetAndRotation(-13.525F, -15.125F, -22.8F, 0.9399F, 1.5339F, 1.0043F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(170, 113).addBox(-4.8802F, -2.7294F, 0.0F, 9.765F, 5.6084F, 0.0F, N), PartPose.offsetAndRotation(13.525F, -15.125F, -22.8F, 0.9399F, -1.5339F, -1.0043F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(0, 117).addBox(-3.6745F, -2.8778F, 0.0F, 7.3428F, 5.9051F, 0.0F, N), PartPose.offsetAndRotation(-13.625F, -15.275F, -14.45F, 1.5403F, 1.5286F, 1.6012F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(206, 118).addBox(-3.6682F, -2.8778F, 0.0F, 7.3428F, 5.9051F, 0.0F, N), PartPose.offsetAndRotation(13.625F, -15.275F, -14.45F, 1.5403F, -1.5286F, -1.6012F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(68, 180).addBox(-3.95F, -0.8189F, 0.0F, 7.9F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(-13.375F, -7.6F, -6.85F, 0.2154F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(84, 180).addBox(-3.95F, -0.8189F, 0.0F, 7.9F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(13.375F, -7.6F, -6.85F, 0.2154F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(179, 124).addBox(-3.95F, -2.0039F, 0.0F, 7.9F, 4.0078F, 0.0F, N), PartPose.offsetAndRotation(-13.675F, -10.4F, -6.85F, 0.0624F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(195, 124).addBox(-3.95F, -2.0039F, 0.0F, 7.9F, 4.0078F, 0.0F, N), PartPose.offsetAndRotation(13.675F, -10.4F, -6.85F, 0.0624F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(190, 113).addBox(-3.95F, -2.8554F, 0.0F, 7.9F, 5.7107F, 0.0F, N), PartPose.offsetAndRotation(-13.625F, -15.25F, -6.85F, -0.0613F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(64, 114).addBox(-3.95F, -2.8554F, 0.0F, 7.9F, 5.7107F, 0.0F, N), PartPose.offsetAndRotation(13.625F, -15.25F, -6.85F, -0.0613F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(100, 180).addBox(-3.95F, -0.8189F, 0.0F, 7.9F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(-13.375F, -7.6F, 1.05F, 0.2154F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(116, 180).addBox(-3.95F, -0.8189F, 0.0F, 7.9F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(13.375F, -7.6F, 1.05F, 0.2154F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(211, 124).addBox(-3.95F, -2.0039F, 0.0F, 7.9F, 4.0078F, 0.0F, N), PartPose.offsetAndRotation(-13.675F, -10.4F, 1.05F, 0.0624F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(227, 124).addBox(-3.95F, -2.0039F, 0.0F, 7.9F, 4.0078F, 0.0F, N), PartPose.offsetAndRotation(13.675F, -10.4F, 1.05F, 0.0624F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(80, 114).addBox(-3.95F, -2.8554F, 0.0F, 7.9F, 5.7107F, 0.0F, N), PartPose.offsetAndRotation(-13.625F, -15.25F, 1.05F, -0.0613F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(96, 114).addBox(-3.95F, -2.8554F, 0.0F, 7.9F, 5.7107F, 0.0F, N), PartPose.offsetAndRotation(13.625F, -15.25F, 1.05F, -0.0613F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(125, 176).addBox(-6.0F, -0.8189F, 0.0F, 12.0F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(-13.375F, -7.6F, 11.0F, 0.2154F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(149, 176).addBox(-6.0F, -0.8189F, 0.0F, 12.0F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(13.375F, -7.6F, 11.0F, 0.2154F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(181, 119).addBox(-6.0F, -2.0039F, 0.0F, 12.0F, 4.0078F, 0.0F, N), PartPose.offsetAndRotation(-13.675F, -10.4F, 11.0F, 0.0624F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(76, 120).addBox(-6.0F, -2.0039F, 0.0F, 12.0F, 4.0078F, 0.0F, N), PartPose.offsetAndRotation(13.675F, -10.4F, 11.0F, 0.0624F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(0, 111).addBox(-6.0F, -2.8554F, 0.0F, 12.0F, 5.7107F, 0.0F, N), PartPose.offsetAndRotation(-13.625F, -15.25F, 11.0F, -0.0613F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(126, 113).addBox(-6.0F, -2.8554F, 0.0F, 12.0F, 5.7107F, 0.0F, N), PartPose.offsetAndRotation(13.625F, -15.25F, 11.0F, -0.0613F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(110, 178).addBox(-5.0569F, -0.8175F, 0.0F, 10.1138F, 1.635F, 0.0F, N), PartPose.offsetAndRotation(-13.375F, -7.9F, 22.0F, 1.7865F, 1.5109F, 1.5708F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(131, 178).addBox(-5.0569F, -0.8175F, 0.0F, 10.1138F, 1.635F, 0.0F, N), PartPose.offsetAndRotation(13.375F, -7.9F, 22.0F, 1.7865F, -1.5109F, -1.5708F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(100, 120).addBox(-5.1019F, -2.1497F, 0.0F, 10.2216F, 4.0006F, 0.0F, N), PartPose.offsetAndRotation(-13.675F, -10.55F, 22.0F, 1.6046F, 1.511F, 1.5371F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(0, 123).addBox(-5.1198F, -2.1497F, 0.0F, 10.2216F, 4.0006F, 0.0F, N), PartPose.offsetAndRotation(13.675F, -10.55F, 22.0F, 1.6046F, -1.511F, -1.5371F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(24, 114).addBox(-5.0F, -2.8554F, 0.0F, 10.0F, 5.7107F, 0.0F, N), PartPose.offsetAndRotation(-13.625F, -15.25F, 22.0F, -0.0613F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(44, 114).addBox(-5.0F, -2.8554F, 0.0F, 10.0F, 5.7107F, 0.0F, N), PartPose.offsetAndRotation(13.625F, -15.25F, 22.0F, -0.0613F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(95, 139).addBox(-13.7F, -1.8F, 0.0F, 27.4F, 3.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -10.8F, 27.8F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(35, 108).addBox(-13.7F, -2.8F, 0.0F, 27.4F, 5.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -15.4F, 27.8F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(28, 24).addBox(-5.763F, -7.9151F, 0.0F, 13.072F, 13.5078F, 0.0F, N), PartPose.offsetAndRotation(12.9262F, -23.7467F, -6.0133F, -1.5708F, -1.5656F, 1.4922F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(226, 29).addBox(-7.3091F, -7.9151F, 0.0F, 13.072F, 13.5078F, 0.0F, N), PartPose.offsetAndRotation(-12.9262F, -23.7467F, -6.0133F, -1.5708F, 1.5656F, -1.4922F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(55, 32).addBox(-6.5683F, -6.8046F, 0.0F, 13.1367F, 13.5754F, 0.0F, N), PartPose.offsetAndRotation(12.8394F, -24.85F, 7.8F, -1.5708F, -1.5656F, 1.4922F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(82, 32).addBox(-6.5684F, -6.8046F, 0.0F, 13.1367F, 13.5754F, 0.0F, N), PartPose.offsetAndRotation(-12.8394F, -24.85F, 7.8F, -1.5708F, 1.5656F, -1.4922F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(109, 32).addBox(-7.6011F, -7.9935F, 0.0F, 13.1318F, 13.6367F, 0.0F, N), PartPose.offsetAndRotation(12.9336F, -23.6533F, 21.8933F, -1.5708F, -1.5656F, 1.4922F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(136, 32).addBox(-5.5307F, -7.9935F, 0.0F, 13.1318F, 13.6367F, 0.0F, N), PartPose.offsetAndRotation(-12.9336F, -23.6533F, 21.8933F, -1.5708F, 1.5656F, -1.4922F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(79, 172).addBox(-6.3349F, -0.9882F, 0.0F, 12.6696F, 1.9764F, 0.0F, N), PartPose.offsetAndRotation(12.2961F, -25.4F, -10.5F, 0.0F, 0.2067F, 1.5708F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(105, 172).addBox(-6.3348F, -0.9882F, 0.0F, 12.6696F, 1.9764F, 0.0F, N), PartPose.offsetAndRotation(-12.2961F, -25.4F, -10.5F, 0.0F, 0.2067F, 1.5708F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(131, 172).addBox(-6.3285F, -0.9961F, 0.0F, 12.657F, 1.9921F, 0.0F, N), PartPose.offsetAndRotation(12.3039F, -25.3F, 26.8F, -3.1416F, -0.095F, 1.5708F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(157, 172).addBox(-6.3285F, -0.9961F, 0.0F, 12.657F, 1.9921F, 0.0F, N), PartPose.offsetAndRotation(-12.3039F, -25.3F, 26.8F, -3.1416F, -0.095F, 1.5708F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(217, 176).addBox(-5.5F, -0.853F, 0.0F, 11.0F, 1.7061F, 0.0F, N), PartPose.offsetAndRotation(-11.6F, -32.1875F, -2.5F, -0.9625F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(0, 178).addBox(-5.5F, -0.853F, 0.0F, 11.0F, 1.7061F, 0.0F, N), PartPose.offsetAndRotation(11.6F, -32.1875F, -2.5F, -0.9625F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(233, 143).addBox(-5.5F, -1.5088F, 0.0F, 11.0F, 3.0176F, 0.0F, N), PartPose.offsetAndRotation(-9.4F, -32.8375F, -2.5F, -1.4629F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(54, 144).addBox(-5.5F, -1.5088F, 0.0F, 11.0F, 3.0176F, 0.0F, N), PartPose.offsetAndRotation(9.4F, -32.8375F, -2.5F, -1.6787F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(180, 69).addBox(-7.9F, -5.5F, 0.0F, 15.8F, 11.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -33.0F, -2.5F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(22, 178).addBox(-5.5F, -0.853F, 0.0F, 11.0F, 1.7061F, 0.0F, N), PartPose.offsetAndRotation(-11.6F, -32.1875F, 8.5F, -0.9625F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(44, 178).addBox(-5.5F, -0.853F, 0.0F, 11.0F, 1.7061F, 0.0F, N), PartPose.offsetAndRotation(11.6F, -32.1875F, 8.5F, -0.9625F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(76, 147).addBox(-5.5F, -1.5088F, 0.0F, 11.0F, 3.0176F, 0.0F, N), PartPose.offsetAndRotation(-9.4F, -32.8375F, 8.5F, -1.4629F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(98, 147).addBox(-5.5F, -1.5088F, 0.0F, 11.0F, 3.0176F, 0.0F, N), PartPose.offsetAndRotation(9.4F, -32.8375F, 8.5F, -1.6787F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(212, 69).addBox(-7.9F, -5.5F, 0.0F, 15.8F, 11.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -33.0F, 8.5F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(66, 178).addBox(-5.5F, -0.853F, 0.0F, 11.0F, 1.7061F, 0.0F, N), PartPose.offsetAndRotation(-11.6F, -32.1875F, 19.5F, -0.9625F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(88, 178).addBox(-5.5F, -0.853F, 0.0F, 11.0F, 1.7061F, 0.0F, N), PartPose.offsetAndRotation(11.6F, -32.1875F, 19.5F, -0.9625F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(120, 147).addBox(-5.5F, -1.5088F, 0.0F, 11.0F, 3.0176F, 0.0F, N), PartPose.offsetAndRotation(-9.4F, -32.8375F, 19.5F, -1.4629F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(142, 147).addBox(-5.5F, -1.5088F, 0.0F, 11.0F, 3.0176F, 0.0F, N), PartPose.offsetAndRotation(9.4F, -32.8375F, 19.5F, -1.6787F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(44, 72).addBox(-7.9F, -5.5F, 0.0F, 15.8F, 11.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -33.0F, 19.5F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(64, 164).addBox(-12.3F, -0.922F, 0.0F, 24.6F, 1.8439F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -32.3F, -8.6F, -0.7086F, 0.0F, 0.0F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(114, 164).addBox(-12.3F, -0.922F, 0.0F, 24.6F, 1.8439F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -32.3F, 25.6F, 2.433F, 0.0F, 3.1416F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(162, 184).addBox(-12.8F, -9.0F, -28.4F, 25.6F, 1.0F, 0.0F, N)
            .texOffs(109, 184).addBox(-13.1F, -18.0F, -28.4F, 26.2F, 0.8F, 0.0F, N)
            .texOffs(0, 185).addBox(-12.7F, -18.4F, -28.4F, 25.4F, 0.4F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(92, 182).addBox(-1.1806F, -0.7086F, 0.0F, 2.0936F, 1.3002F, 0.0F, N), PartPose.offsetAndRotation(-12.8375F, -8.05F, -28.0F, -0.4147F, 0.586F, -1.0226F));
        body_detail.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(97, 182).addBox(-0.913F, -0.7086F, 0.0F, 2.0936F, 1.3002F, 0.0F, N), PartPose.offsetAndRotation(12.8375F, -8.05F, -28.0F, -0.4147F, -0.586F, 1.0226F));
        body_detail.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(197, 180).addBox(-2.2846F, -0.4804F, 0.0F, 4.5628F, 1.0017F, 0.0F, N), PartPose.offsetAndRotation(-13.2375F, -10.7F, -28.0F, 0.9926F, 0.0085F, 1.4842F));
        body_detail.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(207, 180).addBox(-2.2782F, -0.4804F, 0.0F, 4.5628F, 1.0017F, 0.0F, N), PartPose.offsetAndRotation(13.2375F, -10.7F, -28.0F, 0.9926F, -0.0085F, -1.4842F));
        body_detail.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(160, 186).addBox(-2.6894F, -0.4223F, 0.0F, 5.3107F, 0.8732F, 0.0F, N), PartPose.offsetAndRotation(-13.2875F, -15.075F, -28.0F, -1.2427F, 0.0057F, -1.5215F));
        body_detail.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(171, 186).addBox(-2.6213F, -0.4223F, 0.0F, 5.3107F, 0.8732F, 0.0F, N), PartPose.offsetAndRotation(13.2875F, -15.075F, -28.0F, -1.2427F, -0.0057F, 1.5215F));
        body_detail.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(74, 187).addBox(-0.723F, -0.4126F, 0.0F, 1.4131F, 0.8483F, 0.0F, N), PartPose.offsetAndRotation(-12.9875F, -17.875F, -28.0F, 0.766F, 0.9297F, 1.2916F));
        body_detail.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(77, 187).addBox(-0.6901F, -0.4126F, 0.0F, 1.4131F, 0.8483F, 0.0F, N), PartPose.offsetAndRotation(12.9875F, -17.875F, -28.0F, 0.766F, -0.9297F, -1.2916F));
        body_detail.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(177, 185).addBox(-4.8138F, -0.4827F, 0.0F, 9.6276F, 0.9654F, 0.0F, N), PartPose.offsetAndRotation(-13.175F, -18.3F, -22.8F, 0.6116F, 1.5333F, 0.9828F));
        body_detail.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(197, 185).addBox(-4.8138F, -0.4827F, 0.0F, 9.6276F, 0.9654F, 0.0F, N), PartPose.offsetAndRotation(13.175F, -18.3F, -22.8F, 0.6116F, -1.5333F, -0.9828F));
        body_detail.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(68, 186).addBox(-3.5722F, -0.4825F, 0.0F, 7.1443F, 0.9649F, 0.0F, N), PartPose.offsetAndRotation(-13.275F, -18.6F, -14.45F, 1.1996F, 1.5286F, 1.5708F));
        body_detail.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(83, 186).addBox(-3.5722F, -0.4825F, 0.0F, 7.1443F, 0.9649F, 0.0F, N), PartPose.offsetAndRotation(13.275F, -18.6F, -14.45F, 1.1996F, -1.5286F, -1.5708F));
        body_detail.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(112, 186).addBox(-3.0051F, -0.0501F, 0.0F, 5.9104F, 0.1005F, 0.0F, N), PartPose.offsetAndRotation(-13.625F, -15.3F, -10.85F, 1.631F, -0.0001F, 1.6311F));
        body_detail.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(124, 186).addBox(-2.9053F, -0.0501F, 0.0F, 5.9104F, 0.1005F, 0.0F, N), PartPose.offsetAndRotation(13.625F, -15.3F, -10.85F, 1.631F, 0.0001F, -1.6311F));
        body_detail.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(80, 187).addBox(-0.576F, -0.0618F, 0.0F, 1.1521F, 0.1235F, 0.0F, N), PartPose.offsetAndRotation(-13.275F, -18.65F, -10.85F, 2.198F, 0.0F, 1.9417F));
        body_detail.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(83, 187).addBox(-0.576F, -0.0618F, 0.0F, 1.1521F, 0.1235F, 0.0F, N), PartPose.offsetAndRotation(13.275F, -18.65F, -10.85F, 2.198F, 0.0F, -1.9417F));
        body_detail.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(237, 185).addBox(-3.95F, -0.4828F, 0.0F, 7.9F, 0.9657F, 0.0F, N), PartPose.offsetAndRotation(-13.275F, -18.55F, -6.85F, -0.3709F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(20, 186).addBox(-3.95F, -0.4828F, 0.0F, 7.9F, 0.9657F, 0.0F, N), PartPose.offsetAndRotation(13.275F, -18.55F, -6.85F, -0.3709F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(36, 186).addBox(-3.95F, -0.4828F, 0.0F, 7.9F, 0.9657F, 0.0F, N), PartPose.offsetAndRotation(-13.275F, -18.55F, 1.05F, -0.3709F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(52, 186).addBox(-3.95F, -0.4828F, 0.0F, 7.9F, 0.9657F, 0.0F, N), PartPose.offsetAndRotation(13.275F, -18.55F, 1.05F, -0.3709F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(129, 185).addBox(-6.0F, -0.4828F, 0.0F, 12.0F, 0.9657F, 0.0F, N), PartPose.offsetAndRotation(-13.275F, -18.55F, 11.0F, -0.3709F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(153, 185).addBox(-6.0F, -0.4828F, 0.0F, 12.0F, 0.9657F, 0.0F, N), PartPose.offsetAndRotation(13.275F, -18.55F, 11.0F, -0.3709F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(217, 185).addBox(-5.0F, -0.4828F, 0.0F, 10.0F, 0.9657F, 0.0F, N), PartPose.offsetAndRotation(-13.275F, -18.55F, 22.0F, -0.3709F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(0, 186).addBox(-5.0F, -0.4828F, 0.0F, 10.0F, 0.9657F, 0.0F, N), PartPose.offsetAndRotation(13.275F, -18.55F, 22.0F, -0.3709F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(66, 187).addBox(-0.9489F, -0.4459F, 0.0F, 1.6349F, 0.8563F, 0.0F, N), PartPose.offsetAndRotation(-13.3125F, -8.35F, 27.4F, -1.83F, -0.025F, -1.8801F));
        body_detail.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(70, 187).addBox(-0.686F, -0.4459F, 0.0F, 1.6349F, 0.8563F, 0.0F, N), PartPose.offsetAndRotation(13.3125F, -8.35F, 27.4F, -1.83F, 0.025F, 1.8801F));
        body_detail.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(240, 186).addBox(-1.7549F, -0.402F, 0.0F, 3.6054F, 0.8071F, 0.0F, N), PartPose.offsetAndRotation(-13.6375F, -10.75F, 27.4F, -1.672F, -0.0009F, -1.6349F));
        body_detail.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(248, 186).addBox(-1.8506F, -0.402F, 0.0F, 3.6054F, 0.8071F, 0.0F, N), PartPose.offsetAndRotation(13.6375F, -10.75F, 27.4F, -1.672F, 0.0009F, 1.6349F));
        body_detail.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(136, 186).addBox(-2.9288F, -0.4051F, 0.0F, 5.8027F, 0.8054F, 0.0F, N), PartPose.offsetAndRotation(-13.6375F, -15.325F, 27.4F, -1.5321F, 0.0008F, -1.531F));
        body_detail.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(148, 186).addBox(-2.8739F, -0.4051F, 0.0F, 5.8027F, 0.8054F, 0.0F, N), PartPose.offsetAndRotation(13.6375F, -15.325F, 27.4F, -1.5321F, -0.0008F, 1.531F));
        body_detail.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(86, 187).addBox(-0.4905F, -0.4122F, 0.0F, 0.9698F, 0.8146F, 0.0F, N), PartPose.offsetAndRotation(-13.3125F, -18.575F, 27.4F, -1.4594F, -0.0103F, -1.1083F));
        body_detail.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(88, 187).addBox(-0.4792F, -0.4122F, 0.0F, 0.9698F, 0.8146F, 0.0F, N), PartPose.offsetAndRotation(13.3125F, -18.575F, 27.4F, -1.4594F, 0.0103F, 1.1083F));
        body_detail.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(214, 184).addBox(-6.5517F, -0.4468F, 0.0F, 13.1058F, 0.8563F, 0.0F, N), PartPose.offsetAndRotation(-6.55F, -19.0875F, 27.4F, -1.7861F, 0.0028F, -0.014F));
        body_detail.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(102, 185).addBox(-6.5541F, -0.4468F, 0.0F, 13.1058F, 0.8563F, 0.0F, N), PartPose.offsetAndRotation(6.55F, -19.0875F, 27.4F, -1.7861F, -0.0028F, 0.014F));
        body_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(55, 184).addBox(-13.5F, -0.5F, 0.0F, 27.0F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -8.5F, 27.8F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(0, 184).addBox(-13.6F, -0.4F, 0.0F, 27.2F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -18.6F, 27.8F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(164, 170).addBox(-6.3536F, -0.3F, -0.3F, 12.7072F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.6161F, -25.4F, -10.5F, -1.5708F, 0.2061F, 1.4922F));
        body_detail.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(191, 170).addBox(-6.3536F, -0.3F, -0.3F, 12.7072F, 0.6F, 0.6F, NSWEU), PartPose.offsetAndRotation(-12.6161F, -25.4F, -10.5F, -1.5708F, 0.2061F, 1.6494F));
        body_detail.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(218, 170).addBox(-6.3479F, -0.3F, -0.3F, 12.6958F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.6239F, -25.3F, 26.8F, -1.5708F, -0.0947F, 1.4922F));
        body_detail.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(0, 172).addBox(-6.348F, -0.3F, -0.3F, 12.6958F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.6239F, -25.3F, 26.8F, -1.5708F, -0.0947F, 1.6494F));
        body_detail.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(28, 187).addBox(-0.9531F, -0.3204F, 0.0F, 2.1344F, 0.9614F, 0.0F, N), PartPose.offsetAndRotation(11.8333F, -31.9917F, -8.4F, 1.4882F, -0.5971F, -2.4868F));
        body_detail.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(182, 186).addBox(-2.5444F, -0.6371F, 0.0F, 4.7707F, 0.9556F, 0.0F, N), PartPose.offsetAndRotation(10.3667F, -32.425F, -8.4F, -0.8921F, 0.2543F, 0.3081F));
        body_detail.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(33, 187).addBox(-1.1813F, -0.3204F, 0.0F, 2.1344F, 0.9614F, 0.0F, N), PartPose.offsetAndRotation(-11.8333F, -31.9917F, -8.4F, 1.4882F, 0.5971F, 2.4868F));
        body_detail.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(192, 186).addBox(-2.2264F, -0.6371F, 0.0F, 4.7707F, 0.9556F, 0.0F, N), PartPose.offsetAndRotation(-10.3667F, -32.425F, -8.4F, -0.8921F, -0.2543F, -0.3081F));
        body_detail.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(38, 187).addBox(-1.1812F, -0.3204F, 0.0F, 2.1344F, 0.9614F, 0.0F, N), PartPose.offsetAndRotation(11.8333F, -31.9917F, 25.4F, -1.6534F, -0.5971F, 0.6548F));
        body_detail.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(202, 186).addBox(-2.2265F, -0.6371F, 0.0F, 4.7707F, 0.9556F, 0.0F, N), PartPose.offsetAndRotation(10.3667F, -32.425F, 25.4F, 2.2495F, 0.2543F, -2.8335F));
        body_detail.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(43, 187).addBox(-0.9532F, -0.3204F, 0.0F, 2.1344F, 0.9614F, 0.0F, N), PartPose.offsetAndRotation(-11.8333F, -31.9917F, 25.4F, -1.6534F, 0.5971F, -0.6548F));
        body_detail.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(212, 186).addBox(-2.5443F, -0.6371F, 0.0F, 4.7707F, 0.9556F, 0.0F, N), PartPose.offsetAndRotation(-10.3667F, -32.425F, 25.4F, 2.2495F, -0.2543F, 2.8335F));
        PartDefinition hood = body.addOrReplaceChild("hood", CubeListBuilder.create(), PartPose.offset(0.0F, -19.7F, -10.9F));
        hood.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(146, 81).addBox(-6.598F, -4.8033F, 0.0F, 13.1095F, 9.6082F, 0.0F, N), PartPose.offsetAndRotation(-6.5F, 0.725F, -11.9F, -1.534F, -0.0001F, -0.0346F));
        hood.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(43, 83).addBox(-6.5114F, -4.8033F, 0.0F, 13.1095F, 9.6082F, 0.0F, N), PartPose.offsetAndRotation(6.5F, 0.725F, -11.9F, -1.534F, 0.0001F, 0.0346F));
        hood.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(216, 91).addBox(-6.5605F, -3.5532F, 0.0F, 13.121F, 7.1063F, 0.0F, N), PartPose.offsetAndRotation(-6.55F, 0.4F, -3.55F, -1.5286F, 0.0F, -0.0381F));
        hood.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(101, 92).addBox(-6.5605F, -3.5532F, 0.0F, 13.121F, 7.1063F, 0.0F, N), PartPose.offsetAndRotation(6.55F, 0.4F, -3.55F, -1.5286F, 0.0F, 0.0381F));
        hood.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(235, 56).addBox(0.0F, -5.7F, -0.6F, 6.6F, 11.4F, 1.2F, NSEDU)
            .texOffs(96, 59).addBox(-6.6F, -5.7F, -0.6F, 6.6F, 11.4F, 1.2F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.2F, -8.4F, -1.5429F, 0.0F, 0.0F));
        PartDefinition hood_detail = hood.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        hood_detail.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(27, 172).addBox(-6.4938F, -0.5008F, 0.0F, 12.9062F, 1.0036F, 0.0F, N), PartPose.offsetAndRotation(-6.4F, 1.2F, -17.1F, -0.925F, 0.0001F, -0.0312F));
        hood_detail.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(53, 172).addBox(-6.4124F, -0.5008F, 0.0F, 12.9062F, 1.0036F, 0.0F, N), PartPose.offsetAndRotation(6.4F, 1.2F, -17.1F, -0.925F, -0.0001F, 0.0312F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(0, 96).addBox(0.0F, -17.6F, -29.0F, 12.4F, 6.6F, 0.8F, NSEDU)
            .texOffs(216, 99).addBox(-12.4F, -17.6F, -29.0F, 12.4F, 6.6F, 0.8F, NSWDU)
            .texOffs(249, 151).addBox(11.5F, -19.9F, -27.0F, 1.8F, 1.3F, 1.6F, CubeDeformation.NONE)
            .texOffs(249, 154).addBox(-13.3F, -19.9F, -27.0F, 1.8F, 1.3F, 1.6F, CubeDeformation.NONE)
            .texOffs(148, 100).addBox(0.0F, -10.4F, -33.0F, 15.0F, 3.2F, 3.6F, NSEDU)
            .texOffs(36, 101).addBox(-15.0F, -10.4F, -33.0F, 15.0F, 3.2F, 3.6F, NSWDU)
            .texOffs(30, 144).addBox(-4.4F, -11.4F, -32.4F, 8.8F, 1.0F, 2.8F, NSWED)
            .texOffs(221, 147).addBox(-2.6F, -12.8F, -31.9F, 5.2F, 1.8F, 1.8F, ND)
            .texOffs(106, 125).addBox(-4.2F, -13.0F, -32.2F, 1.6F, 2.1F, 2.4F, NSWD)
            .texOffs(0, 128).addBox(2.6F, -13.0F, -32.2F, 1.6F, 2.1F, 2.4F, NSED)
            .texOffs(112, 155).addBox(-2.2F, -9.6F, -33.4F, 4.4F, 1.6F, 0.5F, NWEDU)
            .texOffs(56, 148).addBox(3.3F, -10.4F, -33.05F, 6.2F, 3.2F, 0.3F, NWDU)
            .texOffs(88, 155).addBox(3.7F, -10.0F, -33.25F, 5.4F, 2.4F, 0.4F, NWEDU)
            .texOffs(202, 100).addBox(-14.5F, -36.2F, -11.2F, 2.6F, 3.0F, 3.2F, CubeDeformation.NONE)
            .texOffs(164, 147).addBox(0.0F, -37.0F, -9.6F, 9.0F, 2.4F, 1.4F, NSEDU)
            .texOffs(185, 147).addBox(-9.0F, -37.0F, -9.6F, 9.0F, 2.4F, 1.4F, NSWDU)
            .texOffs(101, 83).addBox(-9.0F, -39.4F, 12.8F, 6.0F, 5.3F, 3.0F, CubeDeformation.NONE)
            .texOffs(0, 87).addBox(-9.0F, -39.4F, 16.4F, 6.0F, 5.3F, 3.0F, CubeDeformation.NONE)
            .texOffs(234, 118).addBox(-5.0F, -19.6F, 27.4F, 4.8F, 4.0F, 1.6F, NWEDU)
            .texOffs(243, 89).addBox(-13.7F, -18.3F, 27.7F, 2.1F, 7.0F, 0.68F, CubeDeformation.NONE)
            .texOffs(249, 89).addBox(11.6F, -18.3F, 27.7F, 2.1F, 7.0F, 0.68F, CubeDeformation.NONE)
            .texOffs(90, 108).addBox(0.0F, -10.4F, 27.8F, 15.0F, 3.2F, 2.6F, NSEDU)
            .texOffs(208, 112).addBox(-15.0F, -10.4F, 27.8F, 15.0F, 3.2F, 2.6F, NSWDU)
            .texOffs(206, 147).addBox(-3.4F, -10.4F, 30.25F, 6.8F, 3.2F, 0.3F, SWEDU)
            .texOffs(75, 155).addBox(-3.0F, -10.0F, 30.35F, 6.0F, 2.4F, 0.4F, SWEDU)
            .texOffs(0, 38).addBox(-12.6F, -19.2F, -11.0F, 25.2F, 11.8F, 0.6F, NSWEU)
            .texOffs(148, 107).addBox(-12.6F, -20.8F, -12.2F, 25.2F, 1.2F, 4.4F, CubeDeformation.NONE)
            .texOffs(125, 119).addBox(-12.6F, -19.6F, -11.0F, 25.2F, 2.2F, 2.8F, NS)
            .texOffs(150, 139).addBox(-12.6F, -17.4F, -11.0F, 25.2F, 1.6F, 2.0F, NS)
            .texOffs(161, 124).addBox(3.0F, -21.8F, -10.2F, 6.0F, 1.6F, 2.7F, NSWED)
            .texOffs(36, 93).addBox(-11.1F, -9.6F, 7.3F, 22.2F, 1.6F, 5.9F, NSWEU)
            .texOffs(0, 64).addBox(-11.0F, -13.6F, 19.0F, 7.0F, 5.6F, 6.0F, NSWE), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(68, 18).addBox(-19.8137F, -8.7873F, 0.0F, 39.2005F, 13.6367F, 0.0F, N), PartPose.offsetAndRotation(12.5417F, -22.898F, 8.0333F, -1.5708F, -1.5656F, 1.4922F));
        trim.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(147, 18).addBox(-19.3868F, -8.7873F, 0.0F, 39.2005F, 13.6367F, 0.0F, N), PartPose.offsetAndRotation(-12.5417F, -22.898F, 8.0333F, -1.5708F, 1.5656F, -1.4922F));
        trim.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(0, 76).addBox(-5.95F, -5.0155F, 0.0F, 11.2F, 10.031F, 0.0F, N), PartPose.offsetAndRotation(12.5967F, -25.3843F, -3.45F, -0.0786F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(180, 80).addBox(-5.25F, -5.0155F, 0.0F, 11.2F, 10.031F, 0.0F, N), PartPose.offsetAndRotation(-12.5967F, -25.3843F, -3.45F, -0.0786F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(23, 76).addBox(-4.9F, -5.0155F, 0.0F, 9.8F, 10.031F, 0.0F, N), PartPose.offsetAndRotation(12.5967F, -25.3843F, 8.7F, -0.0786F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(203, 80).addBox(-4.9F, -5.0155F, 0.0F, 9.8F, 10.031F, 0.0F, N), PartPose.offsetAndRotation(-12.5967F, -25.3843F, 8.7F, -0.0786F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(223, 80).addBox(-4.4F, -5.0155F, 0.0F, 8.8F, 10.031F, 0.0F, N), PartPose.offsetAndRotation(12.5967F, -25.3843F, 20.0F, -0.0786F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(128, 81).addBox(-4.4F, -5.0155F, 0.0F, 8.8F, 10.031F, 0.0F, N), PartPose.offsetAndRotation(-12.5967F, -25.3843F, 20.0F, -0.0786F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(178, 43).addBox(-12.4843F, -6.3348F, 0.0F, 24.9685F, 12.6696F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -25.3754F, -10.3826F, -0.2067F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(52, 46).addBox(-12.5F, -6.3285F, 0.0F, 25.0F, 12.657F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -25.2886F, 26.6805F, 3.0466F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-17.0F, -11.8F, 0.0F, 34.0F, 23.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -31.35F, 8.5F, 1.5708F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(124, 129).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(14.6F, -7.0F, -18.0F, 0.0F, 0.0403F, -1.5708F));
        trim.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(132, 129).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(14.6F, -7.0F, -18.0F, 0.0F, -0.2282F, -1.5708F));
        trim.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(140, 129).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(14.6F, -7.0F, -18.0F, 0.0F, -0.4967F, -1.5708F));
        trim.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(148, 129).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(14.6F, -7.0F, -18.0F, 0.0F, -0.7653F, -1.5708F));
        trim.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(156, 129).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(14.6F, -7.0F, -18.0F, 0.0F, -1.0338F, -1.5708F));
        trim.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(164, 129).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(14.6F, -7.0F, -18.0F, 0.0F, -1.3023F, -1.5708F));
        trim.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(172, 129).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(14.6F, -7.0F, -18.0F, -1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(180, 129).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(14.6F, -7.0F, -18.0F, -3.1416F, -1.3023F, 1.5708F));
        trim.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(188, 129).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(14.6F, -7.0F, -18.0F, -3.1416F, -1.0338F, 1.5708F));
        trim.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(196, 129).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(14.6F, -7.0F, -18.0F, -3.1416F, -0.7653F, 1.5708F));
        trim.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(204, 129).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(14.6F, -7.0F, -18.0F, -3.1416F, -0.4967F, 1.5708F));
        trim.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(212, 129).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(14.6F, -7.0F, -18.0F, -3.1416F, -0.2282F, 1.5708F));
        trim.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(220, 129).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.6F, -7.0F, -18.0F, -3.1416F, 0.0403F, 1.5708F));
        trim.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(228, 129).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -18.0F, 0.0F, 0.0403F, -1.5708F));
        trim.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(236, 129).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -18.0F, 0.0F, -0.2282F, -1.5708F));
        trim.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(244, 129).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -18.0F, 0.0F, -0.4967F, -1.5708F));
        trim.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(18, 130).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -18.0F, 0.0F, -0.7653F, -1.5708F));
        trim.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(26, 130).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -18.0F, 0.0F, -1.0338F, -1.5708F));
        trim.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(34, 130).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -18.0F, 0.0F, -1.3023F, -1.5708F));
        trim.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(42, 130).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -18.0F, -1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(50, 130).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -18.0F, -3.1416F, -1.3023F, 1.5708F));
        trim.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(58, 130).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -18.0F, -3.1416F, -1.0338F, 1.5708F));
        trim.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(66, 130).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -18.0F, -3.1416F, -0.7653F, 1.5708F));
        trim.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(74, 130).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -18.0F, -3.1416F, -0.4967F, 1.5708F));
        trim.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(82, 130).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWD), PartPose.offsetAndRotation(-14.6F, -7.0F, -18.0F, -3.1416F, -0.2282F, 1.5708F));
        trim.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(90, 130).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.6F, -7.0F, -18.0F, -3.1416F, 0.0403F, 1.5708F));
        trim.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSWD), PartPose.offsetAndRotation(11.5F, -7.0F, -18.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSD), PartPose.offsetAndRotation(11.5F, -7.0F, -18.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSD), PartPose.offsetAndRotation(11.5F, -7.0F, -18.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSD), PartPose.offsetAndRotation(11.5F, -7.0F, -18.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, SD), PartPose.offsetAndRotation(11.5F, -7.0F, -18.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSD), PartPose.offsetAndRotation(11.5F, -7.0F, -18.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSD), PartPose.offsetAndRotation(11.5F, -7.0F, -18.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSED), PartPose.offsetAndRotation(11.5F, -7.0F, -18.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(68, 0).addBox(-8.7F, -8.7F, 0.0F, 17.4F, 17.4F, 0.0F, N), PartPose.offsetAndRotation(9.4F, -7.0F, -18.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSWU), PartPose.offsetAndRotation(-11.5F, -7.0F, -18.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSU), PartPose.offsetAndRotation(-11.5F, -7.0F, -18.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, SU), PartPose.offsetAndRotation(-11.5F, -7.0F, -18.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, SU), PartPose.offsetAndRotation(-11.5F, -7.0F, -18.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSU), PartPose.offsetAndRotation(-11.5F, -7.0F, -18.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, SU), PartPose.offsetAndRotation(-11.5F, -7.0F, -18.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSU), PartPose.offsetAndRotation(-11.5F, -7.0F, -18.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSEU), PartPose.offsetAndRotation(-11.5F, -7.0F, -18.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(103, 0).addBox(-8.7F, -8.7F, 0.0F, 17.4F, 17.4F, 0.0F, N), PartPose.offsetAndRotation(-9.4F, -7.0F, -18.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(98, 130).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(14.6F, -7.0F, 17.0F, 0.0F, 0.0403F, -1.5708F));
        trim.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(106, 130).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWU), PartPose.offsetAndRotation(14.6F, -7.0F, 17.0F, 0.0F, -0.2282F, -1.5708F));
        trim.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(0, 133).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWU), PartPose.offsetAndRotation(14.6F, -7.0F, 17.0F, 0.0F, -0.4967F, -1.5708F));
        trim.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(8, 133).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWU), PartPose.offsetAndRotation(14.6F, -7.0F, 17.0F, 0.0F, -0.7653F, -1.5708F));
        trim.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(114, 134).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWU), PartPose.offsetAndRotation(14.6F, -7.0F, 17.0F, 0.0F, -1.0338F, -1.5708F));
        trim.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(122, 134).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(14.6F, -7.0F, 17.0F, 0.0F, -1.3023F, -1.5708F));
        trim.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(130, 134).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(14.6F, -7.0F, 17.0F, -1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(138, 134).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(14.6F, -7.0F, 17.0F, -3.1416F, -1.3023F, 1.5708F));
        trim.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(146, 134).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(14.6F, -7.0F, 17.0F, -3.1416F, -1.0338F, 1.5708F));
        trim.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(154, 134).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(14.6F, -7.0F, 17.0F, -3.1416F, -0.7653F, 1.5708F));
        trim.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(162, 134).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(14.6F, -7.0F, 17.0F, -3.1416F, -0.4967F, 1.5708F));
        trim.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(170, 134).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(14.6F, -7.0F, 17.0F, -3.1416F, -0.2282F, 1.5708F));
        trim.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(178, 134).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.6F, -7.0F, 17.0F, -3.1416F, 0.0403F, 1.5708F));
        trim.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(186, 134).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(-14.6F, -7.0F, 17.0F, 0.0F, 0.0403F, -1.5708F));
        trim.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(194, 134).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWD), PartPose.offsetAndRotation(-14.6F, -7.0F, 17.0F, 0.0F, -0.2282F, -1.5708F));
        trim.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(202, 134).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWD), PartPose.offsetAndRotation(-14.6F, -7.0F, 17.0F, 0.0F, -0.4967F, -1.5708F));
        trim.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(210, 134).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWD), PartPose.offsetAndRotation(-14.6F, -7.0F, 17.0F, 0.0F, -0.7653F, -1.5708F));
        trim.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(218, 134).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWD), PartPose.offsetAndRotation(-14.6F, -7.0F, 17.0F, 0.0F, -1.0338F, -1.5708F));
        trim.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(226, 134).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(-14.6F, -7.0F, 17.0F, 0.0F, -1.3023F, -1.5708F));
        trim.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(234, 134).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(-14.6F, -7.0F, 17.0F, -1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(242, 134).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(-14.6F, -7.0F, 17.0F, -3.1416F, -1.3023F, 1.5708F));
        trim.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(16, 135).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(-14.6F, -7.0F, 17.0F, -3.1416F, -1.0338F, 1.5708F));
        trim.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(24, 135).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(-14.6F, -7.0F, 17.0F, -3.1416F, -0.7653F, 1.5708F));
        trim.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(32, 135).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(-14.6F, -7.0F, 17.0F, -3.1416F, -0.4967F, 1.5708F));
        trim.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(40, 135).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, NSWDU), PartPose.offsetAndRotation(-14.6F, -7.0F, 17.0F, -3.1416F, -0.2282F, 1.5708F));
        trim.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(48, 135).addBox(-1.2967F, -1.7F, -9.6F, 2.5933F, 3.4F, 1.15F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.6F, -7.0F, 17.0F, -3.1416F, 0.0403F, 1.5708F));
        trim.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSWD), PartPose.offsetAndRotation(11.5F, -7.0F, 17.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSD), PartPose.offsetAndRotation(11.5F, -7.0F, 17.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSD), PartPose.offsetAndRotation(11.5F, -7.0F, 17.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSD), PartPose.offsetAndRotation(11.5F, -7.0F, 17.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSD), PartPose.offsetAndRotation(11.5F, -7.0F, 17.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSD), PartPose.offsetAndRotation(11.5F, -7.0F, 17.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSD), PartPose.offsetAndRotation(11.5F, -7.0F, 17.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSED), PartPose.offsetAndRotation(11.5F, -7.0F, 17.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(138, 0).addBox(-8.7F, -8.7F, 0.0F, 17.4F, 17.4F, 0.0F, N), PartPose.offsetAndRotation(9.4F, -7.0F, 17.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSWU), PartPose.offsetAndRotation(-11.5F, -7.0F, 17.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSU), PartPose.offsetAndRotation(-11.5F, -7.0F, 17.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSU), PartPose.offsetAndRotation(-11.5F, -7.0F, 17.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSU), PartPose.offsetAndRotation(-11.5F, -7.0F, 17.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSU), PartPose.offsetAndRotation(-11.5F, -7.0F, 17.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSU), PartPose.offsetAndRotation(-11.5F, -7.0F, 17.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSU), PartPose.offsetAndRotation(-11.5F, -7.0F, 17.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(97, 125).addBox(-1.9731F, -2.1F, -8.9F, 3.9462F, 4.2F, 0.2F, NSEU), PartPose.offsetAndRotation(-11.5F, -7.0F, 17.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(173, 0).addBox(-8.7F, -8.7F, 0.0F, 17.4F, 17.4F, 0.0F, N), PartPose.offsetAndRotation(-9.4F, -7.0F, 17.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(205, 139).addBox(-26.0F, -8.4F, -6.3F, 13.25F, 1.8F, 1.4F, NSWU)
            .texOffs(53, 140).addBox(-12.75F, -8.4F, -6.3F, 13.25F, 1.8F, 1.4F, NSDU)
            .texOffs(83, 143).addBox(0.5F, -8.4F, -6.3F, 13.25F, 1.8F, 1.4F, NSDU)
            .texOffs(113, 143).addBox(13.75F, -8.4F, -6.3F, 13.25F, 1.8F, 1.4F, NSEDU)
            .texOffs(143, 143).addBox(-26.0F, -8.4F, 4.9F, 13.25F, 1.8F, 1.4F, NSWU)
            .texOffs(173, 143).addBox(-12.75F, -8.4F, 4.9F, 13.25F, 1.8F, 1.4F, NSDU)
            .texOffs(203, 143).addBox(0.5F, -8.4F, 4.9F, 13.25F, 1.8F, 1.4F, NSDU)
            .texOffs(0, 144).addBox(13.75F, -8.4F, 4.9F, 13.25F, 1.8F, 1.4F, NSEDU)
            .texOffs(87, 125).addBox(-16.4F, -18.6F, 13.8F, 4.0F, 3.2F, 1.0F, CubeDeformation.NONE)
            .texOffs(0, 148).addBox(-7.2F, -11.55F, -9.4F, 5.9F, 2.35F, 1.0F, NSD)
            .texOffs(14, 148).addBox(-7.2F, -11.55F, -3.6F, 5.9F, 2.35F, 1.0F, NSED)
            .texOffs(28, 148).addBox(-7.2F, -11.55F, 2.6F, 5.9F, 2.35F, 1.0F, NSED)
            .texOffs(42, 148).addBox(-7.2F, -11.55F, 8.4F, 5.9F, 2.35F, 1.0F, NSD)
            .texOffs(27, 51).addBox(-9.4F, -19.6F, 12.3F, 11.8F, 11.6F, 0.5F, CubeDeformation.NONE)
            .texOffs(210, 56).addBox(-9.4F, -19.6F, -12.8F, 11.8F, 11.6F, 0.5F, CubeDeformation.NONE)
            .texOffs(208, 157).addBox(-8.2F, -11.2F, 12.1F, 2.4F, 2.4F, 0.3F, NED)
            .texOffs(214, 157).addBox(-8.2F, -11.2F, -12.4F, 2.4F, 2.4F, 0.3F, SED)
            .texOffs(52, 59).addBox(3.8F, -19.6F, 12.3F, 10.2F, 11.6F, 0.5F, CubeDeformation.NONE)
            .texOffs(74, 59).addBox(3.8F, -19.6F, -12.8F, 10.2F, 11.6F, 0.5F, CubeDeformation.NONE)
            .texOffs(220, 157).addBox(5.0F, -11.2F, 12.1F, 2.4F, 2.4F, 0.3F, NWED)
            .texOffs(226, 157).addBox(5.0F, -11.2F, -12.4F, 2.4F, 2.4F, 0.3F, SWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(243, 124).addBox(-2.0F, -1.2F, -1.0F, 4.0F, 2.4F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.4F, -9.2F, -30.2F, 0.0F, -1.1519F, 0.0F));
        trim.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(51, 125).addBox(-2.0F, -1.2F, -1.0F, 4.0F, 2.4F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(15.4F, -9.2F, -30.2F, -3.1416F, -1.1519F, 3.1416F));
        trim.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(235, 147).addBox(-2.56F, -0.9F, -0.9F, 5.12F, 1.8F, 1.8F, NDU), PartPose.offsetAndRotation(0.0F, -11.9F, -31.0F, -0.7854F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(208, 0).addBox(1.0F, -22.0F, -38.4F, 9.0F, 10.0F, 4.3F, CubeDeformation.NONE)
            .texOffs(93, 100).addBox(0.8F, -20.6F, -36.2F, 9.4F, 7.2F, 0.6F, CubeDeformation.NONE)
            .texOffs(244, 69).addBox(-15.0F, 0.5F, -6.2F, 2.2F, 8.5F, 1.0F, NSWEU)
            .texOffs(244, 79).addBox(-15.0F, -8.2F, -6.2F, 2.2F, 8.7F, 1.0F, NSWED)
            .texOffs(173, 81).addBox(12.8F, 0.5F, -6.2F, 2.2F, 8.5F, 1.0F, NSWEU)
            .texOffs(70, 83).addBox(12.8F, -8.2F, -6.2F, 2.2F, 8.7F, 1.0F, NSWED)
            .texOffs(228, 43).addBox(0.0F, -1.75F, -7.4F, 12.6F, 12.15F, 0.6F, NSEU)
            .texOffs(102, 46).addBox(0.0F, -13.75F, -7.4F, 12.6F, 12.0F, 0.6F, NSE)
            .texOffs(129, 46).addBox(0.0F, -26.0F, -7.4F, 12.6F, 12.25F, 0.6F, NSED)
            .texOffs(0, 51).addBox(-12.6F, -1.75F, -7.4F, 12.6F, 12.15F, 0.6F, NSWU)
            .texOffs(156, 56).addBox(-12.6F, -13.75F, -7.4F, 12.6F, 12.0F, 0.6F, NSW)
            .texOffs(183, 56).addBox(-12.6F, -26.0F, -7.4F, 12.6F, 12.25F, 0.6F, NSWD)
            .texOffs(163, 32).addBox(-1.9F, -3.0F, -10.6F, 3.8F, 10.6F, 3.2F, NWED)
            .texOffs(10, 104).addBox(-1.7F, -3.0F, -11.9F, 3.4F, 5.5F, 1.3F, NWEDU)
            .texOffs(237, 157).addBox(-0.9F, 2.6F, -10.9F, 1.8F, 2.0F, 0.4F, NWE)
            .texOffs(186, 100).addBox(2.9F, 1.3F, -9.4F, 6.2F, 5.2F, 1.4F, D)
            .texOffs(74, 101).addBox(-9.1F, 1.3F, -9.4F, 6.2F, 5.2F, 1.4F, D)
            .texOffs(18, 87).addBox(3.92F, -13.2F, -11.0F, 7.36F, 6.7F, 1.6F, CubeDeformation.NONE)
            .texOffs(146, 91).addBox(-3.68F, -13.2F, -11.0F, 7.36F, 6.7F, 1.6F, NWEDU)
            .texOffs(164, 91).addBox(-11.28F, -13.2F, -11.0F, 7.36F, 6.7F, 1.6F, NWEDU)
            .texOffs(76, 72).addBox(0.0F, -27.0F, -8.0F, 12.4F, 10.0F, 0.6F, NSEDU)
            .texOffs(102, 72).addBox(-12.4F, -27.0F, -8.0F, 12.4F, 10.0F, 0.6F, NSWDU)
            .texOffs(128, 92).addBox(-11.2F, -25.2F, -14.8F, 7.4F, 6.4F, 1.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(56, 135).addBox(-0.982F, -1.8F, -6.2F, 1.964F, 3.6F, 1.1F, NWDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, 0.1571F));
        trim.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(56, 135).addBox(-0.982F, -1.8F, -6.2F, 1.964F, 3.6F, 1.1F, NWDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, 0.4712F));
        trim.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(56, 135).addBox(-0.982F, -1.8F, -6.2F, 1.964F, 3.6F, 1.1F, NWDU)
            .texOffs(250, 134).addBox(-0.9914F, -1.9F, -3.7F, 1.9828F, 3.8F, 0.8F, SDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, 0.7854F));
        trim.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(56, 135).addBox(-0.982F, -1.8F, -6.2F, 1.964F, 3.6F, 1.1F, NWDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, 1.0996F));
        trim.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(56, 135).addBox(-0.982F, -1.8F, -6.2F, 1.964F, 3.6F, 1.1F, NWDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, 1.4137F));
        trim.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(56, 135).addBox(-0.982F, -1.8F, -6.2F, 1.964F, 3.6F, 1.1F, NWDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, 1.7279F));
        trim.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(56, 135).addBox(-0.982F, -1.8F, -6.2F, 1.964F, 3.6F, 1.1F, NWD), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, 2.042F));
        trim.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(56, 135).addBox(-0.982F, -1.8F, -6.2F, 1.964F, 3.6F, 1.1F, NWD)
            .texOffs(250, 134).addBox(-0.9914F, -1.9F, -3.7F, 1.9828F, 3.8F, 0.8F, SD), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, 2.3562F));
        trim.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(56, 135).addBox(-0.982F, -1.8F, -6.2F, 1.964F, 3.6F, 1.1F, NWD), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, 2.6704F));
        trim.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(56, 135).addBox(-0.982F, -1.8F, -6.2F, 1.964F, 3.6F, 1.1F, NWD), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, 2.9845F));
        trim.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(56, 135).addBox(-0.982F, -1.8F, -6.2F, 1.964F, 3.6F, 1.1F, NWD), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, -2.9845F));
        trim.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(56, 135).addBox(-0.982F, -1.8F, -6.2F, 1.964F, 3.6F, 1.1F, NWD), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, -2.6704F));
        trim.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(56, 135).addBox(-0.982F, -1.8F, -6.2F, 1.964F, 3.6F, 1.1F, NWD)
            .texOffs(250, 134).addBox(-0.9914F, -1.9F, -3.7F, 1.9828F, 3.8F, 0.8F, SD), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, -2.3562F));
        trim.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(56, 135).addBox(-0.982F, -1.8F, -6.2F, 1.964F, 3.6F, 1.1F, NWDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, -2.042F));
        trim.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(56, 135).addBox(-0.982F, -1.8F, -6.2F, 1.964F, 3.6F, 1.1F, NWDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, -1.7279F));
        trim.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(56, 135).addBox(-0.982F, -1.8F, -6.2F, 1.964F, 3.6F, 1.1F, NWDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, -1.4137F));
        trim.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(56, 135).addBox(-0.982F, -1.8F, -6.2F, 1.964F, 3.6F, 1.1F, NWDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, -1.0996F));
        trim.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(56, 135).addBox(-0.982F, -1.8F, -6.2F, 1.964F, 3.6F, 1.1F, NWDU)
            .texOffs(250, 134).addBox(-0.9914F, -1.9F, -3.7F, 1.9828F, 3.8F, 0.8F, SDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, -0.7854F));
        trim.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(56, 135).addBox(-0.982F, -1.8F, -6.2F, 1.964F, 3.6F, 1.1F, NWDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, -0.4712F));
        trim.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(56, 135).addBox(-0.982F, -1.8F, -6.2F, 1.964F, 3.6F, 1.1F, NWDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, -0.1571F));
        trim.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(69, 151).addBox(-2.1F, -5.7F, -0.9028F, 4.2F, 2.1F, 1.8056F, WEDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, 0.1571F, -1.5708F, 0.0F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim = root.getChild("trim");
        trim.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(69, 151).addBox(-2.1F, -5.7F, -0.9028F, 4.2F, 2.1F, 1.8056F, WEDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, 0.4712F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(69, 151).addBox(-2.1F, -5.7F, -0.9028F, 4.2F, 2.1F, 1.8056F, WEDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, 0.7854F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(69, 151).addBox(-2.1F, -5.7F, -0.9028F, 4.2F, 2.1F, 1.8056F, WEDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, 1.0996F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(69, 151).addBox(-2.1F, -5.7F, -0.9028F, 4.2F, 2.1F, 1.8056F, EDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, 1.4137F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(69, 151).addBox(-2.1F, -5.7F, -0.9028F, 4.2F, 2.1F, 1.8056F, EDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, 1.7279F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(69, 151).addBox(-2.1F, -5.7F, -0.9028F, 4.2F, 2.1F, 1.8056F, EDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, 2.042F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(69, 151).addBox(-2.1F, -5.7F, -0.9028F, 4.2F, 2.1F, 1.8056F, EDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, 2.3562F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(69, 151).addBox(-2.1F, -5.7F, -0.9028F, 4.2F, 2.1F, 1.8056F, EDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, 2.6704F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(69, 151).addBox(-2.1F, -5.7F, -0.9028F, 4.2F, 2.1F, 1.8056F, EDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, 2.9845F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(69, 151).addBox(-2.1F, -5.7F, -0.9028F, 4.2F, 2.1F, 1.8056F, EDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -2.9845F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(69, 151).addBox(-2.1F, -5.7F, -0.9028F, 4.2F, 2.1F, 1.8056F, EDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -2.6704F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(69, 151).addBox(-2.1F, -5.7F, -0.9028F, 4.2F, 2.1F, 1.8056F, EDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -2.3562F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(69, 151).addBox(-2.1F, -5.7F, -0.9028F, 4.2F, 2.1F, 1.8056F, EDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -2.042F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(69, 151).addBox(-2.1F, -5.7F, -0.9028F, 4.2F, 2.1F, 1.8056F, EDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.7279F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(69, 151).addBox(-2.1F, -5.7F, -0.9028F, 4.2F, 2.1F, 1.8056F, WEDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.4137F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(69, 151).addBox(-2.1F, -5.7F, -0.9028F, 4.2F, 2.1F, 1.8056F, WEDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.0996F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(69, 151).addBox(-2.1F, -5.7F, -0.9028F, 4.2F, 2.1F, 1.8056F, WEDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -0.7854F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(69, 151).addBox(-2.1F, -5.7F, -0.9028F, 4.2F, 2.1F, 1.8056F, WEDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -0.4712F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(69, 151).addBox(-2.1F, -5.7F, -0.9028F, 4.2F, 2.1F, 1.8056F, WEDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -0.1571F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(0, 104).addBox(-0.9914F, -3.7F, -1.4F, 1.9828F, 3.7F, 2.8F, NS), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, 0.0F, 0.0F, 0.2618F));
        trim.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(0, 104).addBox(-0.9914F, -3.7F, -1.4F, 1.9828F, 3.7F, 2.8F, NS), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, 0.0F, 0.0F, 0.7854F));
        trim.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(0, 104).addBox(-0.9914F, -3.7F, -1.4F, 1.9828F, 3.7F, 2.8F, S), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, 0.0F, 0.0F, 1.309F));
        trim.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(0, 104).addBox(-0.9914F, -3.7F, -1.4F, 1.9828F, 3.7F, 2.8F, S), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, 0.0F, 0.0F, 1.8326F));
        trim.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(0, 104).addBox(-0.9914F, -3.7F, -1.4F, 1.9828F, 3.7F, 2.8F, S), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, 0.0F, 0.0F, 2.3562F));
        trim.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(0, 104).addBox(-0.9914F, -3.7F, -1.4F, 1.9828F, 3.7F, 2.8F, S), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, 0.0F, 0.0F, 2.8798F));
        trim.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(0, 104).addBox(-0.9914F, -3.7F, -1.4F, 1.9828F, 3.7F, 2.8F, S), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, 0.0F, 0.0F, -2.8798F));
        trim.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(0, 104).addBox(-0.9914F, -3.7F, -1.4F, 1.9828F, 3.7F, 2.8F, S), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, 0.0F, 0.0F, -2.3562F));
        trim.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(0, 104).addBox(-0.9914F, -3.7F, -1.4F, 1.9828F, 3.7F, 2.8F, S), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, 0.0F, 0.0F, -1.8326F));
        trim.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(0, 104).addBox(-0.9914F, -3.7F, -1.4F, 1.9828F, 3.7F, 2.8F, S), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, 0.0F, 0.0F, -1.309F));
        trim.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(0, 104).addBox(-0.9914F, -3.7F, -1.4F, 1.9828F, 3.7F, 2.8F, NS), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, 0.0F, 0.0F, -0.7854F));
        trim.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(0, 104).addBox(-0.9914F, -3.7F, -1.4F, 1.9828F, 3.7F, 2.8F, NS), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, 0.0F, 0.0F, -0.2618F));
        trim.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(250, 134).addBox(-0.9914F, -1.9F, -3.7F, 1.9828F, 3.8F, 0.8F, SDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, 0.2618F));
        trim.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(250, 134).addBox(-0.9914F, -1.9F, -3.7F, 1.9828F, 3.8F, 0.8F, SDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, 1.309F));
        trim.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(250, 134).addBox(-0.9914F, -1.9F, -3.7F, 1.9828F, 3.8F, 0.8F, SDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, 1.8326F));
        trim.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(250, 134).addBox(-0.9914F, -1.9F, -3.7F, 1.9828F, 3.8F, 0.8F, SD), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, 2.8798F));
        trim.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(250, 134).addBox(-0.9914F, -1.9F, -3.7F, 1.9828F, 3.8F, 0.8F, SD), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, -2.8798F));
        trim.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(250, 134).addBox(-0.9914F, -1.9F, -3.7F, 1.9828F, 3.8F, 0.8F, SD), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, -1.8326F));
        trim.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(250, 134).addBox(-0.9914F, -1.9F, -3.7F, 1.9828F, 3.8F, 0.8F, SDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, -1.309F));
        trim.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(250, 134).addBox(-0.9914F, -1.9F, -3.7F, 1.9828F, 3.8F, 0.8F, SDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 30.0F, -1.5708F, 0.0F, -0.2618F));
        trim.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(147, 151).addBox(-1.3F, -1.3F, -0.6F, 2.6F, 2.6F, 1.2F, SWEDU), PartPose.offsetAndRotation(-2.6F, -17.6F, 31.6F, 0.0F, 0.0F, 0.7854F));
        trim.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(9, 128).addBox(-1.5F, -1.4F, -0.7F, 3.0F, 2.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(178, 157).addBox(-1.2F, -1.15F, -1.1F, 2.4F, 2.25F, 0.4F, NWEDU)
            .texOffs(184, 157).addBox(-1.25F, -1.15F, 0.7F, 2.5F, 2.3F, 0.12F, SWEDU), PartPose.offsetAndRotation(16.4F, -21.5F, -8.8F, 0.0F, -0.1571F, 0.0F));
        trim.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(115, 129).addBox(-1.5F, -1.4F, -0.7F, 3.0F, 2.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(190, 157).addBox(-1.2F, -1.15F, -1.1F, 2.4F, 2.25F, 0.4F, NWEDU)
            .texOffs(196, 157).addBox(-1.25F, -1.15F, 0.7F, 2.5F, 2.3F, 0.12F, SWEDU), PartPose.offsetAndRotation(-16.4F, -21.5F, -8.8F, 0.0F, 0.1571F, 0.0F));
        trim.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(202, 157).addBox(5.0F, -19.6F, -7.75F, 2.0F, 1.6F, 0.75F, SWEU), PartPose.offsetAndRotation(0.0F, -4.8888F, 7.2519F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(182, 91).addBox(-3.3F, -3.35F, -0.7F, 6.6F, 6.7F, 1.4F, NWD), PartPose.offsetAndRotation(6.0F, -10.1F, -4.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(112, 59).addBox(2.8F, -21.5F, -1.7F, 6.4F, 11.1F, 1.4F, NSWED)
            .texOffs(77, 83).addBox(8.4F, -19.5F, -2.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(83, 83).addBox(2.6F, -19.5F, -2.5F, 1.0F, 7.9F, 2.0F, NSWED)
            .texOffs(63, 125).addBox(3.9F, -25.8F, -1.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE)
            .texOffs(128, 59).addBox(-9.2F, -21.5F, -1.7F, 6.4F, 11.1F, 1.4F, NSWED)
            .texOffs(89, 83).addBox(-3.6F, -19.5F, -2.5F, 1.0F, 7.9F, 2.0F, NSWED)
            .texOffs(95, 83).addBox(-9.4F, -19.5F, -2.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(75, 125).addBox(-8.1F, -25.8F, -1.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0222F, -2.1885F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(199, 91).addBox(-3.3F, -3.35F, -0.7F, 6.6F, 6.7F, 1.4F, NWD), PartPose.offsetAndRotation(-6.0F, -10.1F, -4.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(26, 64).addBox(3.92F, -20.5F, 12.2F, 7.36F, 10.1F, 1.5F, CubeDeformation.NONE)
            .texOffs(144, 69).addBox(-3.68F, -20.5F, 12.2F, 7.36F, 10.1F, 1.5F, NSWED)
            .texOffs(162, 69).addBox(-11.28F, -20.5F, 12.2F, 7.36F, 10.1F, 1.5F, CubeDeformation.NONE)
            .texOffs(93, 151).addBox(4.1F, -23.1F, 12.3F, 3.8F, 2.6F, 1.2F, NSWED)
            .texOffs(104, 151).addBox(-7.9F, -23.1F, 12.3F, 3.8F, 2.6F, 1.2F, NSWED), PartPose.offsetAndRotation(0.0F, -2.8885F, -1.8826F, -0.2094F, 0.0F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(43, 152).addBox(-5.6F, -8.1F, -25.5F, 11.2F, 1.3F, 1.0F, NSDU)
            .texOffs(0, 155).addBox(-5.6F, -8.1F, -8.5F, 11.2F, 1.3F, 1.0F, DU)
            .texOffs(25, 155).addBox(-5.6F, -8.1F, 8.5F, 11.2F, 1.3F, 1.0F, U)
            .texOffs(50, 155).addBox(-5.6F, -8.1F, 25.5F, 11.2F, 1.3F, 1.0F, SDU)
            .texOffs(247, 105).addBox(5.15F, -17.0F, -29.2F, 1.1F, 5.2F, 0.4F, NWDU)
            .texOffs(214, 100).addBox(6.3F, -17.2F, -29.3F, 0.35F, 5.6F, 0.5F, NWEDU)
            .texOffs(251, 105).addBox(3.25F, -17.0F, -29.2F, 1.1F, 5.2F, 0.4F, NWDU)
            .texOffs(90, 101).addBox(4.4F, -17.2F, -29.3F, 0.35F, 5.6F, 0.5F, NWEDU)
            .texOffs(247, 111).addBox(1.35F, -17.0F, -29.2F, 1.1F, 5.2F, 0.4F, NWDU)
            .texOffs(27, 104).addBox(2.5F, -17.2F, -29.3F, 0.35F, 5.6F, 0.5F, NWEDU)
            .texOffs(251, 111).addBox(-0.55F, -17.0F, -29.2F, 1.1F, 5.2F, 0.4F, NWDU)
            .texOffs(29, 104).addBox(0.6F, -17.2F, -29.3F, 0.35F, 5.6F, 0.5F, NWEDU)
            .texOffs(15, 117).addBox(-2.45F, -17.0F, -29.2F, 1.1F, 5.2F, 0.4F, NWDU)
            .texOffs(31, 104).addBox(-1.3F, -17.2F, -29.3F, 0.35F, 5.6F, 0.5F, NWEDU)
            .texOffs(19, 117).addBox(-4.35F, -17.0F, -29.2F, 1.1F, 5.2F, 0.4F, NWDU)
            .texOffs(33, 104).addBox(-3.2F, -17.2F, -29.3F, 0.35F, 5.6F, 0.5F, NWEDU)
            .texOffs(247, 117).addBox(-6.25F, -17.0F, -29.2F, 1.1F, 5.2F, 0.4F, NDU)
            .texOffs(243, 105).addBox(-5.1F, -17.2F, -29.3F, 0.35F, 5.6F, 0.5F, NWEDU)
            .texOffs(245, 105).addBox(-6.6F, -17.2F, -29.3F, 0.35F, 5.6F, 0.5F, NWEDU)
            .texOffs(164, 164).addBox(-12.0F, -18.4F, -31.3F, 24.0F, 1.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(252, 157).addBox(-0.5F, -8.6F, -34.0F, 1.0F, 1.8F, 0.8F, CubeDeformation.NONE)
            .texOffs(198, 162).addBox(-12.4F, -19.3F, -12.1F, 24.8F, 0.45F, 1.4F, NWDU)
            .texOffs(63, 135).addBox(11.0F, -36.2F, -8.0F, 0.8F, 3.8F, 0.8F, CubeDeformation.NONE)
            .texOffs(67, 135).addBox(11.0F, -36.2F, 2.8F, 0.8F, 3.8F, 0.8F, CubeDeformation.NONE)
            .texOffs(71, 135).addBox(11.0F, -36.2F, 13.6F, 0.8F, 3.8F, 0.8F, CubeDeformation.NONE)
            .texOffs(75, 135).addBox(11.0F, -36.2F, 24.6F, 0.8F, 3.8F, 0.8F, CubeDeformation.NONE)
            .texOffs(79, 135).addBox(-11.8F, -36.2F, -8.0F, 0.8F, 3.8F, 0.8F, CubeDeformation.NONE)
            .texOffs(83, 135).addBox(-11.8F, -36.2F, 2.8F, 0.8F, 3.8F, 0.8F, CubeDeformation.NONE)
            .texOffs(87, 135).addBox(-11.8F, -36.2F, 13.6F, 0.8F, 3.8F, 0.8F, CubeDeformation.NONE)
            .texOffs(91, 135).addBox(-11.8F, -36.2F, 24.6F, 0.8F, 3.8F, 0.8F, CubeDeformation.NONE)
            .texOffs(100, 166).addBox(-11.4F, -34.35F, -7.95F, 22.8F, 0.7F, 0.7F, NSDU)
            .texOffs(148, 166).addBox(-11.4F, -34.35F, 24.65F, 22.8F, 0.7F, 0.7F, NSDU)
            .texOffs(196, 166).addBox(-11.4F, -36.35F, -7.95F, 22.8F, 0.7F, 0.7F, CubeDeformation.NONE)
            .texOffs(0, 168).addBox(-11.4F, -36.35F, 24.65F, 22.8F, 0.7F, 0.7F, CubeDeformation.NONE)
            .texOffs(209, 172).addBox(0.0F, -34.1F, -5.5F, 11.2F, 0.4F, 1.0F, NSDU)
            .texOffs(0, 174).addBox(-11.2F, -34.1F, -5.5F, 11.2F, 0.4F, 1.0F, NSDU)
            .texOffs(25, 174).addBox(0.0F, -34.1F, -1.5F, 11.2F, 0.4F, 1.0F, NSDU)
            .texOffs(50, 174).addBox(-11.2F, -34.1F, -1.5F, 11.2F, 0.4F, 1.0F, NSDU)
            .texOffs(75, 174).addBox(0.0F, -34.1F, 2.5F, 11.2F, 0.4F, 1.0F, NSDU)
            .texOffs(100, 174).addBox(-11.2F, -34.1F, 2.5F, 11.2F, 0.4F, 1.0F, NSDU)
            .texOffs(125, 174).addBox(0.0F, -34.1F, 6.5F, 11.2F, 0.4F, 1.0F, NSDU)
            .texOffs(150, 174).addBox(-11.2F, -34.1F, 6.5F, 11.2F, 0.4F, 1.0F, NSDU)
            .texOffs(175, 174).addBox(0.0F, -34.1F, 10.5F, 11.2F, 0.4F, 1.0F, NSDU)
            .texOffs(200, 174).addBox(-11.2F, -34.1F, 10.5F, 11.2F, 0.4F, 1.0F, NSDU)
            .texOffs(225, 174).addBox(0.0F, -34.1F, 14.5F, 11.2F, 0.4F, 1.0F, NSDU)
            .texOffs(0, 176).addBox(-11.2F, -34.1F, 14.5F, 11.2F, 0.4F, 1.0F, NSDU)
            .texOffs(25, 176).addBox(0.0F, -34.1F, 18.5F, 11.2F, 0.4F, 1.0F, NSDU)
            .texOffs(50, 176).addBox(-11.2F, -34.1F, 18.5F, 11.2F, 0.4F, 1.0F, NSDU)
            .texOffs(75, 176).addBox(0.0F, -34.1F, 22.5F, 11.2F, 0.4F, 1.0F, NSDU)
            .texOffs(100, 176).addBox(-11.2F, -34.1F, 22.5F, 11.2F, 0.4F, 1.0F, NSDU)
            .texOffs(247, 178).addBox(-7.6F, -40.1F, 13.7F, 3.2F, 0.7F, 1.2F, NSWED)
            .texOffs(227, 180).addBox(-7.6F, -40.1F, 17.3F, 3.2F, 0.7F, 1.2F, NSWED)
            .texOffs(122, 182).addBox(-5.0F, -17.9F, 31.2F, 0.6F, 0.6F, 0.6F, SWEDU)
            .texOffs(122, 182).addBox(-3.95F, -19.7187F, 31.2F, 0.6F, 0.6F, 0.6F, SWEDU)
            .texOffs(122, 182).addBox(-1.85F, -19.7187F, 31.2F, 0.6F, 0.6F, 0.6F, SWEDU)
            .texOffs(122, 182).addBox(-0.8F, -17.9F, 31.2F, 0.6F, 0.6F, 0.6F, SWEDU)
            .texOffs(122, 182).addBox(-1.85F, -16.0813F, 31.2F, 0.6F, 0.6F, 0.6F, SWEDU)
            .texOffs(122, 182).addBox(-3.95F, -16.0813F, 31.2F, 0.6F, 0.6F, 0.6F, SWEDU)
            .texOffs(7, 182).addBox(9.3F, -14.9F, 28.505F, 2.6F, 0.6F, 0.6F, CubeDeformation.NONE)
            .texOffs(14, 182).addBox(9.3F, -19.3F, 28.175F, 2.6F, 0.6F, 0.6F, CubeDeformation.NONE)
            .texOffs(21, 182).addBox(9.3F, -23.7F, 27.845F, 2.6F, 0.6F, 0.6F, CubeDeformation.NONE)
            .texOffs(28, 182).addBox(9.3F, -28.1F, 27.515F, 2.6F, 0.6F, 0.6F, CubeDeformation.NONE)
            .texOffs(35, 182).addBox(9.3F, -32.5F, 27.185F, 2.6F, 0.6F, 0.6F, CubeDeformation.NONE)
            .texOffs(56, 182).addBox(11.8F, -9.2F, 30.3F, 2.4F, 0.8F, 0.3F, SWEDU)
            .texOffs(62, 182).addBox(-14.2F, -9.2F, 30.3F, 2.4F, 0.8F, 0.3F, SWEDU)
            .texOffs(155, 151).addBox(13.49F, -15.55F, -0.5F, 0.08F, 1.1F, 2.0F, SWEU)
            .texOffs(160, 151).addBox(-13.61F, -15.55F, -0.5F, 0.08F, 1.1F, 2.0F, SWE)
            .texOffs(165, 151).addBox(13.49F, -15.55F, 11.5F, 0.08F, 1.1F, 2.0F, SWEDU)
            .texOffs(170, 151).addBox(-13.61F, -15.55F, 11.5F, 0.08F, 1.1F, 2.0F, SWDU)
            .texOffs(131, 182).addBox(-14.2F, -19.2F, -9.6F, 0.4F, 0.8F, 1.0F, NSWDU)
            .texOffs(134, 182).addBox(13.8F, -19.2F, -9.6F, 0.4F, 0.8F, 1.0F, NSEDU)
            .texOffs(27, 158).addBox(-14.2F, -10.6F, -9.9F, 0.4F, 1.2F, 1.0F, NSD)
            .texOffs(30, 158).addBox(13.8F, -10.6F, -9.9F, 0.4F, 1.2F, 1.0F, NSD)
            .texOffs(51, 185).addBox(-12.6F, -19.2F, -8.3F, 25.2F, 0.4F, 0.22F, SD)
            .texOffs(68, 182).addBox(10.1F, -18.95F, -8.3F, 2.2F, 1.1F, 0.35F, SWD)
            .texOffs(74, 182).addBox(-12.3F, -18.95F, -8.3F, 2.2F, 1.1F, 0.35F, SED)
            .texOffs(80, 182).addBox(-4.7F, -18.95F, -8.3F, 2.2F, 1.1F, 0.35F, SWED)
            .texOffs(186, 180).addBox(-8.6F, -17.3F, -9.1F, 5.2F, 1.2F, 0.3F, SWE)
            .texOffs(242, 157).addBox(-12.4F, -15.1F, -6.9F, 0.5F, 0.5F, 1.6F, SED)
            .texOffs(247, 157).addBox(11.9F, -15.1F, -6.9F, 0.5F, 0.5F, 1.6F, SWD)
            .texOffs(0, 158).addBox(-12.4F, -15.1F, 5.5F, 0.5F, 0.5F, 1.6F, NSED)
            .texOffs(5, 158).addBox(11.9F, -15.1F, 5.5F, 0.5F, 0.5F, 1.6F, NSWD)
            .texOffs(144, 168).addBox(-11.0F, -31.3F, 2.5F, 22.0F, 1.0F, 1.0F, NSU), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(173, 176).addBox(-5.0641F, -0.56F, -0.36F, 10.1282F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.5809F, -25.33F, -8.3237F, -1.5708F, 0.1387F, 1.4922F));
        trim_detail.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(195, 176).addBox(-5.0641F, -0.56F, -0.36F, 10.1282F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.5809F, -25.33F, -8.3237F, -1.5708F, 0.1387F, 1.6494F));
        trim_detail.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(56, 170).addBox(-6.3536F, -0.42F, -0.3F, 12.7072F, 0.84F, 0.6F, SWEDU), PartPose.offsetAndRotation(12.1979F, -25.3529F, -10.15F, -1.5708F, 0.2061F, 1.4922F));
        trim_detail.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(83, 170).addBox(-6.3536F, -0.42F, -0.3F, 12.7072F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.1979F, -25.3529F, -10.15F, -1.5708F, 0.2061F, 1.6494F));
        trim_detail.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(110, 170).addBox(-6.3479F, -0.42F, -0.3F, 12.6958F, 0.84F, 0.6F, SEDU), PartPose.offsetAndRotation(12.2058F, -25.2529F, 26.45F, -1.5708F, -0.0947F, 1.4922F));
        trim_detail.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(137, 170).addBox(-6.3479F, -0.42F, -0.3F, 12.6958F, 0.84F, 0.6F, NSEDU), PartPose.offsetAndRotation(-12.2058F, -25.2529F, 26.45F, -1.5708F, -0.0947F, 1.6494F));
        trim_detail.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(190, 168).addBox(-6.3536F, -0.24F, -0.5F, 12.7072F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.5961F, -25.4F, -10.5F, -1.5708F, 0.2061F, 1.4922F));
        trim_detail.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(218, 168).addBox(-6.3536F, -0.24F, -0.5F, 12.7072F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.5961F, -25.4F, -10.5F, -1.5708F, 0.2061F, 1.6494F));
        trim_detail.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(0, 170).addBox(-6.3479F, -0.24F, -0.5F, 12.6958F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.6039F, -25.3F, 26.8F, -1.5708F, -0.0947F, 1.4922F));
        trim_detail.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(28, 170).addBox(-6.348F, -0.24F, -0.5F, 12.6958F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.6039F, -25.3F, 26.8F, -1.5708F, -0.0947F, 1.6494F));
        trim_detail.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(156, 182).addBox(-18.6F, -0.22F, -0.22F, 37.2F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.3446F, -19.7078F, 8.0F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(156, 183).addBox(-18.6F, -0.22F, -0.22F, 37.2F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.3446F, -19.7078F, 8.0F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(37, 158).addBox(-17.7F, -0.3F, -0.3F, 35.4F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.5151F, -31.5157F, 8.5F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(37, 160).addBox(-17.7F, -0.3F, -0.3F, 35.4F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.5151F, -31.5157F, 8.5F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(239, 176).addBox(-3.7323F, -0.5F, -0.5F, 7.4646F, 1.0F, 1.0F, NSEDU), PartPose.offsetAndRotation(9.2F, -10.0F, -15.9F, -1.5708F, 0.2435F, 1.4601F));
        trim_detail.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(230, 178).addBox(-3.7323F, -0.5F, -0.5F, 7.4646F, 1.0F, 1.0F, NSEDU), PartPose.offsetAndRotation(-9.2F, -10.0F, -15.9F, -1.5708F, 0.2435F, 1.6815F));
        trim_detail.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(0, 180).addBox(-3.7323F, -0.5F, -0.5F, 7.4646F, 1.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(9.2F, -10.0F, 19.1F, -1.5708F, 0.2435F, 1.4601F));
        trim_detail.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(17, 180).addBox(-3.7323F, -0.5F, -0.5F, 7.4646F, 1.0F, 1.0F, NSEU), PartPose.offsetAndRotation(-9.2F, -10.0F, 19.1F, -1.5708F, 0.2435F, 1.6815F));
        trim_detail.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(175, 151).addBox(-16.5F, -0.55F, -0.55F, 33.0F, 1.1F, 1.1F, NSEDU), PartPose.offsetAndRotation(0.0F, -7.2F, 0.5F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(102, 182).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 0.5F, 0.8F, NDU), PartPose.offsetAndRotation(9.6F, -14.8F, -29.1F, 0.0F, 0.0F, 0.2618F));
        trim_detail.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(102, 182).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 0.5F, 0.8F, NDU), PartPose.offsetAndRotation(9.6F, -14.8F, -29.1F, 0.0F, 0.0F, 0.7854F));
        trim_detail.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(102, 182).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 0.5F, 0.8F, NDU), PartPose.offsetAndRotation(9.6F, -14.8F, -29.1F, 0.0F, 0.0F, 1.309F));
        trim_detail.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(102, 182).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 0.5F, 0.8F, NDU), PartPose.offsetAndRotation(9.6F, -14.8F, -29.1F, 0.0F, 0.0F, 1.8326F));
        trim_detail.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(102, 182).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 0.5F, 0.8F, NDU), PartPose.offsetAndRotation(9.6F, -14.8F, -29.1F, 0.0F, 0.0F, 2.3562F));
        trim_detail.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(102, 182).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 0.5F, 0.8F, NDU), PartPose.offsetAndRotation(9.6F, -14.8F, -29.1F, 0.0F, 0.0F, 2.8798F));
        trim_detail.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(102, 182).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 0.5F, 0.8F, NDU), PartPose.offsetAndRotation(9.6F, -14.8F, -29.1F, 0.0F, 0.0F, -2.8798F));
        trim_detail.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(102, 182).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 0.5F, 0.8F, NDU), PartPose.offsetAndRotation(9.6F, -14.8F, -29.1F, 0.0F, 0.0F, -2.3562F));
        trim_detail.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(102, 182).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 0.5F, 0.8F, NDU), PartPose.offsetAndRotation(9.6F, -14.8F, -29.1F, 0.0F, 0.0F, -1.8326F));
        trim_detail.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(102, 182).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 0.5F, 0.8F, NDU), PartPose.offsetAndRotation(9.6F, -14.8F, -29.1F, 0.0F, 0.0F, -1.309F));
        trim_detail.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(102, 182).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 0.5F, 0.8F, NDU), PartPose.offsetAndRotation(9.6F, -14.8F, -29.1F, 0.0F, 0.0F, -0.7854F));
        trim_detail.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(102, 182).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 0.5F, 0.8F, NDU), PartPose.offsetAndRotation(9.6F, -14.8F, -29.1F, 0.0F, 0.0F, -0.2618F));
        trim_detail.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(34, 180).addBox(-3.7216F, -0.5F, -0.5F, 7.4431F, 1.0F, 1.0F, NSWDU), PartPose.offsetAndRotation(12.0F, -14.1F, -31.2F, -1.5708F, 0.1077F, 1.5708F));
        trim_detail.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(192, 178).addBox(-4.02F, -0.5F, -0.5F, 8.0399F, 1.0F, 1.0F, NSWDU), PartPose.offsetAndRotation(5.0F, -14.4F, -31.2F, -1.5708F, 0.0997F, 1.5708F));
        trim_detail.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSDU), PartPose.offsetAndRotation(9.4F, -7.6F, -33.4F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, U), PartPose.offsetAndRotation(9.4F, -7.6F, -33.4F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSDU), PartPose.offsetAndRotation(9.4F, -7.6F, -33.4F, -1.5708F, 0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSDU), PartPose.offsetAndRotation(9.4F, -7.6F, -33.4F, -1.5708F, 1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSDU), PartPose.offsetAndRotation(9.4F, -7.6F, -33.4F, 1.5708F, 1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSDU), PartPose.offsetAndRotation(9.4F, -7.6F, -33.4F, 1.5708F, 0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSDU), PartPose.offsetAndRotation(9.4F, -7.6F, -33.4F, 1.5708F, -0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSDU), PartPose.offsetAndRotation(9.4F, -7.6F, -33.4F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(102, 182).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 0.5F, 0.8F, NDU), PartPose.offsetAndRotation(-9.6F, -14.8F, -29.1F, 0.0F, 0.0F, 0.2618F));
        trim_detail.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(102, 182).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 0.5F, 0.8F, NDU), PartPose.offsetAndRotation(-9.6F, -14.8F, -29.1F, 0.0F, 0.0F, 0.7854F));
        trim_detail.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(102, 182).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 0.5F, 0.8F, NDU), PartPose.offsetAndRotation(-9.6F, -14.8F, -29.1F, 0.0F, 0.0F, 1.309F));
        trim_detail.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(102, 182).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 0.5F, 0.8F, NDU), PartPose.offsetAndRotation(-9.6F, -14.8F, -29.1F, 0.0F, 0.0F, 1.8326F));
        trim_detail.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(102, 182).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 0.5F, 0.8F, NDU), PartPose.offsetAndRotation(-9.6F, -14.8F, -29.1F, 0.0F, 0.0F, 2.3562F));
        trim_detail.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(102, 182).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 0.5F, 0.8F, NDU), PartPose.offsetAndRotation(-9.6F, -14.8F, -29.1F, 0.0F, 0.0F, 2.8798F));
        trim_detail.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(102, 182).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 0.5F, 0.8F, NDU), PartPose.offsetAndRotation(-9.6F, -14.8F, -29.1F, 0.0F, 0.0F, -2.8798F));
        trim_detail.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(102, 182).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 0.5F, 0.8F, NDU), PartPose.offsetAndRotation(-9.6F, -14.8F, -29.1F, 0.0F, 0.0F, -2.3562F));
        trim_detail.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(102, 182).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 0.5F, 0.8F, NDU), PartPose.offsetAndRotation(-9.6F, -14.8F, -29.1F, 0.0F, 0.0F, -1.8326F));
        trim_detail.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(102, 182).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 0.5F, 0.8F, NDU), PartPose.offsetAndRotation(-9.6F, -14.8F, -29.1F, 0.0F, 0.0F, -1.309F));
        trim_detail.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(102, 182).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 0.5F, 0.8F, NDU), PartPose.offsetAndRotation(-9.6F, -14.8F, -29.1F, 0.0F, 0.0F, -0.7854F));
        trim_detail.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(102, 182).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 0.5F, 0.8F, NDU), PartPose.offsetAndRotation(-9.6F, -14.8F, -29.1F, 0.0F, 0.0F, -0.2618F));
        trim_detail.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(51, 180).addBox(-3.7216F, -0.5F, -0.5F, 7.4431F, 1.0F, 1.0F, NSWDU), PartPose.offsetAndRotation(-12.0F, -14.1F, -31.2F, -1.5708F, 0.1077F, 1.5708F));
        trim_detail.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(211, 178).addBox(-4.02F, -0.5F, -0.5F, 8.0399F, 1.0F, 1.0F, NSWDU), PartPose.offsetAndRotation(-5.0F, -14.4F, -31.2F, -1.5708F, 0.0997F, 1.5708F));
        trim_detail.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSDU), PartPose.offsetAndRotation(-9.4F, -7.6F, -33.4F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, U), PartPose.offsetAndRotation(-9.4F, -7.6F, -33.4F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSDU), PartPose.offsetAndRotation(-9.4F, -7.6F, -33.4F, -1.5708F, 0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSDU), PartPose.offsetAndRotation(-9.4F, -7.6F, -33.4F, -1.5708F, 1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSDU), PartPose.offsetAndRotation(-9.4F, -7.6F, -33.4F, 1.5708F, 1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSDU), PartPose.offsetAndRotation(-9.4F, -7.6F, -33.4F, 1.5708F, 0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSDU), PartPose.offsetAndRotation(-9.4F, -7.6F, -33.4F, 1.5708F, -0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSDU), PartPose.offsetAndRotation(-9.4F, -7.6F, -33.4F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(122, 155).addBox(-1.3086F, -0.65F, -0.65F, 2.6173F, 1.3F, 1.3F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.25F, -18.8F, -12.3F, -1.5708F, 0.392F, 1.6952F));
        trim_detail.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(218, 154).addBox(-7.0392F, -0.65F, -0.65F, 14.0784F, 1.3F, 1.3F, NSEDU), PartPose.offsetAndRotation(-13.7F, -26.5F, -10.7F, -1.5708F, 0.1857F, 1.6431F));
        trim_detail.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(109, 160).addBox(-16.3F, -0.35F, -0.35F, 32.6F, 0.7F, 0.7F, NSDU), PartPose.offsetAndRotation(11.4F, -34.0F, 8.7F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(176, 160).addBox(-16.3F, -0.35F, -0.35F, 32.6F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.4F, -36.0F, 8.7F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(0, 162).addBox(-16.3F, -0.35F, -0.35F, 32.6F, 0.7F, 0.7F, NSDU), PartPose.offsetAndRotation(-11.4F, -34.0F, 8.7F, 0.0F, 1.5708F, 0.0F));
    }

    private static void trim3(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        PartDefinition trim = root.getChild("trim");
        trim_detail.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(67, 162).addBox(-16.3F, -0.35F, -0.35F, 32.6F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.4F, -36.0F, 8.7F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(0, 166).addBox(-12.0337F, -0.3F, -0.3F, 24.0674F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.9F, -24.0F, 28.1F, -1.5708F, -0.0749F, 1.5708F));
        trim_detail.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(50, 166).addBox(-12.0337F, -0.3F, -0.3F, 24.0674F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(9.3F, -24.0F, 28.1F, -1.5708F, -0.0749F, 1.5708F));
        trim_detail.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSDU), PartPose.offsetAndRotation(9.4F, -8.6F, 30.9F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSDU), PartPose.offsetAndRotation(9.4F, -8.6F, 30.9F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSDU), PartPose.offsetAndRotation(9.4F, -8.6F, 30.9F, -1.5708F, 0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSDU), PartPose.offsetAndRotation(9.4F, -8.6F, 30.9F, -1.5708F, 1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSDU), PartPose.offsetAndRotation(9.4F, -8.6F, 30.9F, 1.5708F, 1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSU), PartPose.offsetAndRotation(9.4F, -8.6F, 30.9F, 1.5708F, 0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSU), PartPose.offsetAndRotation(9.4F, -8.6F, 30.9F, 1.5708F, -0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSDU), PartPose.offsetAndRotation(9.4F, -8.6F, 30.9F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSDU), PartPose.offsetAndRotation(-9.4F, -8.6F, 30.9F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSDU), PartPose.offsetAndRotation(-9.4F, -8.6F, 30.9F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSDU), PartPose.offsetAndRotation(-9.4F, -8.6F, 30.9F, -1.5708F, 0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSDU), PartPose.offsetAndRotation(-9.4F, -8.6F, 30.9F, -1.5708F, 1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSDU), PartPose.offsetAndRotation(-9.4F, -8.6F, 30.9F, 1.5708F, 1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSU), PartPose.offsetAndRotation(-9.4F, -8.6F, 30.9F, 1.5708F, 0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSU), PartPose.offsetAndRotation(-9.4F, -8.6F, 30.9F, 1.5708F, -0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.4142F, -1.0F, -0.35F, 0.8284F, 0.5F, 0.7F, NSDU), PartPose.offsetAndRotation(-9.4F, -8.6F, 30.9F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(0, 187).addBox(-0.7F, -15.45F, -14.1F, 2.6F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(7, 187).addBox(-0.7F, -15.45F, 13.65F, 2.6F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(14, 187).addBox(11.3F, -15.45F, -14.1F, 2.6F, 0.5F, 0.45F, NWDU)
            .texOffs(21, 187).addBox(11.3F, -15.45F, 13.65F, 2.6F, 0.5F, 0.45F, SWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(42, 182).addBox(-1.032F, -0.35F, -0.55F, 2.064F, 0.7F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.2F, -20.85F, -8.75F, 3.1295F, 0.0485F, 2.8966F));
        trim_detail.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(49, 182).addBox(-1.032F, -0.35F, -0.55F, 2.064F, 0.7F, 1.1F, NSEDU), PartPose.offsetAndRotation(-14.2F, -20.85F, -8.75F, 0.0121F, 0.0485F, 0.245F));
        trim_detail.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(86, 182).addBox(-0.9748F, -3.0F, -0.28F, 1.9495F, 0.45F, 0.56F, SD), PartPose.offsetAndRotation(6.0F, -18.8F, -7.4F, 0.2675F, -0.3489F, 0.8951F));
        trim_detail.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(86, 182).addBox(-0.9748F, -3.0F, -0.28F, 1.9495F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -18.8F, -7.4F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(86, 182).addBox(-0.9748F, -3.0F, -0.28F, 1.9495F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -18.8F, -7.4F, -0.2675F, -0.3489F, 2.2465F));
        trim_detail.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(86, 182).addBox(-0.9748F, -3.0F, -0.28F, 1.9495F, 0.45F, 0.56F, SU), PartPose.offsetAndRotation(6.0F, -18.8F, -7.4F, -0.4174F, -0.131F, 2.8552F));
        trim_detail.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(86, 182).addBox(-0.9748F, -3.0F, -0.28F, 1.9495F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -18.8F, -7.4F, -0.4174F, 0.131F, -2.8552F));
        trim_detail.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(86, 182).addBox(-0.9748F, -3.0F, -0.28F, 1.9495F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -18.8F, -7.4F, -0.2675F, 0.3489F, -2.2465F));
        trim_detail.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(86, 182).addBox(-0.9748F, -3.0F, -0.28F, 1.9495F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -18.8F, -7.4F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(86, 182).addBox(-0.9748F, -3.0F, -0.28F, 1.9495F, 0.45F, 0.56F, S), PartPose.offsetAndRotation(6.0F, -18.8F, -7.4F, 0.2675F, 0.3489F, -0.8951F));
        trim_detail.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(33, 158).addBox(5.65F, -21.5F, -7.52F, 0.7F, 2.3F, 0.24F, SE), PartPose.offsetAndRotation(-12.8F, -27.3652F, -3.229F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(33, 158).addBox(5.65F, -21.5F, -7.52F, 0.7F, 2.3F, 0.24F, SW), PartPose.offsetAndRotation(24.8F, -16.4895F, 1.8424F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(33, 158).addBox(5.65F, -21.5F, -7.52F, 0.7F, 2.3F, 0.24F, SWE), PartPose.offsetAndRotation(12.0F, -38.966F, -8.6385F, -0.4363F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(217, 180).addBox(-11.4F, -19.3F, -6.5F, 3.7F, 1.0F, 1.0F, W), PartPose.offsetAndRotation(0.0F, -4.8888F, 7.2519F, 1.5708F, -1.1345F, -1.5708F));
        trim_detail.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(137, 182).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(7.6F, -8.8F, -9.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(140, 182).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(6.0F, -8.8F, -9.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(143, 182).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(4.4F, -8.8F, -9.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(35, 158).addBox(-0.2F, -0.8F, -0.2F, 0.4F, 1.6F, 0.4F, SWE), PartPose.offsetAndRotation(0.0F, -11.6F, -3.6F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(107, 182).addBox(-0.55F, -0.5F, -0.5F, 1.1F, 1.0F, 1.0F, SWED), PartPose.offsetAndRotation(0.0F, -12.7F, -3.7F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(98, 186).addBox(-3.0871F, -0.22F, -0.22F, 6.1741F, 0.44F, 0.44F, NSWDU), PartPose.offsetAndRotation(0.6F, -11.0F, -4.7F, -1.5708F, 0.2287F, 1.5042F));
        trim_detail.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(162, 180).addBox(3.6F, -22.2F, -1.5F, 4.8F, 0.7F, 1.1F, NSWED)
            .texOffs(148, 182).addBox(6.9F, -23.5F, -1.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(150, 182).addBox(4.7F, -23.5F, -1.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(251, 56).addBox(9.1F, -22.0F, -0.3F, 0.8F, 9.0F, 0.15F, NSWED)
            .texOffs(174, 180).addBox(-8.4F, -22.2F, -1.5F, 4.8F, 0.7F, 1.1F, NSWED)
            .texOffs(152, 182).addBox(-5.1F, -23.5F, -1.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(154, 182).addBox(-7.3F, -23.5F, -1.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(253, 56).addBox(-9.9F, -22.0F, -0.3F, 0.8F, 9.0F, 0.15F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0222F, -2.1885F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(32, 96).addBox(-12.4F, 0.5F, -13.4F, 1.2F, 6.6F, 0.8F, NED)
            .texOffs(248, 97).addBox(11.2F, 0.5F, -13.4F, 1.2F, 6.6F, 0.8F, NWD)
            .texOffs(252, 97).addBox(-12.4F, -11.9F, -13.4F, 1.2F, 6.6F, 0.8F, NEDU)
            .texOffs(144, 100).addBox(11.2F, -11.9F, -13.4F, 1.2F, 6.6F, 0.8F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(48, 168).addBox(-11.4004F, -0.5F, -0.5F, 22.8009F, 1.0F, 1.0F, NSDU), PartPose.offsetAndRotation(11.1F, -19.4F, 3.0F, -1.5708F, 0.0F, 1.562F));
        trim_detail.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(134, 162).addBox(-15.5F, -0.5F, -0.5F, 31.0F, 1.0F, 1.0F, NSWEU), PartPose.offsetAndRotation(11.0F, -30.8F, 8.5F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(96, 168).addBox(-11.4004F, -0.5F, -0.5F, 22.8009F, 1.0F, 1.0F, NSDU), PartPose.offsetAndRotation(-11.1F, -19.4F, 3.0F, -1.5708F, 0.0F, 1.5796F));
        trim_detail.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(0, 164).addBox(-15.5F, -0.5F, -0.5F, 31.0F, 1.0F, 1.0F, NSWEU), PartPose.offsetAndRotation(-11.0F, -30.8F, 8.5F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(236, 180).addBox(-2.0F, -0.65F, -0.2F, 4.0F, 1.3F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -29.6F, -8.8F, 0.1396F, 0.0F, 0.0F));
        PartDefinition hood_trim = trim.addOrReplaceChild("hood_trim", CubeListBuilder.create()
            .texOffs(130, 155).addBox(-12.9F, 0.3F, -13.7F, 1.5F, 1.6F, 1.2F, CubeDeformation.NONE)
            .texOffs(136, 155).addBox(11.4F, 0.3F, -13.7F, 1.5F, 1.6F, 1.2F, CubeDeformation.NONE), PartPose.offset(0.0F, -19.7F, -10.9F));
        hood_trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(183, 172).addBox(-5.6F, -0.7F, -4.7F, 11.2F, 0.4F, 1.4F, NSWED), PartPose.ZERO);
        PartDefinition axle_front = trim.addOrReplaceChild("axle_front", CubeListBuilder.create()
            .texOffs(112, 114).addBox(-1.6F, -8.5F, -19.5F, 3.2F, 3.0F, 3.0F, NSWEU)
            .texOffs(245, 180).addBox(7.7F, -8.0F, -18.8F, 1.6F, 0.4F, 1.6F, NSWU)
            .texOffs(245, 180).addBox(-9.3F, -8.0F, -18.8F, 1.6F, 0.4F, 1.6F, NSEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_front.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(245, 180).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(8.5F, -8.7F, -18.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(245, 180).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(8.5F, -9.6F, -18.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(245, 180).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.5F, -10.5F, -18.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(245, 180).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -8.7F, -18.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(245, 180).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-8.5F, -9.6F, -18.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(245, 180).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-8.5F, -10.5F, -18.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(0, 152).addBox(-10.0F, -7.6F, -18.6F, 20.0F, 1.2F, 1.2F, CubeDeformation.NONE), PartPose.ZERO);
        PartDefinition axle_rear = trim.addOrReplaceChild("axle_rear", CubeListBuilder.create()
            .texOffs(221, 118).addBox(-1.6F, -8.5F, 15.5F, 3.2F, 3.0F, 3.0F, CubeDeformation.NONE)
            .texOffs(245, 180).addBox(7.7F, -8.0F, 16.2F, 1.6F, 0.4F, 1.6F, WD)
            .texOffs(245, 180).addBox(-9.3F, -8.0F, 16.2F, 1.6F, 0.4F, 1.6F, ED), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_rear.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(245, 180).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(8.5F, -8.7F, 17.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(245, 180).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(8.5F, -9.6F, 17.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(245, 180).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWED), PartPose.offsetAndRotation(8.5F, -10.5F, 17.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(245, 180).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, SWED), PartPose.offsetAndRotation(-8.5F, -8.7F, 17.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(245, 180).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-8.5F, -9.6F, 17.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(245, 180).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-8.5F, -10.5F, 17.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(175, 154).addBox(-10.0F, -7.6F, 16.4F, 20.0F, 1.2F, 1.2F, CubeDeformation.NONE), PartPose.ZERO);
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED)
            .texOffs(249, 147).addBox(2.0672F, -0.784F, -0.784F, 0.48F, 1.568F, 1.568F, NSEDU)
            .texOffs(146, 182).addBox(2.2172F, -1.4741F, 0.4536F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(146, 182).addBox(2.2172F, -0.252F, 1.1592F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(146, 182).addBox(2.2172F, 0.9701F, 0.4536F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(146, 182).addBox(2.2172F, 0.9701F, -0.9576F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(146, 182).addBox(2.2172F, -0.252F, -1.6632F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(146, 182).addBox(2.2172F, -1.4741F, -0.9576F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offset(13.5F, 17.0F, -18.0F));
        wheel_fl.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3142F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6283F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.9425F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.2566F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.885F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.1991F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.5133F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.8274F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.8274F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.5133F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.1991F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.885F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.2566F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.9425F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6283F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3142F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(226, 15).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.9F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(0, 24).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.9F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(113, 100).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(2.2672F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(129, 100).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(1.1672F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(18, 158).addBox(-0.38F, -0.5488F, -0.5488F, 0.4F, 1.0976F, 1.0976F, NSEDU), PartPose.offsetAndRotation(2.5472F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-13.5F, 17.0F, -18.0F));
        wheel_fr.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_fr.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_fr.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_fr.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_fr.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_fr.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_fr.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_fr.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_fr.addOrReplaceChild("r485", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_fr.addOrReplaceChild("r486", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_fr.addOrReplaceChild("r487", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r488", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_fr.addOrReplaceChild("r489", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_fr.addOrReplaceChild("r490", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_fr.addOrReplaceChild("r491", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_fr.addOrReplaceChild("r492", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r493", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_fr.addOrReplaceChild("r494", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_fr.addOrReplaceChild("r495", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED)
            .texOffs(249, 147).addBox(2.0672F, -0.784F, -0.784F, 0.48F, 1.568F, 1.568F, NSEDU)
            .texOffs(146, 182).addBox(2.2172F, -1.4741F, 0.4536F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(146, 182).addBox(2.2172F, -0.252F, 1.1592F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(146, 182).addBox(2.2172F, 0.9701F, 0.4536F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(146, 182).addBox(2.2172F, 0.9701F, -0.9576F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(146, 182).addBox(2.2172F, -0.252F, -1.6632F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(146, 182).addBox(2.2172F, -1.4741F, -0.9576F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r496", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.8274F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r497", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.5133F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r498", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.1991F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r499", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.885F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r500", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r501", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.2566F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r502", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.9425F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r503", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6283F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r504", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3142F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r505", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r506", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3142F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r507", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6283F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r508", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.9425F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r509", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.2566F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r510", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r511", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.885F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r512", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.1991F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r513", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.5133F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r514", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.8274F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r515", CubeListBuilder.create()
            .texOffs(226, 15).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.9F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r516", CubeListBuilder.create()
            .texOffs(0, 24).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.9F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r517", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r518", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r519", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r520", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r521", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r522", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r523", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r524", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r525", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r526", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r527", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r528", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r529", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r530", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r531", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r532", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r533", CubeListBuilder.create()
            .texOffs(113, 100).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2672F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r534", CubeListBuilder.create()
            .texOffs(129, 100).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(-1.1672F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r535", CubeListBuilder.create()
            .texOffs(18, 158).addBox(-0.38F, -0.5488F, -0.5488F, 0.4F, 1.0976F, 1.0976F, NSEDU), PartPose.offsetAndRotation(-2.5472F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED)
            .texOffs(249, 147).addBox(2.0672F, -0.784F, -0.784F, 0.48F, 1.568F, 1.568F, NSEDU)
            .texOffs(146, 182).addBox(2.2172F, -1.4741F, 0.4536F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(146, 182).addBox(2.2172F, -0.252F, 1.1592F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(146, 182).addBox(2.2172F, 0.9701F, 0.4536F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(146, 182).addBox(2.2172F, 0.9701F, -0.9576F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(146, 182).addBox(2.2172F, -0.252F, -1.6632F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(146, 182).addBox(2.2172F, -1.4741F, -0.9576F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offset(13.5F, 17.0F, 17.0F));
        wheel_rl.addOrReplaceChild("r536", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r537", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r538", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r539", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r540", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r541", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r542", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r543", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r544", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r545", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r546", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r547", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r548", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r549", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r550", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r551", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r552", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r553", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r554", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r555", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r556", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3142F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r557", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6283F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r558", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.9425F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r559", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.2566F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r560", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r561", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.885F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r562", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.1991F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r563", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.5133F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r564", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.8274F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r565", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r566", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.8274F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r567", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.5133F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r568", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.1991F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r569", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.885F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r570", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r571", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.2566F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r572", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.9425F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r573", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6283F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r574", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3142F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r575", CubeListBuilder.create()
            .texOffs(226, 15).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.9F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r576", CubeListBuilder.create()
            .texOffs(0, 24).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.9F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r577", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r578", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r579", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r580", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r581", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r582", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r583", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r584", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r585", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r586", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r587", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r588", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r589", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r590", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r591", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r592", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(2.1036F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r593", CubeListBuilder.create()
            .texOffs(113, 100).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(2.2672F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r594", CubeListBuilder.create()
            .texOffs(129, 100).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(1.1672F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r595", CubeListBuilder.create()
            .texOffs(18, 158).addBox(-0.38F, -0.5488F, -0.5488F, 0.4F, 1.0976F, 1.0976F, NSEDU), PartPose.offsetAndRotation(2.5472F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-13.5F, 17.0F, 17.0F));
        wheel_rr.addOrReplaceChild("r596", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r597", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r598", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r599", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r600", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r601", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r602", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r603", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r604", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r605", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r606", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r607", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r608", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r609", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r610", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r611", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r612", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r613", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r614", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r615", CubeListBuilder.create()
            .texOffs(20, 104).addBox(-1.1087F, -2.6F, -7.0F, 2.2174F, 5.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r616", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED)
            .texOffs(249, 147).addBox(2.0672F, -0.784F, -0.784F, 0.48F, 1.568F, 1.568F, NSEDU)
            .texOffs(146, 182).addBox(2.2172F, -1.4741F, 0.4536F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(146, 182).addBox(2.2172F, -0.252F, 1.1592F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(146, 182).addBox(2.2172F, 0.9701F, 0.4536F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(146, 182).addBox(2.2172F, 0.9701F, -0.9576F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(146, 182).addBox(2.2172F, -0.252F, -1.6632F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(146, 182).addBox(2.2172F, -1.4741F, -0.9576F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r617", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.8274F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r618", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.5133F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r619", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.1991F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r620", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.885F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r621", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r622", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.2566F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r623", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.9425F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r624", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6283F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r625", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3142F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r626", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r627", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3142F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r628", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6283F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r629", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.9425F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r630", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.2566F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r631", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r632", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.885F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r633", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.1991F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r634", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.5133F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r635", CubeListBuilder.create()
            .texOffs(0, 182).addBox(0.435F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(0, 182).addBox(-2.755F, -7.35F, -0.55F, 2.32F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.8274F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r636", CubeListBuilder.create()
            .texOffs(226, 15).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.9F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r637", CubeListBuilder.create()
            .texOffs(0, 24).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.9F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r638", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r639", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r640", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r641", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r642", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r643", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r644", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r645", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r646", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r647", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r648", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r649", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r650", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r651", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r652", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r653", CubeListBuilder.create()
            .texOffs(232, 157).addBox(-0.7897F, -0.9164F, -3.97F, 1.5794F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.1036F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r654", CubeListBuilder.create()
            .texOffs(113, 100).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2672F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r655", CubeListBuilder.create()
            .texOffs(129, 100).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(-1.1672F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r656", CubeListBuilder.create()
            .texOffs(18, 158).addBox(-0.38F, -0.5488F, -0.5488F, 0.4F, 1.0976F, 1.0976F, NSEDU), PartPose.offsetAndRotation(-2.5472F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(115, 151).addBox(7.6F, -16.8F, -29.3F, 4.0F, 4.0F, 0.0F, N)
            .texOffs(131, 151).addBox(-11.6F, -16.8F, -29.3F, 4.0F, 4.0F, 0.0F, N)
            .texOffs(142, 155).addBox(6.0F, -36.7F, -9.85F, 2.5F, 1.8F, 0.35F, NWEDU)
            .texOffs(148, 155).addBox(3.1F, -36.7F, -9.85F, 2.5F, 1.8F, 0.35F, NWEDU)
            .texOffs(154, 155).addBox(0.2F, -36.7F, -9.85F, 2.5F, 1.8F, 0.35F, NWEDU)
            .texOffs(160, 155).addBox(-2.7F, -36.7F, -9.85F, 2.5F, 1.8F, 0.35F, NWEDU)
            .texOffs(166, 155).addBox(-5.6F, -36.7F, -9.85F, 2.5F, 1.8F, 0.35F, NWEDU)
            .texOffs(172, 157).addBox(-8.5F, -36.7F, -9.85F, 2.5F, 1.8F, 0.35F, NWEDU)
            .texOffs(27, 96).addBox(-13.4F, -18.0F, 27.7F, 1.5F, 6.4F, 0.8F, CubeDeformation.NONE)
            .texOffs(243, 97).addBox(11.9F, -18.0F, 27.7F, 1.5F, 6.4F, 0.8F, CubeDeformation.NONE)
            .texOffs(100, 155).addBox(3.4F, -21.5F, -7.85F, 5.2F, 2.4F, 0.4F, SWE)
            .texOffs(82, 151).addBox(-2.3F, -21.1F, -8.2F, 4.6F, 2.9F, 0.5F, NSWED), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(21, 158).addBox(-13.15F, -17.744F, 28.3F, 1.0F, 1.92F, 0.3F, SE)
            .texOffs(24, 158).addBox(12.15F, -17.744F, 28.3F, 1.0F, 1.92F, 0.3F, SE)
            .texOffs(125, 182).addBox(-13.15F, -13.52F, 28.3F, 1.0F, 1.664F, 0.3F, SE)
            .texOffs(128, 182).addBox(12.15F, -13.52F, 28.3F, 1.0F, 1.664F, 0.3F, SE), PartPose.ZERO);
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(123, 151).addBox(11.37F, -20.03F, -27.13F, 2.06F, 1.56F, 1.86F, CubeDeformation.NONE)
            .texOffs(14, 158).addBox(12.02F, -17.874F, 28.17F, 1.26F, 2.18F, 0.56F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(139, 151).addBox(-13.43F, -20.03F, -27.13F, 2.06F, 1.56F, 1.86F, CubeDeformation.NONE)
            .texOffs(10, 158).addBox(-13.28F, -17.874F, 28.17F, 1.26F, 2.18F, 0.56F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }
}
