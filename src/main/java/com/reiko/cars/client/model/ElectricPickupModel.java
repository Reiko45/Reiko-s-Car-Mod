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
 * Electric Pickup: the same model as {@code blockbench/electric_pickup.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/electric_pickup.png}, by {@code tools/models/build.py electric_pickup}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class ElectricPickupModel {
    private static final Set<Direction> ED = EnumSet.of(Direction.EAST, Direction.DOWN);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> ND = EnumSet.of(Direction.NORTH, Direction.DOWN);
    private static final Set<Direction> NDU = EnumSet.of(Direction.NORTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NED = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN);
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
    private static final Set<Direction> NWD = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWED = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWEU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> NWU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> S = EnumSet.of(Direction.SOUTH);
    private static final Set<Direction> SD = EnumSet.of(Direction.SOUTH, Direction.DOWN);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SE = EnumSet.of(Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> SED = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SEU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.UP);
    private static final Set<Direction> SU = EnumSet.of(Direction.SOUTH, Direction.UP);
    private static final Set<Direction> SWD = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> SWDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWE = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> SWED = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> WD = EnumSet.of(Direction.WEST, Direction.DOWN);

    private ElectricPickupModel() {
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
        signalL(root);
        signalR(root);
        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(56, 137).addBox(-13.6F, -12.0F, -34.0F, 27.2F, 3.8F, 0.0F, N)
            .texOffs(0, 127).addBox(-13.6F, -17.0F, -34.0F, 27.2F, 5.0F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(129, 174).addBox(-1.4241F, -0.9085F, 0.0F, 2.9614F, 1.789F, 0.0F, N), PartPose.offsetAndRotation(-13.225F, -7.35F, -33.1F, 0.3128F, 0.8243F, -0.1957F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(135, 174).addBox(-1.5372F, -0.9085F, 0.0F, 2.9614F, 1.789F, 0.0F, N), PartPose.offsetAndRotation(13.225F, -7.35F, -33.1F, 0.3128F, -0.8243F, 0.1957F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(38, 152).addBox(-2.1753F, -1.2107F, 0.0F, 4.2179F, 2.3489F, 0.0F, N), PartPose.offsetAndRotation(-14.0F, -10.1F, -33.1F, 0.9134F, -0.0142F, 1.4574F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(47, 152).addBox(-2.0425F, -1.2107F, 0.0F, 4.2179F, 2.3489F, 0.0F, N), PartPose.offsetAndRotation(14.0F, -10.1F, -33.1F, 0.9134F, 0.0142F, -1.4574F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(243, 148).addBox(-2.7692F, -1.1042F, 0.0F, 5.9404F, 2.2252F, 0.0F, N), PartPose.offsetAndRotation(-14.125F, -14.8F, -33.1F, -0.954F, 0.0026F, -1.5227F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(242, 151).addBox(-3.1712F, -1.1042F, 0.0F, 5.9404F, 2.2252F, 0.0F, N), PartPose.offsetAndRotation(14.125F, -14.8F, -33.1F, -0.954F, -0.0026F, 1.5227F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(159, 174).addBox(-1.2295F, -0.9291F, 0.0F, 2.4673F, 1.7183F, 0.0F, N), PartPose.offsetAndRotation(-13.55F, -18.15F, -33.1F, 0.0686F, 0.8641F, 0.6956F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(164, 174).addBox(-1.2378F, -0.9291F, 0.0F, 2.4673F, 1.7183F, 0.0F, N), PartPose.offsetAndRotation(13.55F, -18.15F, -33.1F, 0.0686F, -0.8641F, -0.6956F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(166, 172).addBox(-2.643F, -0.9234F, 0.0F, 5.2843F, 1.8348F, 0.0F, N), PartPose.offsetAndRotation(-14.2375F, -7.0F, -29.6F, -0.2946F, 1.4664F, -0.7966F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(177, 172).addBox(-2.6412F, -0.9234F, 0.0F, 5.2843F, 1.8348F, 0.0F, N), PartPose.offsetAndRotation(14.2375F, -7.0F, -29.6F, -0.2946F, -1.4664F, 0.7966F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(105, 132).addBox(-2.7744F, -2.5428F, 0.0F, 5.5226F, 4.7929F, 0.0F, N), PartPose.offsetAndRotation(-14.8375F, -10.05F, -29.6F, -0.9229F, 1.4811F, -0.9969F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(117, 132).addBox(-2.7482F, -2.5428F, 0.0F, 5.5226F, 4.7929F, 0.0F, N), PartPose.offsetAndRotation(14.8375F, -10.05F, -29.6F, -0.9229F, -1.4811F, 0.9969F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(243, 115).addBox(-3.0986F, -2.6019F, 0.0F, 6.3983F, 5.2043F, 0.0F, N), PartPose.offsetAndRotation(-14.8375F, -15.3F, -29.6F, -1.533F, 0.0001F, -1.5167F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(170, 121).addBox(-3.2997F, -2.6019F, 0.0F, 6.3983F, 5.2043F, 0.0F, N), PartPose.offsetAndRotation(14.8375F, -15.3F, -29.6F, -1.533F, -0.0001F, 1.5167F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(188, 172).addBox(-2.7353F, -0.9024F, 0.0F, 5.4561F, 1.9004F, 0.0F, N), PartPose.offsetAndRotation(-14.1625F, -19.05F, -29.6F, 0.8754F, 1.4214F, 1.4804F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(199, 172).addBox(-2.7208F, -0.9024F, 0.0F, 5.4561F, 1.9004F, 0.0F, N), PartPose.offsetAndRotation(14.1625F, -19.05F, -29.6F, 0.8754F, -1.4214F, -1.4804F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(142, 121).addBox(-3.1825F, -2.5006F, 0.0F, 6.5094F, 5.0013F, 0.0F, N), PartPose.offsetAndRotation(-14.975F, -15.575F, -24.5F, -1.5492F, 0.0F, -1.5157F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(156, 121).addBox(-3.3269F, -2.5006F, 0.0F, 6.5094F, 5.0013F, 0.0F, N), PartPose.offsetAndRotation(14.975F, -15.575F, -24.5F, -1.5492F, 0.0F, 1.5157F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(232, 172).addBox(-2.5424F, -0.9562F, 0.0F, 5.0848F, 1.9123F, 0.0F, N), PartPose.offsetAndRotation(-14.275F, -19.55F, -24.5F, 0.6673F, 1.5076F, 1.249F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(243, 172).addBox(-2.5424F, -0.9562F, 0.0F, 5.0848F, 1.9123F, 0.0F, N), PartPose.offsetAndRotation(14.275F, -19.55F, -24.5F, 0.6673F, -1.5076F, -1.249F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(89, 132).addBox(-3.8F, -2.4033F, 0.0F, 7.6F, 4.8065F, 0.0F, N), PartPose.offsetAndRotation(15.075F, -10.0F, -18.2F, 0.052F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(232, 108).addBox(-3.9341F, -3.327F, 0.0F, 7.8623F, 6.8037F, 0.0F, N), PartPose.offsetAndRotation(-15.025F, -15.725F, -18.2F, 1.5445F, 1.5314F, 1.5971F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(0, 109).addBox(-3.9282F, -3.327F, 0.0F, 7.8623F, 6.8037F, 0.0F, N), PartPose.offsetAndRotation(15.025F, -15.725F, -18.2F, 1.5445F, -1.5314F, -1.5971F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(233, 170).addBox(-3.8345F, -0.9564F, 0.0F, 7.669F, 1.9127F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -19.85F, -18.2F, 0.9897F, 1.5313F, 1.5708F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(0, 171).addBox(-3.8345F, -0.9564F, 0.0F, 7.669F, 1.9127F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -19.85F, -18.2F, 0.9897F, -1.5313F, -1.5708F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(82, 166).addBox(-6.4F, -0.9059F, 0.0F, 12.8F, 1.8118F, 0.0F, N), PartPose.offsetAndRotation(-14.525F, -6.8F, -7.9F, 0.4883F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(108, 166).addBox(-6.4F, -0.9059F, 0.0F, 12.8F, 1.8118F, 0.0F, N), PartPose.offsetAndRotation(14.525F, -6.8F, -7.9F, 0.4883F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(99, 127).addBox(-6.4F, -2.4033F, 0.0F, 12.8F, 4.8065F, 0.0F, N), PartPose.offsetAndRotation(-15.075F, -10.0F, -7.9F, 0.052F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(125, 127).addBox(-6.4F, -2.4033F, 0.0F, 12.8F, 4.8065F, 0.0F, N), PartPose.offsetAndRotation(15.075F, -10.0F, -7.9F, 0.052F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(44, 108).addBox(-6.439F, -3.2919F, 0.0F, 12.877F, 6.6587F, 0.0F, N), PartPose.offsetAndRotation(-15.025F, -15.6875F, -7.9F, 1.5442F, 1.5591F, 1.5974F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(70, 108).addBox(-6.4381F, -3.2919F, 0.0F, 12.877F, 6.6587F, 0.0F, N), PartPose.offsetAndRotation(15.025F, -15.6875F, -7.9F, 1.5442F, -1.5591F, -1.5974F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(134, 166).addBox(-6.4098F, -0.9568F, 0.0F, 12.8196F, 1.9137F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -19.775F, -7.9F, 0.99F, 1.5591F, 1.5708F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(160, 166).addBox(-6.4098F, -0.9568F, 0.0F, 12.8196F, 1.9137F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -19.775F, -7.9F, 0.99F, -1.5591F, -1.5708F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(186, 166).addBox(-6.4F, -0.9059F, 0.0F, 12.8F, 1.8118F, 0.0F, N), PartPose.offsetAndRotation(-14.525F, -6.8F, 4.9F, 0.4883F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(212, 166).addBox(-6.4F, -0.9059F, 0.0F, 12.8F, 1.8118F, 0.0F, N), PartPose.offsetAndRotation(14.525F, -6.8F, 4.9F, 0.4883F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(151, 127).addBox(-6.4F, -2.4033F, 0.0F, 12.8F, 4.8065F, 0.0F, N), PartPose.offsetAndRotation(-15.075F, -10.0F, 4.9F, 0.052F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(177, 127).addBox(-6.4F, -2.4033F, 0.0F, 12.8F, 4.8065F, 0.0F, N), PartPose.offsetAndRotation(15.075F, -10.0F, 4.9F, 0.052F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(96, 108).addBox(-6.4398F, -3.3668F, 0.0F, 12.8788F, 6.8085F, 0.0F, N), PartPose.offsetAndRotation(-15.025F, -15.7625F, 4.9F, 1.5448F, 1.5591F, 1.5968F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(122, 108).addBox(-6.439F, -3.3668F, 0.0F, 12.8788F, 6.8085F, 0.0F, N), PartPose.offsetAndRotation(15.025F, -15.7625F, 4.9F, 1.5448F, -1.5591F, -1.5968F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(0, 167).addBox(-6.4098F, -0.9568F, 0.0F, 12.8196F, 1.9137F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -19.925F, 4.9F, 0.99F, 1.5591F, 1.5708F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(26, 167).addBox(-6.4098F, -0.9568F, 0.0F, 12.8196F, 1.9137F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -19.925F, 4.9F, 0.99F, -1.5591F, -1.5708F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(125, 170).addBox(-4.75F, -0.9059F, 0.0F, 9.5F, 1.8118F, 0.0F, N), PartPose.offsetAndRotation(-14.525F, -6.8F, 16.25F, 0.4883F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(144, 170).addBox(-4.75F, -0.9059F, 0.0F, 9.5F, 1.8118F, 0.0F, N), PartPose.offsetAndRotation(14.525F, -6.8F, 16.25F, 0.4883F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(0, 132).addBox(-4.75F, -2.4033F, 0.0F, 9.5F, 4.8065F, 0.0F, N), PartPose.offsetAndRotation(-15.075F, -10.0F, 16.25F, 0.052F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(19, 132).addBox(-4.75F, -2.4033F, 0.0F, 9.5F, 4.8065F, 0.0F, N), PartPose.offsetAndRotation(15.075F, -10.0F, 16.25F, 0.052F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(194, 108).addBox(-4.75F, -3.2048F, 0.0F, 9.5F, 6.4096F, 0.0F, N), PartPose.offsetAndRotation(-15.025F, -15.6F, 16.25F, -0.0546F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(213, 108).addBox(-4.75F, -3.2048F, 0.0F, 9.5F, 6.4096F, 0.0F, N), PartPose.offsetAndRotation(15.025F, -15.6F, 16.25F, -0.0546F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(163, 170).addBox(-4.75F, -0.9569F, 0.0F, 9.5F, 1.9138F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -19.6F, 16.25F, -0.5808F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(182, 170).addBox(-4.75F, -0.9569F, 0.0F, 9.5F, 1.9138F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -19.6F, 16.25F, -0.5808F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(104, 168).addBox(-5.7665F, -0.9044F, 0.0F, 11.533F, 1.8087F, 0.0F, N), PartPose.offsetAndRotation(-14.475F, -7.2F, 26.7F, 2.1847F, 1.5002F, 1.6952F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(128, 168).addBox(-5.7665F, -0.9044F, 0.0F, 11.533F, 1.8087F, 0.0F, N), PartPose.offsetAndRotation(14.475F, -7.2F, 26.7F, 2.1847F, -1.5002F, -1.6952F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(203, 131).addBox(-5.8392F, -2.5966F, 0.0F, 11.7063F, 4.7948F, 0.0F, N), PartPose.offsetAndRotation(-15.025F, -10.2F, 26.7F, 1.7245F, 1.5005F, 1.6673F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(227, 131).addBox(-5.8671F, -2.5966F, 0.0F, 11.7063F, 4.7948F, 0.0F, N), PartPose.offsetAndRotation(15.025F, -10.2F, 26.7F, 1.7245F, -1.5005F, -1.6673F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(148, 108).addBox(-5.7018F, -3.2048F, 0.0F, 11.4035F, 6.4096F, 0.0F, N), PartPose.offsetAndRotation(-14.975F, -15.6F, 26.7F, 3.087F, 1.562F, -3.1416F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(171, 108).addBox(-5.7018F, -3.2048F, 0.0F, 11.4035F, 6.4096F, 0.0F, N), PartPose.offsetAndRotation(14.975F, -15.6F, 26.7F, 3.087F, -1.562F, 3.1416F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(152, 168).addBox(-5.7048F, -0.9569F, 0.0F, 11.4096F, 1.9137F, 0.0F, N), PartPose.offsetAndRotation(-14.275F, -19.6F, 26.7F, 2.5609F, 1.562F, -3.1416F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(175, 168).addBox(-5.7048F, -0.9569F, 0.0F, 11.4096F, 1.9137F, 0.0F, N), PartPose.offsetAndRotation(14.275F, -19.6F, 26.7F, 2.5609F, -1.562F, 3.1416F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(169, 174).addBox(-1.1152F, -0.7947F, 0.0F, 2.1307F, 1.5781F, 0.0F, N), PartPose.offsetAndRotation(-14.2125F, -7.95F, 33.1F, -2.04F, -0.0059F, -2.0707F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(174, 174).addBox(-1.0155F, -0.7947F, 0.0F, 2.1307F, 1.5781F, 0.0F, N), PartPose.offsetAndRotation(14.2125F, -7.95F, 33.1F, -2.04F, 0.0059F, 2.0707F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(191, 136).addBox(-14.8F, -1.7F, 0.0F, 29.6F, 3.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -10.7F, 33.8F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(44, 101).addBox(-14.8F, -3.1F, 0.0F, 29.6F, 6.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -15.5F, 33.8F, -3.1416F, 0.0F, -3.1416F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(135, 70).addBox(-8.5407F, -3.4703F, 0.0F, 18.8824F, 11.9685F, 0.0F, N), PartPose.offsetAndRotation(13.2284F, -25.54F, -8.56F, 1.5708F, -0.5527F, -1.7322F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(173, 70).addBox(-10.3417F, -3.4703F, 0.0F, 18.8824F, 11.9685F, 0.0F, N), PartPose.offsetAndRotation(-13.2284F, -25.54F, -8.56F, 1.5708F, 0.5527F, 1.7322F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(210, 30).addBox(-7.5839F, -8.1422F, 0.0F, 13.5081F, 13.8799F, 0.0F, N), PartPose.offsetAndRotation(13.2153F, -25.62F, 5.44F, 1.5708F, -1.5632F, -1.7322F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(48, 31).addBox(-5.9242F, -8.1422F, 0.0F, 13.5081F, 13.8799F, 0.0F, N), PartPose.offsetAndRotation(-13.2153F, -25.62F, 5.44F, 1.5708F, 1.5632F, 1.7322F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(111, 137).addBox(-7.5471F, -1.5419F, 0.0F, 15.0944F, 3.0837F, 0.0F, N), PartPose.offsetAndRotation(12.4581F, -27.2F, -11.6F, 0.0F, 0.5586F, 1.5708F));
        body.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(142, 137).addBox(-7.5472F, -1.5419F, 0.0F, 15.0944F, 3.0837F, 0.0F, N), PartPose.offsetAndRotation(-12.4581F, -27.2F, -11.6F, 0.0F, 0.5586F, 1.5708F));
        body.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(87, 141).addBox(-6.4328F, -1.5256F, 0.0F, 12.8655F, 3.0512F, 0.0F, N), PartPose.offsetAndRotation(12.4419F, -27.3F, 10.1F, -3.1416F, -0.2035F, 1.5708F));
        body.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(113, 141).addBox(-6.4327F, -1.5256F, 0.0F, 12.8655F, 3.0512F, 0.0F, N), PartPose.offsetAndRotation(-12.4419F, -27.3F, 10.1F, -3.1416F, -0.2035F, 1.5708F));
        body.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(46, 172).addBox(-3.35F, -0.853F, 0.0F, 6.7F, 1.7061F, 0.0F, N), PartPose.offsetAndRotation(-11.2F, -34.1875F, -2.75F, -0.9625F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(60, 172).addBox(-3.35F, -0.853F, 0.0F, 6.7F, 1.7061F, 0.0F, N), PartPose.offsetAndRotation(11.2F, -34.1875F, -2.75F, -0.9625F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(154, 141).addBox(-3.35F, -1.5088F, 0.0F, 6.7F, 3.0176F, 0.0F, N), PartPose.offsetAndRotation(-9.0F, -34.8375F, -2.75F, -1.4629F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(168, 144).addBox(-3.35F, -1.5088F, 0.0F, 6.7F, 3.0176F, 0.0F, N), PartPose.offsetAndRotation(9.0F, -34.8375F, -2.75F, -1.6787F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(104, 101).addBox(-7.5F, -3.35F, 0.0F, 15.0F, 6.7F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -35.0F, -2.75F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(74, 172).addBox(-3.35F, -0.853F, 0.0F, 6.7F, 1.7061F, 0.0F, N), PartPose.offsetAndRotation(-11.2F, -34.1875F, 3.95F, -0.9625F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(88, 172).addBox(-3.35F, -0.853F, 0.0F, 6.7F, 1.7061F, 0.0F, N), PartPose.offsetAndRotation(11.2F, -34.1875F, 3.95F, -0.9625F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(182, 144).addBox(-3.35F, -1.5088F, 0.0F, 6.7F, 3.0176F, 0.0F, N), PartPose.offsetAndRotation(-9.0F, -34.8375F, 3.95F, -1.4629F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(196, 144).addBox(-3.35F, -1.5088F, 0.0F, 6.7F, 3.0176F, 0.0F, N), PartPose.offsetAndRotation(9.0F, -34.8375F, 3.95F, -1.6787F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(134, 101).addBox(-7.5F, -3.35F, 0.0F, 15.0F, 6.7F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -35.0F, 3.95F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(167, 148).addBox(-11.9F, -1.0259F, 0.0F, 23.8F, 2.0518F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -34.3F, -6.85F, -0.8199F, 0.0F, 0.0F));
        body.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(0, 149).addBox(-11.9F, -1.0259F, 0.0F, 23.8F, 2.0518F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -34.3F, 8.05F, 2.3217F, 0.0F, 3.1416F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(198, 160).addBox(-13.4F, -18.2F, -34.0F, 26.8F, 1.2F, 0.0F, N)
            .texOffs(106, 176).addBox(-12.6F, -18.7F, -34.0F, 25.2F, 0.5F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(138, 177).addBox(-2.4033F, -0.05F, 0.0F, 4.8065F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(-15.075F, -10.0F, -14.35F, 1.5708F, 0.0F, 1.5188F));
        body_detail.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(148, 177).addBox(-2.4033F, -0.05F, 0.0F, 4.8065F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(15.075F, -10.0F, -14.35F, -1.5708F, 0.0F, 1.6228F));
        body_detail.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(82, 177).addBox(-3.4794F, -0.0501F, 0.0F, 6.809F, 0.1009F, 0.0F, N), PartPose.offsetAndRotation(-15.025F, -15.725F, -14.35F, 1.6495F, -0.0001F, 1.6234F));
        body_detail.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(96, 177).addBox(-3.3296F, -0.0501F, 0.0F, 6.809F, 0.1009F, 0.0F, N), PartPose.offsetAndRotation(15.025F, -15.725F, -14.35F, 1.6495F, 0.0001F, -1.6234F));
        body_detail.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(206, 177).addBox(-1.0823F, -0.0963F, 0.0F, 2.1646F, 0.1926F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -19.85F, -14.35F, 2.5956F, 0.0F, 2.1516F));
        body_detail.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(211, 177).addBox(-1.0823F, -0.0963F, 0.0F, 2.1646F, 0.1926F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -19.85F, -14.35F, 2.5956F, 0.0F, -2.1516F));
        body_detail.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(8, 178).addBox(-0.9059F, -0.1F, 0.0F, 1.8118F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(-14.525F, -6.8F, 11.4F, 1.5708F, 0.0F, 1.0825F));
        body_detail.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(12, 178).addBox(-0.9059F, -0.1F, 0.0F, 1.8118F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(14.525F, -6.8F, 11.4F, -1.5708F, 0.0F, 2.0591F));
        body_detail.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(158, 177).addBox(-2.4033F, -0.1F, 0.0F, 4.8065F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(-15.075F, -10.0F, 11.4F, 1.5708F, 0.0F, 1.5188F));
        body_detail.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(168, 177).addBox(-2.4033F, -0.1F, 0.0F, 4.8065F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(15.075F, -10.0F, 11.4F, -1.5708F, 0.0F, 1.6228F));
        body_detail.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(110, 177).addBox(-3.5044F, -0.1001F, 0.0F, 6.809F, 0.2008F, 0.0F, N), PartPose.offsetAndRotation(-15.025F, -15.7F, 11.4F, 1.6237F, -0.0001F, 1.6238F));
        body_detail.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(124, 177).addBox(-3.3046F, -0.1001F, 0.0F, 6.809F, 0.2008F, 0.0F, N), PartPose.offsetAndRotation(15.025F, -15.7F, 11.4F, 1.6237F, 0.0001F, -1.6238F));
        body_detail.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(216, 177).addBox(-1.1241F, -0.1485F, 0.0F, 2.2482F, 0.2969F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -19.8F, 11.4F, 2.4026F, 0.0F, 2.1516F));
        body_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(221, 177).addBox(-1.1241F, -0.1485F, 0.0F, 2.2482F, 0.2969F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -19.8F, 11.4F, 2.4026F, 0.0F, -2.1516F));
        body_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(81, 174).addBox(-2.1414F, -0.7527F, 0.0F, 4.0066F, 1.4798F, 0.0F, N), PartPose.offsetAndRotation(-14.7875F, -10.55F, 33.1F, -1.849F, -0.0067F, -1.6565F));
        body_detail.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(90, 174).addBox(-1.8653F, -0.7527F, 0.0F, 4.0066F, 1.4798F, 0.0F, N), PartPose.offsetAndRotation(14.7875F, -10.55F, 33.1F, -1.849F, 0.0067F, 1.6565F));
        body_detail.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(102, 172).addBox(-3.2472F, -0.7139F, 0.0F, 6.4095F, 1.4316F, 0.0F, N), PartPose.offsetAndRotation(-14.7875F, -15.55F, 33.1F, 1.768F, 0.0006F, 1.6225F));
        body_detail.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(115, 172).addBox(-3.1623F, -0.7139F, 0.0F, 6.4095F, 1.4316F, 0.0F, N), PartPose.offsetAndRotation(14.7875F, -15.55F, 33.1F, 1.768F, -0.0006F, -1.6225F));
        body_detail.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(15, 175).addBox(-1.0048F, -0.7081F, 0.0F, 1.9469F, 1.4317F, 0.0F, N), PartPose.offsetAndRotation(-14.1625F, -19.5F, 33.1F, 1.7185F, 0.0082F, 2.0962F));
        body_detail.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(19, 175).addBox(-0.9421F, -0.7081F, 0.0F, 1.9469F, 1.4317F, 0.0F, N), PartPose.offsetAndRotation(14.1625F, -19.5F, 33.1F, 1.7185F, -0.0082F, -2.0962F));
        body_detail.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(85, 160).addBox(-14.5F, -0.7F, 0.0F, 29.0F, 1.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -19.3F, 33.8F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(182, 162).addBox(-7.6187F, -0.3F, -0.3F, 15.2375F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.7781F, -27.2F, -11.6F, 1.2701F, 0.5527F, 1.4094F));
        body_detail.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(214, 162).addBox(-7.6188F, -0.3F, -0.3F, 15.2375F, 0.6F, 0.6F, NSWED), PartPose.offsetAndRotation(-12.7781F, -27.2F, -11.6F, 1.8715F, 0.5527F, 1.7322F));
        body_detail.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(172, 164).addBox(-6.514F, -0.3F, -0.3F, 13.0279F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.7619F, -27.3F, 10.1F, -1.5708F, -0.2009F, 1.4094F));
        body_detail.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(200, 164).addBox(-6.5139F, -0.3F, -0.3F, 13.0279F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.7619F, -27.3F, 10.1F, -1.5708F, -0.2009F, 1.7322F));
        body_detail.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(179, 174).addBox(-1.1113F, -0.3688F, 0.0F, 2.3164F, 1.1064F, 0.0F, N), PartPose.offsetAndRotation(11.4333F, -33.9917F, -6.6F, 1.499F, -0.7044F, -2.4868F));
        body_detail.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(11, 173).addBox(-2.5559F, -0.7287F, 0.0F, 4.8549F, 1.0931F, 0.0F, N), PartPose.offsetAndRotation(9.9667F, -34.425F, -6.6F, -0.9898F, 0.3141F, 0.3081F));
        body_detail.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(184, 174).addBox(-1.205F, -0.3688F, 0.0F, 2.3164F, 1.1064F, 0.0F, N), PartPose.offsetAndRotation(-11.4333F, -33.9917F, -6.6F, 1.499F, 0.7044F, 2.4868F));
        body_detail.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(21, 173).addBox(-2.299F, -0.7287F, 0.0F, 4.8549F, 1.0931F, 0.0F, N), PartPose.offsetAndRotation(-9.9667F, -34.425F, -6.6F, -0.9898F, -0.3141F, -0.3081F));
        body_detail.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(189, 174).addBox(-1.205F, -0.3688F, 0.0F, 2.3164F, 1.1064F, 0.0F, N), PartPose.offsetAndRotation(11.4333F, -33.9917F, 7.8F, -1.6425F, -0.7044F, 0.6548F));
        body_detail.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(31, 174).addBox(-2.2991F, -0.7287F, 0.0F, 4.8549F, 1.0931F, 0.0F, N), PartPose.offsetAndRotation(9.9667F, -34.425F, 7.8F, 2.1518F, 0.3141F, -2.8335F));
        body_detail.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(194, 174).addBox(-1.1114F, -0.3688F, 0.0F, 2.3164F, 1.1064F, 0.0F, N), PartPose.offsetAndRotation(-11.4333F, -33.9917F, 7.8F, -1.6425F, 0.7044F, -0.6548F));
        body_detail.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(41, 174).addBox(-2.5558F, -0.7287F, 0.0F, 4.8549F, 1.0931F, 0.0F, N), PartPose.offsetAndRotation(-9.9667F, -34.425F, 7.8F, 2.1518F, -0.3141F, 2.8335F));
        PartDefinition hood = body.addOrReplaceChild("hood", CubeListBuilder.create(), PartPose.offset(0.0F, -21.15F, -14.4F));
        hood.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(215, 148).addBox(-7.0324F, -1.0866F, 0.0F, 13.6092F, 2.1834F, 0.0F, N), PartPose.offsetAndRotation(-6.55F, 2.1F, -18.7F, -0.9758F, 0.0007F, -0.0377F));
        hood.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(134, 149).addBox(-6.5768F, -1.0866F, 0.0F, 13.6092F, 2.1834F, 0.0F, N), PartPose.offsetAndRotation(6.55F, 2.1F, -18.7F, -0.9758F, -0.0007F, 0.0377F));
        hood.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(0, 116).addBox(-6.8679F, -2.6252F, 0.0F, 13.7043F, 5.261F, 0.0F, N), PartPose.offsetAndRotation(-6.825F, 1.1375F, -15.2F, -1.432F, 0.0008F, -0.031F));
        hood.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(58, 121).addBox(-6.8364F, -2.6252F, 0.0F, 13.7043F, 5.261F, 0.0F, N), PartPose.offsetAndRotation(6.825F, 1.1375F, -15.2F, -1.432F, -0.0008F, 0.031F));
        hood.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(86, 121).addBox(-6.9234F, -2.5045F, 0.0F, 13.8044F, 5.0091F, 0.0F, N), PartPose.offsetAndRotation(-6.875F, 0.625F, -10.1F, -1.5106F, 0.0F, -0.0254F));
        hood.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(114, 121).addBox(-6.881F, -2.5045F, 0.0F, 13.8044F, 5.0091F, 0.0F, N), PartPose.offsetAndRotation(6.875F, 0.625F, -10.1F, -1.5106F, 0.0F, 0.0254F));
        hood.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(225, 100).addBox(-6.906F, -3.803F, 0.0F, 13.812F, 7.6059F, 0.0F, N), PartPose.offsetAndRotation(-6.9F, 0.325F, -3.8F, -1.5314F, 0.0F, -0.0254F));
        hood.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(0, 101).addBox(-6.906F, -3.803F, 0.0F, 13.812F, 7.6059F, 0.0F, N), PartPose.offsetAndRotation(6.9F, 0.325F, -3.8F, -1.5314F, 0.0F, 0.0254F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(76, 31).addBox(0.0F, -21.0F, 10.8F, 13.4F, 13.0F, 0.5F, NSEDU)
            .texOffs(104, 31).addBox(-13.4F, -21.0F, 10.8F, 13.4F, 13.0F, 0.5F, NSWDU)
            .texOffs(31, 141).addBox(0.0F, -17.6F, -34.5F, 13.0F, 3.0F, 0.9F, NSEDU)
            .texOffs(59, 141).addBox(-13.0F, -17.6F, -34.5F, 13.0F, 3.0F, 0.9F, NSWDU)
            .texOffs(183, 115).addBox(0.0F, -10.2F, -35.0F, 13.2F, 4.2F, 1.8F, NSEDU)
            .texOffs(213, 115).addBox(-13.2F, -10.2F, -35.0F, 13.2F, 4.2F, 1.8F, NSWDU)
            .texOffs(173, 140).addBox(-7.0F, -12.8F, -34.6F, 14.0F, 2.4F, 1.2F, CubeDeformation.NONE)
            .texOffs(55, 127).addBox(-9.0F, -6.0F, -34.6F, 18.0F, 0.8F, 3.6F, NSWEU)
            .texOffs(235, 140).addBox(-3.4F, -10.7F, -35.05F, 6.8F, 3.4F, 0.3F, NWEDU)
            .texOffs(14, 145).addBox(-3.0F, -10.3F, -35.25F, 6.0F, 2.6F, 0.4F, NWEDU)
            .texOffs(27, 145).addBox(10.1F, -13.8F, 13.2F, 3.6F, 1.4F, 2.4F, WD)
            .texOffs(40, 145).addBox(10.1F, -13.8F, 26.4F, 3.6F, 1.4F, 2.4F, SWD)
            .texOffs(53, 145).addBox(-13.7F, -13.8F, 13.2F, 3.6F, 1.4F, 2.4F, ED)
            .texOffs(66, 145).addBox(-13.7F, -13.8F, 26.4F, 3.6F, 1.4F, 2.4F, SED)
            .texOffs(44, 83).addBox(4.5F, -20.3F, 11.9F, 9.2F, 7.9F, 0.6F, NSU)
            .texOffs(200, 91).addBox(-4.5F, -20.3F, 11.9F, 9.0F, 7.9F, 0.6F, NSU)
            .texOffs(220, 91).addBox(-13.7F, -20.3F, 11.9F, 9.2F, 7.9F, 0.6F, NSU)
            .texOffs(0, 92).addBox(4.5F, -20.2F, 32.8F, 9.0F, 8.0F, 0.5F, N)
            .texOffs(19, 92).addBox(-4.5F, -20.2F, 32.8F, 9.0F, 8.0F, 0.5F, N)
            .texOffs(38, 92).addBox(-13.5F, -20.2F, 32.8F, 9.0F, 8.0F, 0.5F, N)
            .texOffs(204, 140).addBox(0.0F, -21.4F, 12.4F, 12.8F, 1.1F, 2.4F, NSED)
            .texOffs(0, 141).addBox(-12.8F, -21.4F, 12.4F, 12.8F, 1.1F, 2.4F, NSWD)
            .texOffs(216, 121).addBox(0.0F, -20.8F, 14.6F, 12.6F, 0.4F, 4.4F, SED)
            .texOffs(216, 126).addBox(-12.6F, -20.8F, 14.6F, 12.6F, 0.4F, 4.4F, SWD)
            .texOffs(119, 115).addBox(0.0F, -9.6F, 33.2F, 13.6F, 3.2F, 2.2F, NSEDU)
            .texOffs(151, 115).addBox(-13.6F, -9.6F, 33.2F, 13.6F, 3.2F, 2.2F, NSWDU)
            .texOffs(139, 141).addBox(-3.4F, -12.1F, 33.9F, 6.8F, 3.4F, 0.3F, SWED)
            .texOffs(79, 145).addBox(-3.0F, -11.7F, 34.0F, 6.0F, 2.6F, 0.4F, SWED)
            .texOffs(0, 45).addBox(-12.8F, -20.6F, -14.0F, 25.6F, 12.0F, 0.6F, NSWEU)
            .texOffs(58, 115).addBox(-12.8F, -22.2F, -15.6F, 25.6F, 1.2F, 4.4F, NSWED)
            .texOffs(0, 122).addBox(-12.8F, -21.0F, -14.4F, 25.6F, 2.2F, 2.8F, NS)
            .texOffs(0, 137).addBox(-12.8F, -18.8F, -14.4F, 25.6F, 1.6F, 2.0F, NSU)
            .texOffs(38, 132).addBox(4.0F, -23.2F, -13.6F, 6.0F, 1.6F, 2.7F, NSWED)
            .texOffs(166, 100).addBox(-11.7F, -10.6F, 0.3F, 23.4F, 1.6F, 5.9F, NS), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(48, 17).addBox(-14.4305F, -8.9643F, 0.0F, 27.0008F, 13.9218F, 0.0F, N), PartPose.offsetAndRotation(12.9047F, -24.7277F, -1.2F, 1.5708F, -1.5632F, -1.7322F));
        trim.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(103, 17).addBox(-12.5703F, -8.9643F, 0.0F, 27.0008F, 13.9218F, 0.0F, N), PartPose.offsetAndRotation(-12.9047F, -24.7277F, -1.2F, 1.5708F, 1.5632F, 1.7322F));
        trim.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(80, 82).addBox(-7.8603F, -3.6127F, 0.0F, 14.3966F, 9.6926F, 0.0F, N), PartPose.offsetAndRotation(12.7689F, -27.1179F, -5.7F, 1.5708F, -0.4925F, -1.7322F));
        trim.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(109, 82).addBox(-6.5363F, -3.6127F, 0.0F, 14.3966F, 9.6926F, 0.0F, N), PartPose.offsetAndRotation(-12.7689F, -27.1179F, -5.7F, 1.5708F, 0.4925F, 1.7322F));
        trim.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(80, 71).addBox(-5.56F, -5.4508F, 0.0F, 9.8F, 10.4356F, 0.0F, N), PartPose.offsetAndRotation(12.8063F, -26.8879F, 5.36F, -0.1614F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(100, 71).addBox(-4.24F, -5.4508F, 0.0F, 9.8F, 10.4356F, 0.0F, N), PartPose.offsetAndRotation(-12.8063F, -26.8879F, 5.36F, -0.1614F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(164, 0).addBox(-13.2F, -7.5472F, 0.0F, 26.4F, 15.0944F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -27.1364F, -11.4982F, -0.5586F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(188, 44).addBox(-13.1674F, -6.4328F, 0.0F, 26.3349F, 12.8655F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -27.2757F, 9.9825F, 2.9381F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(164, 16).addBox(-11.4F, -7.5F, 0.0F, 22.8F, 15.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -33.35F, 0.6F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(53, 45).addBox(-8.6F, -6.3F, 0.0F, 17.2F, 12.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -34.88F, 0.7F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NSWDU), PartPose.offsetAndRotation(12.65F, -7.0F, -22.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, SD), PartPose.offsetAndRotation(12.65F, -7.0F, -22.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, SD), PartPose.offsetAndRotation(12.65F, -7.0F, -22.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(12.65F, -7.0F, -22.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(12.65F, -7.0F, -22.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(12.65F, -7.0F, -22.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(12.65F, -7.0F, -22.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NSEDU), PartPose.offsetAndRotation(12.65F, -7.0F, -22.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-8.3F, -8.3F, 0.0F, 16.6F, 16.6F, 0.0F, N), PartPose.offsetAndRotation(10.4F, -7.0F, -22.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NSWDU), PartPose.offsetAndRotation(-12.65F, -7.0F, -22.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, SU), PartPose.offsetAndRotation(-12.65F, -7.0F, -22.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-12.65F, -7.0F, -22.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-12.65F, -7.0F, -22.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-12.65F, -7.0F, -22.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-12.65F, -7.0F, -22.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-12.65F, -7.0F, -22.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NSEDU), PartPose.offsetAndRotation(-12.65F, -7.0F, -22.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(34, 0).addBox(-8.3F, -8.3F, 0.0F, 16.6F, 16.6F, 0.0F, N), PartPose.offsetAndRotation(-10.4F, -7.0F, -22.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NSWDU), PartPose.offsetAndRotation(12.65F, -7.0F, 21.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(12.65F, -7.0F, 21.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, S), PartPose.offsetAndRotation(12.65F, -7.0F, 21.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(12.65F, -7.0F, 21.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(12.65F, -7.0F, 21.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, S), PartPose.offsetAndRotation(12.65F, -7.0F, 21.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(12.65F, -7.0F, 21.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NSEDU), PartPose.offsetAndRotation(12.65F, -7.0F, 21.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(68, 0).addBox(-8.3F, -8.3F, 0.0F, 16.6F, 16.6F, 0.0F, N), PartPose.offsetAndRotation(10.4F, -7.0F, 21.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NSWDU), PartPose.offsetAndRotation(-12.65F, -7.0F, 21.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-12.65F, -7.0F, 21.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NS), PartPose.offsetAndRotation(-12.65F, -7.0F, 21.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-12.65F, -7.0F, 21.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-12.65F, -7.0F, 21.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NS), PartPose.offsetAndRotation(-12.65F, -7.0F, 21.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-12.65F, -7.0F, 21.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(175, 132).addBox(-1.8844F, -2.25F, -8.5F, 3.7688F, 4.5F, 0.2F, NSEDU), PartPose.offsetAndRotation(-12.65F, -7.0F, 21.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(102, 0).addBox(-8.3F, -8.3F, 0.0F, 16.6F, 16.6F, 0.0F, N), PartPose.offsetAndRotation(-10.4F, -7.0F, 21.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(217, 0).addBox(0.0F, 0.5F, -7.4F, 10.0F, 12.5F, 2.0F, SEU)
            .texOffs(217, 15).addBox(0.0F, -12.0F, -7.4F, 10.0F, 12.5F, 2.0F, NSED)
            .texOffs(0, 17).addBox(-10.0F, 0.5F, -7.4F, 10.0F, 12.5F, 2.0F, SWU)
            .texOffs(24, 17).addBox(-10.0F, -12.0F, -7.4F, 10.0F, 12.5F, 2.0F, NSWD)
            .texOffs(211, 70).addBox(4.5F, -22.5F, -12.4F, 9.2F, 10.5F, 0.8F, NSE)
            .texOffs(231, 70).addBox(4.5F, -33.2F, -12.4F, 9.2F, 10.7F, 0.8F, NSE)
            .texOffs(0, 71).addBox(-4.5F, -22.5F, -12.4F, 9.0F, 10.5F, 0.8F, NS)
            .texOffs(20, 71).addBox(-4.5F, -33.2F, -12.4F, 9.0F, 10.7F, 0.8F, NS)
            .texOffs(40, 71).addBox(-13.7F, -22.5F, -12.4F, 9.2F, 10.5F, 0.8F, NSW)
            .texOffs(60, 71).addBox(-13.7F, -33.2F, -12.4F, 9.2F, 10.7F, 0.8F, NSW)
            .texOffs(136, 0).addBox(10.1F, -27.6F, -15.4F, 3.6F, 13.2F, 3.0F, NWD)
            .texOffs(150, 0).addBox(-13.7F, -27.6F, -15.4F, 3.6F, 13.2F, 3.0F, NED)
            .texOffs(184, 132).addBox(-0.9F, -36.4F, -6.4F, 1.8F, 3.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(88, 45).addBox(0.0F, 1.5F, -8.6F, 12.8F, 11.9F, 0.6F, NSEU)
            .texOffs(115, 45).addBox(0.0F, -10.6F, -8.6F, 12.8F, 12.1F, 0.6F, NSED)
            .texOffs(142, 45).addBox(-12.8F, 1.5F, -8.6F, 12.8F, 11.9F, 0.6F, NSWU)
            .texOffs(169, 57).addBox(-12.8F, -10.6F, -8.6F, 12.8F, 12.1F, 0.6F, NSWD)
            .texOffs(241, 0).addBox(-1.9F, -0.6F, -11.8F, 3.8F, 10.2F, 3.2F, NWEU)
            .texOffs(48, 115).addBox(-1.7F, -0.6F, -13.1F, 3.4F, 5.5F, 1.3F, NWEDU)
            .texOffs(40, 158).addBox(-0.9F, 4.6F, -12.1F, 1.8F, 2.0F, 0.4F, NWEU)
            .texOffs(16, 109).addBox(3.8F, 4.3F, -10.4F, 6.4F, 5.2F, 1.4F, WD)
            .texOffs(32, 115).addBox(-10.2F, 4.3F, -10.4F, 6.4F, 5.2F, 1.4F, ED)
            .texOffs(57, 92).addBox(4.12F, -6.2F, -12.0F, 7.76F, 6.7F, 1.6F, NWU)
            .texOffs(76, 92).addBox(-3.88F, -6.2F, -12.0F, 7.76F, 6.7F, 1.6F, NWEU)
            .texOffs(95, 92).addBox(-11.88F, -6.2F, -12.0F, 7.76F, 6.7F, 1.6F, NEU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(10, 158).addBox(-1.103F, -1.1018F, 0.0F, 2.2063F, 2.2034F, 0.0F, N), PartPose.offsetAndRotation(14.9396F, -15.1043F, -29.303F, -0.0557F, -1.5328F, 0.0014F));
        trim.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(0, 83).addBox(12.0F, -20.2F, -14.1F, 10.5F, 7.8F, 0.4F, NSWU)
            .texOffs(200, 82).addBox(22.5F, -20.2F, -14.1F, 10.7F, 7.8F, 0.4F, NSEU)
            .texOffs(22, 83).addBox(12.0F, -20.2F, 13.7F, 10.5F, 7.8F, 0.4F, NSWU)
            .texOffs(223, 82).addBox(22.5F, -20.2F, 13.7F, 10.7F, 7.8F, 0.4F, NSEU)
            .texOffs(210, 144).addBox(-10.2F, -12.55F, -10.5F, 5.9F, 2.35F, 1.0F, SD)
            .texOffs(224, 144).addBox(-10.2F, -12.55F, -4.5F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(238, 144).addBox(-10.2F, -12.55F, 3.5F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(0, 145).addBox(-10.2F, -12.55F, 9.5F, 5.9F, 2.35F, 1.0F, NSD)
            .texOffs(196, 57).addBox(-12.6F, -21.4F, 12.5F, 11.0F, 12.2F, 0.5F, NSEDU)
            .texOffs(219, 57).addBox(-12.6F, -21.4F, -13.0F, 11.0F, 12.2F, 0.5F, NSEDU)
            .texOffs(228, 157).addBox(-11.4F, -12.4F, 12.3F, 2.4F, 2.4F, 0.3F, NED)
            .texOffs(234, 157).addBox(-11.4F, -12.4F, -12.6F, 2.4F, 2.4F, 0.3F, SED)
            .texOffs(0, 58).addBox(-0.2F, -21.4F, 12.5F, 10.2F, 12.2F, 0.5F, CubeDeformation.NONE)
            .texOffs(22, 58).addBox(-0.2F, -21.4F, -13.0F, 10.2F, 12.2F, 0.5F, CubeDeformation.NONE)
            .texOffs(240, 157).addBox(1.0F, -12.4F, 12.3F, 2.4F, 2.4F, 0.3F, NWED)
            .texOffs(246, 157).addBox(1.0F, -12.4F, -12.6F, 2.4F, 2.4F, 0.3F, SWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(125, 145).addBox(-1.6F, -1.2F, -0.75F, 3.2F, 2.4F, 1.5F, CubeDeformation.NONE)
            .texOffs(184, 157).addBox(-1.3F, -0.95F, -1.15F, 2.6F, 1.85F, 0.4F, NWEDU)
            .texOffs(210, 157).addBox(-1.35F, -0.95F, 0.75F, 2.7F, 1.9F, 0.12F, SWEDU), PartPose.offsetAndRotation(17.3F, -23.1F, -11.4F, 0.0F, -0.1571F, 0.0F));
        trim.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(135, 145).addBox(-1.6F, -1.2F, -0.75F, 3.2F, 2.4F, 1.5F, CubeDeformation.NONE)
            .texOffs(191, 157).addBox(-1.3F, -0.95F, -1.15F, 2.6F, 1.85F, 0.4F, NWEDU)
            .texOffs(216, 157).addBox(-1.35F, -0.95F, 0.75F, 2.7F, 1.9F, 0.12F, SWEDU), PartPose.offsetAndRotation(-17.3F, -23.1F, -11.4F, 0.0F, 0.1571F, 0.0F));
        trim.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(222, 157).addBox(6.0F, -21.0F, -10.75F, 2.0F, 1.6F, 0.75F, SWED), PartPose.offsetAndRotation(0.0F, -6.2878F, 7.5625F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(132, 92).addBox(-3.4F, -3.35F, -0.7F, 6.8F, 6.7F, 1.4F, NWD), PartPose.offsetAndRotation(7.0F, -11.1F, -7.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(101, 58).addBox(3.7F, -22.5F, -4.7F, 6.6F, 11.1F, 1.4F, NSWED)
            .texOffs(176, 82).addBox(9.5F, -20.5F, -5.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(182, 82).addBox(3.5F, -20.5F, -5.5F, 1.0F, 7.9F, 2.0F, NSWED)
            .texOffs(129, 132).addBox(4.9F, -26.8F, -4.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE)
            .texOffs(118, 58).addBox(-10.3F, -22.5F, -4.7F, 6.6F, 11.1F, 1.4F, NSWED)
            .texOffs(188, 82).addBox(-4.5F, -20.5F, -5.5F, 1.0F, 7.9F, 2.0F, NSWED)
            .texOffs(194, 82).addBox(-10.5F, -20.5F, -5.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(141, 132).addBox(-9.1F, -26.8F, -4.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.6241F, -2.462F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(149, 92).addBox(-3.4F, -3.35F, -0.7F, 6.8F, 6.7F, 1.4F, NEDU), PartPose.offsetAndRotation(-7.0F, -11.1F, -7.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(44, 58).addBox(4.12F, -22.0F, 5.2F, 7.76F, 10.6F, 1.5F, NSWED)
            .texOffs(63, 58).addBox(-3.88F, -22.0F, 5.2F, 7.76F, 10.6F, 1.5F, NSWED)
            .texOffs(82, 58).addBox(-11.88F, -22.0F, 5.2F, 7.76F, 10.6F, 1.5F, NSWED)
            .texOffs(103, 145).addBox(5.1F, -24.6F, 5.3F, 3.8F, 2.6F, 1.2F, NSWED)
            .texOffs(114, 145).addBox(-8.9F, -24.6F, 5.3F, 3.8F, 2.6F, 1.2F, NSWED), PartPose.offsetAndRotation(0.0F, -1.455F, -2.2434F, -0.2094F, 0.0F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(198, 157).addBox(7.4F, -8.6F, -35.0F, 2.0F, 1.4F, 1.0F, N)
            .texOffs(204, 157).addBox(-9.4F, -8.6F, -35.0F, 2.0F, 1.4F, 1.0F, N)
            .texOffs(154, 172).addBox(-2.6F, -16.2F, -34.85F, 5.2F, 1.3F, 0.45F, NWEDU)
            .texOffs(143, 160).addBox(-13.0F, -20.9F, -15.9F, 26.0F, 0.45F, 1.4F, CubeDeformation.NONE)
            .texOffs(65, 158).addBox(13.15F, -19.2F, 13.8F, 0.5F, 1.0F, 1.2F, NSWD)
            .texOffs(69, 158).addBox(13.15F, -19.2F, 29.2F, 0.5F, 1.0F, 1.2F, NSWD)
            .texOffs(73, 158).addBox(-13.65F, -19.2F, 13.8F, 0.5F, 1.0F, 1.2F, NSED)
            .texOffs(77, 158).addBox(-13.65F, -19.2F, 29.2F, 0.5F, 1.0F, 1.2F, NSED)
            .texOffs(0, 169).addBox(4.5F, -20.7F, 11.7F, 9.2F, 0.8F, 1.0F, NSDU)
            .texOffs(105, 170).addBox(-4.5F, -20.7F, 11.7F, 9.0F, 0.8F, 1.0F, NSDU)
            .texOffs(21, 169).addBox(-13.7F, -20.7F, 11.7F, 9.2F, 0.8F, 1.0F, NSDU)
            .texOffs(42, 170).addBox(4.5F, -20.7F, 32.7F, 9.0F, 0.7F, 1.15F, NSED)
            .texOffs(63, 170).addBox(-4.5F, -20.7F, 32.7F, 9.0F, 0.7F, 1.15F, NSD)
            .texOffs(84, 170).addBox(-13.5F, -20.7F, 32.7F, 9.0F, 0.7F, 1.15F, NSWD)
            .texOffs(219, 174).addBox(-11.6F, -8.2F, 35.3F, 2.2F, 0.8F, 0.3F, SWEDU)
            .texOffs(224, 174).addBox(9.4F, -8.2F, 35.3F, 2.2F, 0.8F, 0.3F, SWEDU)
            .texOffs(54, 176).addBox(-12.8F, -20.6F, -11.7F, 25.6F, 0.4F, 0.22F, SD)
            .texOffs(141, 174).addBox(10.3F, -20.35F, -11.7F, 2.2F, 1.1F, 0.35F, SWD)
            .texOffs(147, 174).addBox(-12.5F, -20.35F, -11.7F, 2.2F, 1.1F, 0.35F, SED)
            .texOffs(153, 174).addBox(-4.7F, -20.35F, -11.7F, 2.2F, 1.1F, 0.35F, SWED)
            .texOffs(0, 173).addBox(-9.6F, -18.7F, -12.5F, 5.2F, 1.2F, 0.3F, SWE)
            .texOffs(45, 158).addBox(-12.6F, -16.3F, -10.5F, 0.5F, 0.5F, 1.6F, SED)
            .texOffs(50, 158).addBox(12.1F, -16.3F, -10.5F, 0.5F, 0.5F, 1.6F, NSWD)
            .texOffs(55, 158).addBox(-12.6F, -16.3F, 1.5F, 0.5F, 0.5F, 1.6F, NSED)
            .texOffs(60, 158).addBox(12.1F, -16.3F, 1.5F, 0.5F, 0.5F, 1.6F, NSWD), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(52, 168).addBox(-5.9216F, -0.56F, -0.36F, 11.8432F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.7787F, -26.9331F, -9.4662F, 1.2392F, 0.4925F, 1.4094F));
        trim_detail.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(78, 168).addBox(-5.9216F, -0.56F, -0.36F, 11.8432F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.7787F, -26.9331F, -9.4662F, 1.9024F, 0.4925F, 1.7322F));
        trim_detail.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(16, 171).addBox(-3.2902F, -0.56F, -0.36F, 6.5804F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.4388F, -29.0211F, 8.4317F, -1.5708F, 0.2456F, -1.7322F));
        trim_detail.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(31, 172).addBox(-3.2902F, -0.56F, -0.36F, 6.5804F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.4388F, -29.0211F, 8.4317F, -1.5708F, 0.2456F, -1.4094F));
        trim_detail.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(118, 162).addBox(-7.6187F, -0.42F, -0.3F, 15.2375F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.3659F, -27.1036F, -11.25F, 1.2701F, 0.5527F, 1.4094F));
        trim_detail.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(150, 162).addBox(-7.6188F, -0.42F, -0.3F, 15.2375F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.3659F, -27.1036F, -11.25F, 1.8715F, 0.5527F, 1.7322F));
        trim_detail.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(116, 164).addBox(-6.514F, -0.42F, -0.3F, 13.0279F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.3497F, -27.2036F, 9.75F, -1.5708F, -0.2009F, 1.4094F));
        trim_detail.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(144, 164).addBox(-6.5139F, -0.42F, -0.3F, 13.0279F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.3497F, -27.2036F, 9.75F, -1.5708F, -0.2009F, 1.7322F));
        trim_detail.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(198, 168).addBox(-5.4204F, -0.6F, 0.0F, 10.8409F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(13.0847F, -27.1693F, -0.9F, -1.5708F, 0.0F, 1.4094F));
        trim_detail.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(220, 168).addBox(-5.4204F, -0.6F, 0.0F, 10.8409F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(-13.0847F, -27.1693F, -0.9F, 1.5708F, 0.0F, 1.7322F));
        trim_detail.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(52, 161).addBox(-7.6187F, -0.24F, -0.5F, 15.2375F, 0.48F, 1.0F, NWEDU), PartPose.offsetAndRotation(11.7581F, -27.2F, -11.6F, 1.2701F, 0.5527F, 1.4094F));
        trim_detail.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(85, 162).addBox(-7.6188F, -0.24F, -0.5F, 15.2375F, 0.48F, 1.0F, SWEDU), PartPose.offsetAndRotation(-11.7581F, -27.2F, -11.6F, 1.8715F, 0.5527F, 1.7322F));
        trim_detail.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(0, 163).addBox(-6.514F, -0.24F, -0.5F, 13.0279F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.7419F, -27.3F, 10.1F, -1.5708F, -0.2009F, 1.4094F));
        trim_detail.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(29, 163).addBox(-6.5139F, -0.24F, -0.5F, 13.0279F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.7419F, -27.3F, 10.1F, -1.5708F, -0.2009F, 1.7322F));
        trim_detail.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(157, 176).addBox(-11.9F, -0.22F, -0.22F, 23.8F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.9685F, -21.6161F, -1.5F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(206, 176).addBox(-11.9F, -0.22F, -0.22F, 23.8F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.9685F, -21.6161F, -1.5F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(56, 152).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSWDU), PartPose.offsetAndRotation(15.2F, -7.0F, -22.0F, 1.5708F, -0.0029F, -1.5708F));
        trim_detail.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(64, 152).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(15.2F, -7.0F, -22.0F, 1.5708F, -0.288F, -1.5708F));
        trim_detail.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(72, 152).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(15.2F, -7.0F, -22.0F, 1.5708F, -0.573F, -1.5708F));
        trim_detail.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(80, 152).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(15.2F, -7.0F, -22.0F, 1.5708F, -0.8581F, -1.5708F));
        trim_detail.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(88, 152).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(15.2F, -7.0F, -22.0F, 1.5708F, -1.1432F, -1.5708F));
        trim_detail.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(96, 152).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(15.2F, -7.0F, -22.0F, 1.5708F, -1.4283F, -1.5708F));
        trim_detail.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(104, 152).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(15.2F, -7.0F, -22.0F, -1.5708F, -1.4283F, 1.5708F));
        trim_detail.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(112, 152).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(15.2F, -7.0F, -22.0F, -1.5708F, -1.1432F, 1.5708F));
        trim_detail.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(120, 152).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(15.2F, -7.0F, -22.0F, -1.5708F, -0.8581F, 1.5708F));
        trim_detail.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(128, 152).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(15.2F, -7.0F, -22.0F, -1.5708F, -0.573F, 1.5708F));
        trim_detail.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(136, 152).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(15.2F, -7.0F, -22.0F, -1.5708F, -0.288F, 1.5708F));
        trim_detail.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(144, 152).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSEDU), PartPose.offsetAndRotation(15.2F, -7.0F, -22.0F, -1.5708F, -0.0029F, 1.5708F));
        trim_detail.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(152, 152).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSWDU), PartPose.offsetAndRotation(-15.2F, -7.0F, -22.0F, 1.5708F, -0.0029F, -1.5708F));
        trim_detail.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(160, 154).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(-15.2F, -7.0F, -22.0F, 1.5708F, -0.288F, -1.5708F));
        trim_detail.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(168, 154).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(-15.2F, -7.0F, -22.0F, 1.5708F, -0.573F, -1.5708F));
        trim_detail.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(176, 154).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(-15.2F, -7.0F, -22.0F, 1.5708F, -0.8581F, -1.5708F));
        trim_detail.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(184, 154).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(-15.2F, -7.0F, -22.0F, 1.5708F, -1.1432F, -1.5708F));
        trim_detail.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(192, 154).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(-15.2F, -7.0F, -22.0F, 1.5708F, -1.4283F, -1.5708F));
        trim_detail.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(200, 154).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(-15.2F, -7.0F, -22.0F, -1.5708F, -1.4283F, 1.5708F));
        trim_detail.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(208, 154).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(-15.2F, -7.0F, -22.0F, -1.5708F, -1.1432F, 1.5708F));
        trim_detail.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(216, 154).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(-15.2F, -7.0F, -22.0F, -1.5708F, -0.8581F, 1.5708F));
        trim_detail.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(224, 154).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(-15.2F, -7.0F, -22.0F, -1.5708F, -0.573F, 1.5708F));
        trim_detail.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(232, 154).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(-15.2F, -7.0F, -22.0F, -1.5708F, -0.288F, 1.5708F));
        trim_detail.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(240, 154).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSEDU), PartPose.offsetAndRotation(-15.2F, -7.0F, -22.0F, -1.5708F, -0.0029F, 1.5708F));
        trim_detail.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(248, 154).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSWDU), PartPose.offsetAndRotation(15.2F, -7.0F, 21.0F, 1.5708F, -0.0029F, -1.5708F));
        trim_detail.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(0, 155).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(15.2F, -7.0F, 21.0F, 1.5708F, -0.288F, -1.5708F));
        trim_detail.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(8, 155).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(15.2F, -7.0F, 21.0F, 1.5708F, -0.573F, -1.5708F));
        trim_detail.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(16, 155).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(15.2F, -7.0F, 21.0F, 1.5708F, -0.8581F, -1.5708F));
        trim_detail.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(24, 155).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(15.2F, -7.0F, 21.0F, 1.5708F, -1.1432F, -1.5708F));
        trim_detail.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(32, 155).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NDU), PartPose.offsetAndRotation(15.2F, -7.0F, 21.0F, 1.5708F, -1.4283F, -1.5708F));
        trim_detail.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(40, 155).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NDU), PartPose.offsetAndRotation(15.2F, -7.0F, 21.0F, -1.5708F, -1.4283F, 1.5708F));
        trim_detail.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(48, 155).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(15.2F, -7.0F, 21.0F, -1.5708F, -1.1432F, 1.5708F));
        trim_detail.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(56, 155).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(15.2F, -7.0F, 21.0F, -1.5708F, -0.8581F, 1.5708F));
        trim_detail.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(64, 155).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(15.2F, -7.0F, 21.0F, -1.5708F, -0.573F, 1.5708F));
        trim_detail.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(72, 155).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(15.2F, -7.0F, 21.0F, -1.5708F, -0.288F, 1.5708F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim = root.getChild("trim");
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(80, 155).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSEDU), PartPose.offsetAndRotation(15.2F, -7.0F, 21.0F, -1.5708F, -0.0029F, 1.5708F));
        trim_detail.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(88, 155).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSWDU), PartPose.offsetAndRotation(-15.2F, -7.0F, 21.0F, 1.5708F, -0.0029F, -1.5708F));
        trim_detail.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(96, 155).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(-15.2F, -7.0F, 21.0F, 1.5708F, -0.288F, -1.5708F));
        trim_detail.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(104, 155).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(-15.2F, -7.0F, 21.0F, 1.5708F, -0.573F, -1.5708F));
        trim_detail.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(112, 155).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(-15.2F, -7.0F, 21.0F, 1.5708F, -0.8581F, -1.5708F));
        trim_detail.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(120, 155).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(-15.2F, -7.0F, 21.0F, 1.5708F, -1.1432F, -1.5708F));
        trim_detail.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(128, 155).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, SDU), PartPose.offsetAndRotation(-15.2F, -7.0F, 21.0F, 1.5708F, -1.4283F, -1.5708F));
        trim_detail.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(136, 155).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, SDU), PartPose.offsetAndRotation(-15.2F, -7.0F, 21.0F, -1.5708F, -1.4283F, 1.5708F));
        trim_detail.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(144, 155).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(-15.2F, -7.0F, 21.0F, -1.5708F, -1.1432F, 1.5708F));
        trim_detail.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(152, 155).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(-15.2F, -7.0F, 21.0F, -1.5708F, -0.8581F, 1.5708F));
        trim_detail.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(160, 157).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(-15.2F, -7.0F, 21.0F, -1.5708F, -0.573F, 1.5708F));
        trim_detail.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(168, 157).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSDU), PartPose.offsetAndRotation(-15.2F, -7.0F, 21.0F, -1.5708F, -0.288F, 1.5708F));
        trim_detail.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(176, 157).addBox(-1.3059F, -9.1F, -0.6F, 2.6119F, 1.05F, 1.2F, NSEDU), PartPose.offsetAndRotation(-15.2F, -7.0F, 21.0F, -1.5708F, -0.0029F, 1.5708F));
        trim_detail.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(251, 14).addBox(13.5F, -22.5F, -20.75F, 1.4F, 10.7F, 0.75F, NSWEU)
            .texOffs(251, 26).addBox(13.5F, -33.3F, -20.75F, 1.4F, 10.8F, 0.75F, NSWED)
            .texOffs(251, 38).addBox(-14.9F, -22.5F, -20.75F, 1.4F, 10.7F, 0.75F, NSWEU)
            .texOffs(251, 50).addBox(-14.9F, -33.3F, -20.75F, 1.4F, 10.8F, 0.75F, NSWED)
            .texOffs(28, 101).addBox(-12.6F, 4.1F, -14.6F, 1.2F, 6.6F, 0.8F, NED)
            .texOffs(32, 101).addBox(11.4F, 4.1F, -14.6F, 1.2F, 6.6F, 0.8F, NSWD)
            .texOffs(36, 101).addBox(-12.6F, -7.9F, -14.6F, 1.2F, 6.6F, 0.8F, NEDU)
            .texOffs(40, 101).addBox(11.4F, -7.9F, -14.6F, 1.2F, 6.6F, 0.8F, NWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(25, 158).addBox(-0.3314F, -0.8F, -0.8F, 0.6627F, 0.8F, 1.6F, NSD), PartPose.offsetAndRotation(0.0F, -7.0F, 36.0F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(25, 158).addBox(-0.3314F, -0.8F, -0.8F, 0.6627F, 0.8F, 1.6F, NSD), PartPose.offsetAndRotation(0.0F, -7.0F, 36.0F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(25, 158).addBox(-0.3314F, -0.8F, -0.8F, 0.6627F, 0.8F, 1.6F, ND), PartPose.offsetAndRotation(0.0F, -7.0F, 36.0F, 1.5708F, 1.1781F, 3.1416F));
        trim_detail.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(25, 158).addBox(-0.3314F, -0.8F, -0.8F, 0.6627F, 0.8F, 1.6F, N), PartPose.offsetAndRotation(0.0F, -7.0F, 36.0F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(25, 158).addBox(-0.3314F, -0.8F, -0.8F, 0.6627F, 0.8F, 1.6F, N), PartPose.offsetAndRotation(0.0F, -7.0F, 36.0F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(25, 158).addBox(-0.3314F, -0.8F, -0.8F, 0.6627F, 0.8F, 1.6F, ND), PartPose.offsetAndRotation(0.0F, -7.0F, 36.0F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(25, 158).addBox(-0.3314F, -0.8F, -0.8F, 0.6627F, 0.8F, 1.6F, NSD), PartPose.offsetAndRotation(0.0F, -7.0F, 36.0F, -1.5708F, -1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(25, 158).addBox(-0.3314F, -0.8F, -0.8F, 0.6627F, 0.8F, 1.6F, NSD), PartPose.offsetAndRotation(0.0F, -7.0F, 36.0F, -1.5708F, -0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-12.4F, -7.0F, 14.4F, 11.9F, 1.4F, 1.1F, NSWDU)
            .texOffs(162, 151).addBox(-0.5F, -7.0F, 14.4F, 12.1F, 1.4F, 1.1F, NSEDU)
            .texOffs(0, 152).addBox(-12.4F, -7.0F, -15.5F, 11.9F, 1.4F, 1.1F, NSWDU)
            .texOffs(189, 151).addBox(-0.5F, -7.0F, -15.5F, 12.1F, 1.4F, 1.1F, NSEDU)
            .texOffs(229, 174).addBox(-4.9F, -18.15F, -14.97F, 2.4F, 1.1F, 0.08F, CubeDeformation.NONE)
            .texOffs(178, 177).addBox(-5.1F, -18.05F, -15.5F, 3.0F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(234, 174).addBox(-4.9F, -18.15F, 14.93F, 2.4F, 1.1F, 0.08F, CubeDeformation.NONE)
            .texOffs(185, 177).addBox(-5.1F, -18.05F, 15.05F, 3.0F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(239, 174).addBox(6.1F, -18.15F, -14.97F, 2.4F, 1.1F, 0.08F, NSWD)
            .texOffs(192, 177).addBox(5.9F, -18.05F, -15.5F, 3.0F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(244, 174).addBox(6.1F, -18.15F, 14.93F, 2.4F, 1.1F, 0.08F, CubeDeformation.NONE)
            .texOffs(199, 177).addBox(5.9F, -18.05F, 15.05F, 3.0F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(228, 164).addBox(-5.6F, -35.8F, -10.2F, 13.2F, 1.2F, 0.8F, CubeDeformation.NONE)
            .texOffs(0, 165).addBox(-5.6F, -35.8F, 9.4F, 13.2F, 1.2F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(115, 174).addBox(-1.032F, -0.35F, -0.55F, 2.064F, 0.7F, 1.1F, NSEDU), PartPose.offsetAndRotation(15.0F, -22.45F, -11.35F, 3.1295F, 0.0485F, 2.8966F));
        trim_detail.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(122, 174).addBox(-1.032F, -0.35F, -0.55F, 2.064F, 0.7F, 1.1F, NSEDU), PartPose.offsetAndRotation(-15.0F, -22.45F, -11.35F, 0.0121F, 0.0485F, 0.245F));
        trim_detail.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(249, 174).addBox(-0.9098F, -2.8F, -0.28F, 1.8196F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(7.0F, -20.2F, -10.4F, 0.2675F, -0.3489F, 0.8951F));
        trim_detail.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(249, 174).addBox(-0.9098F, -2.8F, -0.28F, 1.8196F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(7.0F, -20.2F, -10.4F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(249, 174).addBox(-0.9098F, -2.8F, -0.28F, 1.8196F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(7.0F, -20.2F, -10.4F, -0.2675F, -0.3489F, 2.2465F));
        trim_detail.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(249, 174).addBox(-0.9098F, -2.8F, -0.28F, 1.8196F, 0.45F, 0.56F, SU), PartPose.offsetAndRotation(7.0F, -20.2F, -10.4F, -0.4174F, -0.131F, 2.8552F));
        trim_detail.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(249, 174).addBox(-0.9098F, -2.8F, -0.28F, 1.8196F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(7.0F, -20.2F, -10.4F, -0.4174F, 0.131F, -2.8552F));
        trim_detail.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(249, 174).addBox(-0.9098F, -2.8F, -0.28F, 1.8196F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(7.0F, -20.2F, -10.4F, -0.2675F, 0.3489F, -2.2465F));
        trim_detail.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(249, 174).addBox(-0.9098F, -2.8F, -0.28F, 1.8196F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(7.0F, -20.2F, -10.4F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(249, 174).addBox(-0.9098F, -2.8F, -0.28F, 1.8196F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(7.0F, -20.2F, -10.4F, 0.2675F, 0.3489F, -0.8951F));
        trim_detail.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(81, 158).addBox(6.65F, -22.7F, -10.52F, 0.7F, 2.1F, 0.24F, SWE), PartPose.offsetAndRotation(-13.2F, -30.9394F, -3.9327F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(81, 158).addBox(6.65F, -22.7F, -10.52F, 0.7F, 2.1F, 0.24F, SWE), PartPose.offsetAndRotation(27.2F, -18.2511F, 1.9839F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(81, 158).addBox(6.65F, -22.7F, -10.52F, 0.7F, 2.1F, 0.24F, SWE), PartPose.offsetAndRotation(14.0F, -42.9026F, -9.5113F, -0.4363F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(71, 174).addBox(-14.4F, -20.7F, -7.5F, 3.7F, 1.0F, 1.0F, SU), PartPose.offsetAndRotation(0.0F, -6.2878F, 7.5625F, 1.5708F, -1.1345F, -1.5708F));
        trim_detail.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(246, 177).addBox(7.4F, -20.35F, -12.0F, 2.0F, 0.25F, 0.3F, SE)
            .texOffs(251, 177).addBox(4.6F, -20.35F, -12.0F, 2.0F, 0.25F, 0.3F, S), PartPose.offsetAndRotation(0.0F, -6.2878F, 7.5625F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(45, 176).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(8.6F, -10.0F, -12.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(48, 176).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(7.0F, -10.0F, -12.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(51, 176).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(5.4F, -10.0F, -12.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(83, 158).addBox(-0.2F, -0.8F, -0.2F, 0.4F, 1.6F, 0.4F, SWE), PartPose.offsetAndRotation(0.0F, -12.8F, -5.6F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(0, 175).addBox(-0.55F, -0.5F, -0.5F, 1.1F, 1.0F, 1.0F, NSWED), PartPose.offsetAndRotation(0.0F, -13.9F, -5.7F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(128, 172).addBox(4.5F, -23.2F, -4.5F, 5.0F, 0.7F, 1.1F, NSWED)
            .texOffs(254, 168).addBox(7.9F, -24.5F, -4.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(254, 170).addBox(5.7F, -24.5F, -4.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(251, 62).addBox(10.2F, -23.0F, -3.3F, 0.8F, 9.0F, 0.15F, CubeDeformation.NONE)
            .texOffs(141, 172).addBox(-9.5F, -23.2F, -4.5F, 5.0F, 0.7F, 1.1F, NSWED)
            .texOffs(254, 172).addBox(-6.1F, -24.5F, -4.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(254, 174).addBox(-8.3F, -24.5F, -4.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(253, 62).addBox(-11.0F, -23.0F, -3.3F, 0.8F, 9.0F, 0.15F, NSWED), PartPose.offsetAndRotation(0.0F, 0.6241F, -2.462F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(99, 174).addBox(-2.0F, -0.65F, -0.2F, 4.0F, 1.3F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -31.8F, -8.2F, 0.1396F, 0.0F, 0.0F));
        PartDefinition axle_front = trim.addOrReplaceChild("axle_front", CubeListBuilder.create()
            .texOffs(183, 121).addBox(-1.6F, -8.5F, -23.5F, 3.2F, 3.0F, 3.0F, NSWEU)
            .texOffs(108, 174).addBox(7.7F, -8.0F, -22.8F, 1.6F, 0.4F, 1.6F, NSWEU)
            .texOffs(108, 174).addBox(-9.3F, -8.0F, -22.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_front.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(108, 174).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.5F, -8.7F, -22.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(108, 174).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.5F, -9.6F, -22.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(108, 174).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.5F, -10.5F, -22.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(108, 174).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -8.7F, -22.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(108, 174).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -9.6F, -22.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(108, 174).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -10.5F, -22.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(48, 149).addBox(-10.0F, -7.6F, -22.6F, 20.0F, 1.2F, 1.2F, NSU), PartPose.ZERO);
        PartDefinition axle_rear = trim.addOrReplaceChild("axle_rear", CubeListBuilder.create()
            .texOffs(196, 121).addBox(-1.6F, -8.5F, 19.5F, 3.2F, 3.0F, 3.0F, NSWEU)
            .texOffs(108, 174).addBox(7.7F, -8.0F, 20.2F, 1.6F, 0.4F, 1.6F, NSWEU)
            .texOffs(108, 174).addBox(-9.3F, -8.0F, 20.2F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_rear.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(108, 174).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.5F, -8.7F, 21.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(108, 174).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.5F, -9.6F, 21.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(108, 174).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.5F, -10.5F, 21.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(108, 174).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -8.7F, 21.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(108, 174).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -9.6F, 21.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(108, 174).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -10.5F, 21.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(91, 149).addBox(-10.0F, -7.6F, 20.4F, 20.0F, 1.2F, 1.2F, NSU), PartPose.ZERO);
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(254, 166).addBox(1.6539F, -1.5976F, 0.7256F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(254, 166).addBox(1.6539F, 0.262F, 1.3298F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(254, 166).addBox(1.6539F, 1.4112F, -0.252F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(254, 166).addBox(1.6539F, 0.262F, -1.8338F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(254, 166).addBox(1.6539F, -1.5976F, -1.2296F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offset(13.2F, 17.0F, -22.0F));
        wheel_fl.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(132, 31).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.4F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(160, 31).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.4F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(138, 82).addBox(-4.75F, -4.75F, 0.0F, 9.5F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(1.7039F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(157, 82).addBox(-4.75F, -4.75F, 0.0F, 9.5F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(1.3539F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(114, 92).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(0.6039F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(5, 158).addBox(-22.924F, -7.924F, -15.1839F, 1.848F, 1.848F, 0.48F, NWEDU), PartPose.offsetAndRotation(-13.2F, 7.0F, 22.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(252, 157).addBox(-0.38F, -0.6468F, -0.6468F, 0.4F, 1.2936F, 1.2936F, NSEDU), PartPose.offsetAndRotation(1.9839F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-13.2F, 17.0F, -22.0F));
        wheel_fr.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_fr.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_fr.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_fr.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_fr.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_fr.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_fr.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_fr.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_fr.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_fr.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_fr.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_fr.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_fr.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_fr.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_fr.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_fr.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_fr.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(132, 31).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.4F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(160, 31).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.4F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(138, 82).addBox(-4.75F, -4.75F, 0.0F, 9.5F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(-1.7039F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(157, 82).addBox(-4.75F, -4.75F, 0.0F, 9.5F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(-1.3539F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(114, 92).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-0.6039F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(5, 158).addBox(-0.924F, -0.924F, -1.9839F, 1.848F, 1.848F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(252, 157).addBox(-0.38F, -0.6468F, -0.6468F, 0.4F, 1.2936F, 1.2936F, NSEDU), PartPose.offsetAndRotation(-1.9839F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(254, 166).addBox(1.6539F, -1.5976F, 0.7256F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(254, 166).addBox(1.6539F, 0.262F, 1.3298F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(254, 166).addBox(1.6539F, 1.4112F, -0.252F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(254, 166).addBox(1.6539F, 0.262F, -1.8338F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(254, 166).addBox(1.6539F, -1.5976F, -1.2296F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(254, 166).addBox(1.6539F, -1.5976F, 0.7256F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(254, 166).addBox(1.6539F, 0.262F, 1.3298F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(254, 166).addBox(1.6539F, 1.4112F, -0.252F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(254, 166).addBox(1.6539F, 0.262F, -1.8338F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(254, 166).addBox(1.6539F, -1.5976F, -1.2296F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offset(13.2F, 17.0F, 21.0F));
        wheel_rl.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(132, 31).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.4F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(160, 31).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.4F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.929F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(1.572F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(138, 82).addBox(-4.75F, -4.75F, 0.0F, 9.5F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(1.7039F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(157, 82).addBox(-4.75F, -4.75F, 0.0F, 9.5F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(1.3539F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(114, 92).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(0.6039F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(5, 158).addBox(20.076F, -7.924F, -15.1839F, 1.848F, 1.848F, 0.48F, NWEDU), PartPose.offsetAndRotation(-13.2F, 7.0F, -21.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(252, 157).addBox(-0.38F, -0.6468F, -0.6468F, 0.4F, 1.2936F, 1.2936F, NSEDU), PartPose.offsetAndRotation(1.9839F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-13.2F, 17.0F, 21.0F));
        wheel_rr.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(209, 121).addBox(-1.1087F, -2.1F, -7.0F, 2.2174F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(132, 31).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.4F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(160, 31).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.4F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-0.9289F, -0.948F, -4.67F, 1.8578F, 1.8961F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.572F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(138, 82).addBox(-4.75F, -4.75F, 0.0F, 9.5F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(-1.7039F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(157, 82).addBox(-4.75F, -4.75F, 0.0F, 9.5F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(-1.3539F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(114, 92).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-0.6039F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(5, 158).addBox(-0.924F, -0.924F, -1.9839F, 1.848F, 1.848F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(252, 157).addBox(-0.38F, -0.6468F, -0.6468F, 0.4F, 1.2936F, 1.2936F, NSEDU), PartPose.offsetAndRotation(-1.9839F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(254, 166).addBox(1.6539F, -1.5976F, 0.7256F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(254, 166).addBox(1.6539F, 0.262F, 1.3298F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(254, 166).addBox(1.6539F, 1.4112F, -0.252F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(254, 166).addBox(1.6539F, 0.262F, -1.8338F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(254, 166).addBox(1.6539F, -1.5976F, -1.2296F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(157, 145).addBox(-13.8F, -16.8F, 33.4F, 1.6F, 2.4F, 0.75F, CubeDeformation.NONE)
            .texOffs(162, 145).addBox(12.2F, -16.8F, 33.4F, 1.6F, 2.4F, 0.75F, SWEDU)
            .texOffs(15, 158).addBox(-13.8F, -14.2F, 33.4F, 1.6F, 1.6F, 0.75F, CubeDeformation.NONE)
            .texOffs(20, 158).addBox(12.2F, -14.2F, 33.4F, 1.6F, 1.6F, 0.75F, SWEDU)
            .texOffs(26, 152).addBox(4.4F, -22.9F, -11.25F, 5.2F, 2.4F, 0.4F, SWE)
            .texOffs(92, 145).addBox(-2.3F, -22.5F, -11.6F, 4.6F, 2.9F, 0.5F, NSWED), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(199, 174).addBox(-1.2318F, -0.8556F, 0.0F, 2.4631F, 1.7167F, 0.0F, N), PartPose.offsetAndRotation(14.3715F, -16.0633F, -33.0149F, -0.9588F, -0.0021F, 1.5221F));
        lights.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(209, 174).addBox(-1.2313F, -0.8556F, 0.0F, 2.4631F, 1.7167F, 0.0F, N), PartPose.offsetAndRotation(-14.3715F, -16.0633F, -33.0149F, -0.9588F, 0.0021F, -1.5221F));
        lights.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(56, 132).addBox(-3.8F, -2.1F, -0.2F, 7.6F, 4.2F, 0.4F, NSWED), PartPose.offsetAndRotation(0.0F, -22.7F, -10.6F, 0.1047F, 0.0F, 0.0F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(28, 165).addBox(0.0F, -17.2F, -34.75F, 12.6F, 0.7F, 0.45F, NEDU)
            .texOffs(55, 166).addBox(-12.6F, -17.2F, -34.75F, 12.6F, 0.7F, 0.45F, NWDU)
            .texOffs(51, 174).addBox(8.6F, -16.2F, -34.72F, 4.1F, 1.3F, 0.42F, NWEDU)
            .texOffs(61, 174).addBox(-12.7F, -16.2F, -34.72F, 4.1F, 1.3F, 0.42F, NWEDU)
            .texOffs(58, 164).addBox(0.0F, -18.0F, 33.4F, 13.4F, 0.8F, 0.9F, SEDU)
            .texOffs(87, 164).addBox(-13.4F, -18.0F, 33.4F, 13.4F, 0.8F, 0.9F, SWDU)
            .texOffs(0, 177).addBox(0.0F, -17.75F, 33.8F, 13.2F, 0.3F, 0.6F, SE)
            .texOffs(54, 177).addBox(-13.2F, -17.75F, 33.8F, 13.2F, 0.3F, 0.6F, S)
            .texOffs(31, 176).addBox(18.2F, -22.7F, -12.05F, 0.7F, 0.6F, 1.1F, NWEDU)
            .texOffs(35, 176).addBox(-18.9F, -22.7F, -12.05F, 0.7F, 0.6F, 1.1F, NWDU), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(226, 177).addBox(-1.1456F, -0.2002F, 0.0F, 2.2912F, 0.4003F, 0.0F, N), PartPose.offsetAndRotation(14.8971F, -16.2659F, -32.0073F, -1.5343F, 0.0F, 1.5189F));
        lights_detail.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(236, 177).addBox(-1.1456F, -0.2002F, 0.0F, 2.2912F, 0.4003F, 0.0F, N), PartPose.offsetAndRotation(-14.8971F, -16.2659F, -32.0073F, -1.5343F, 0.0F, -1.5189F));
        lights_detail.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(23, 175).addBox(-0.9002F, -0.5008F, 0.0F, 1.8005F, 1.0015F, 0.0F, N), PartPose.offsetAndRotation(15.0032F, -17.6098F, 31.5016F, 3.087F, -1.562F, -3.1416F));
        lights_detail.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(27, 175).addBox(-0.9003F, -0.5008F, 0.0F, 1.8005F, 1.0015F, 0.0F, N), PartPose.offsetAndRotation(-15.0032F, -17.6098F, 31.5016F, 3.087F, 1.562F, 3.1416F));
        lights_detail.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(39, 176).addBox(-0.6669F, -0.5008F, 0.0F, 1.3333F, 1.0014F, 0.0F, N), PartPose.offsetAndRotation(14.8681F, -17.6091F, 33.0837F, 3.0902F, -1.3821F, -3.141F));
        lights_detail.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(42, 176).addBox(-0.6664F, -0.5008F, 0.0F, 1.3333F, 1.0014F, 0.0F, N), PartPose.offsetAndRotation(-14.8681F, -17.6091F, 33.0837F, 3.0902F, 1.3821F, 3.141F));
    }

    private static void signalL(PartDefinition root) {
        PartDefinition signal_l = root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(151, 145).addBox(12.07F, -16.93F, 33.27F, 1.86F, 2.66F, 1.01F, CubeDeformation.NONE)
            .texOffs(30, 158).addBox(18.07F, -22.83F, -12.18F, 0.96F, 0.86F, 1.36F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        signal_l.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(204, 174).addBox(-1.2317F, -0.8555F, 0.0F, 2.4631F, 1.7167F, 0.0F, N), PartPose.offsetAndRotation(14.4532F, -16.0672F, -33.0724F, -0.9588F, -0.0021F, 1.5221F));
        signal_l.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(231, 177).addBox(-1.1456F, -0.2001F, 0.0F, 2.2912F, 0.4003F, 0.0F, N), PartPose.offsetAndRotation(14.9969F, -16.2711F, -32.0109F, -1.5343F, 0.0F, 1.5189F));
    }

    private static void signalR(PartDefinition root) {
        PartDefinition signal_r = root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(145, 145).addBox(-13.93F, -16.93F, 33.27F, 1.86F, 2.66F, 1.01F, CubeDeformation.NONE)
            .texOffs(35, 158).addBox(-19.03F, -22.83F, -12.18F, 0.96F, 0.86F, 1.36F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        signal_r.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(214, 174).addBox(-1.2314F, -0.8555F, 0.0F, 2.4631F, 1.7167F, 0.0F, N), PartPose.offsetAndRotation(-14.4532F, -16.0672F, -33.0724F, -0.9588F, 0.0021F, -1.5221F));
        signal_r.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(241, 177).addBox(-1.1456F, -0.2001F, 0.0F, 2.2912F, 0.4003F, 0.0F, N), PartPose.offsetAndRotation(-14.9969F, -16.2711F, -32.0109F, -1.5343F, 0.0F, -1.5189F));
    }
}
