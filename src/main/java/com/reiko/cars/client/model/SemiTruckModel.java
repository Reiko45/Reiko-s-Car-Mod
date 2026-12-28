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
 * Semi Truck: the same model as {@code blockbench/semi_truck.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/semi_truck.png}, by {@code tools/models/build.py semi_truck}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class SemiTruckModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> EDU = EnumSet.of(Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> ND = EnumSet.of(Direction.NORTH, Direction.DOWN);
    private static final Set<Direction> NDU = EnumSet.of(Direction.NORTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NE = EnumSet.of(Direction.NORTH, Direction.EAST);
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
    private static final Set<Direction> NU = EnumSet.of(Direction.NORTH, Direction.UP);
    private static final Set<Direction> NW = EnumSet.of(Direction.NORTH, Direction.WEST);
    private static final Set<Direction> NWD = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN);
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
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SEU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.UP);
    private static final Set<Direction> SU = EnumSet.of(Direction.SOUTH, Direction.UP);
    private static final Set<Direction> SW = EnumSet.of(Direction.SOUTH, Direction.WEST);
    private static final Set<Direction> SWD = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> SWDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWE = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> SWED = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> SWU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> WDU = EnumSet.of(Direction.WEST, Direction.DOWN, Direction.UP);

    private SemiTruckModel() {
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        body(root);
        trim(root);
        trim2(root);
        trim3(root);
        trim4(root);
        trim5(root);
        lights(root);
        signalL(root);
        signalR(root);
        wheelFl(root);
        wheelFr(root);
        wheelRl(root);
        wheelRr(root);
        wheelRl2(root);
        wheelRr2(root);
        return LayerDefinition.create(mesh, 512, 256);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(102, 184).addBox(-16.0F, -13.6F, -45.8F, 32.0F, 2.2F, 0.0F, N)
            .texOffs(411, 73).addBox(-13.2F, -28.4F, -45.8F, 26.4F, 8.4F, 0.0F, N)
            .texOffs(162, 193).addBox(-17.0F, -15.4F, -22.2F, 34.0F, 2.0F, 0.0F, N)
            .texOffs(40, 71).addBox(-17.0F, -25.0F, -22.2F, 34.0F, 9.6F, 0.0F, N)
            .texOffs(108, 101).addBox(-17.0F, -32.0F, -22.2F, 34.0F, 7.0F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(392, 187).addBox(-1.7955F, -1.1118F, 0.0F, 3.591F, 2.2236F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -11.9F, -44.7F, -0.2333F, 0.7938F, -0.588F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(400, 187).addBox(-1.7955F, -1.1118F, 0.0F, 3.591F, 2.2236F, 0.0F, N), PartPose.offsetAndRotation(16.6F, -11.9F, -44.7F, -0.2333F, -0.7938F, 0.588F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(300, 187).addBox(-3.05F, -1.4213F, 0.0F, 6.4F, 2.8425F, 0.0F, N), PartPose.offsetAndRotation(-16.9F, -15.45F, -44.7F, -0.8851F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(313, 187).addBox(-3.05F, -1.4213F, 0.0F, 6.4F, 2.8425F, 0.0F, N), PartPose.offsetAndRotation(16.9F, -15.45F, -44.7F, 0.8851F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(408, 187).addBox(-1.7893F, -1.2761F, 0.0F, 3.5785F, 2.5523F, 0.0F, N), PartPose.offsetAndRotation(-16.1F, -18.9F, -44.7F, 0.0725F, 0.7127F, 0.7854F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(416, 187).addBox(-1.7893F, -1.2761F, 0.0F, 3.5785F, 2.5523F, 0.0F, N), PartPose.offsetAndRotation(16.1F, -18.9F, -44.7F, 0.0725F, -0.7127F, -0.7854F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(456, 187).addBox(-1.9455F, -1.7214F, 0.0F, 3.482F, 2.8067F, 0.0F, N), PartPose.offsetAndRotation(-14.3F, -20.4F, -44.7F, -0.2512F, 0.7882F, 0.7599F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(463, 187).addBox(-1.5366F, -1.7214F, 0.0F, 3.482F, 2.8067F, 0.0F, N), PartPose.offsetAndRotation(14.3F, -20.4F, -44.7F, -0.2512F, -0.7882F, -0.7599F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(22, 187).addBox(-4.8565F, -1.1188F, 0.0F, 9.2156F, 2.2305F, 0.0F, N), PartPose.offsetAndRotation(-12.9F, -24.85F, -44.7F, -1.4219F, -0.0009F, -1.47F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(41, 187).addBox(-4.3591F, -1.1188F, 0.0F, 9.2156F, 2.2305F, 0.0F, N), PartPose.offsetAndRotation(12.9F, -24.85F, -44.7F, -1.4219F, 0.0009F, 1.47F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(424, 187).addBox(-1.8962F, -1.1465F, 0.0F, 3.7924F, 2.293F, 0.0F, N), PartPose.offsetAndRotation(-11.5F, -30.1F, -44.7F, -1.2851F, 0.0F, -0.9151F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(432, 187).addBox(-1.8962F, -1.1465F, 0.0F, 3.7924F, 2.293F, 0.0F, N), PartPose.offsetAndRotation(11.5F, -30.1F, -44.7F, -1.2851F, 0.0F, 0.9151F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(479, 184).addBox(-5.3348F, -1.1714F, 0.0F, 10.6301F, 2.3453F, 0.0F, N), PartPose.offsetAndRotation(-5.25F, -31.8F, -44.7F, -1.2199F, 0.0002F, -0.076F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(0, 187).addBox(-5.2953F, -1.1714F, 0.0F, 10.6301F, 2.3453F, 0.0F, N), PartPose.offsetAndRotation(5.25F, -31.8F, -44.7F, -1.2199F, -0.0002F, 0.076F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(501, 184).addBox(-2.3716F, -1.1393F, 0.0F, 4.7432F, 2.2786F, 0.0F, N), PartPose.offsetAndRotation(-17.85F, -11.3F, -41.3F, 0.2634F, 1.4198F, 0.0F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(362, 187).addBox(-2.3716F, -1.1393F, 0.0F, 4.7432F, 2.2786F, 0.0F, N), PartPose.offsetAndRotation(17.85F, -11.3F, -41.3F, 0.2634F, -1.4198F, 0.0F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(147, 151).addBox(-3.4F, -2.3265F, 0.0F, 7.2F, 4.653F, 0.0F, N), PartPose.offsetAndRotation(-18.15F, -15.8F, -41.3F, -1.4198F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(162, 151).addBox(-3.4F, -2.3265F, 0.0F, 7.2F, 4.653F, 0.0F, N), PartPose.offsetAndRotation(18.15F, -15.8F, -41.3F, 1.4198F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(372, 187).addBox(-2.4114F, -1.2796F, 0.0F, 4.8229F, 2.5592F, 0.0F, N), PartPose.offsetAndRotation(-17.35F, -20.2F, -41.3F, 0.1728F, 1.3437F, 0.852F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(382, 187).addBox(-2.4114F, -1.2796F, 0.0F, 4.8229F, 2.5592F, 0.0F, N), PartPose.offsetAndRotation(17.35F, -20.2F, -41.3F, 0.1728F, -1.3437F, -0.852F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(76, 168).addBox(-2.5017F, -1.8339F, 0.0F, 4.9676F, 3.4326F, 0.0F, N), PartPose.offsetAndRotation(-15.025F, -21.7F, -41.3F, -0.423F, 1.3586F, 0.8224F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(86, 168).addBox(-2.4659F, -1.8339F, 0.0F, 4.9676F, 3.4326F, 0.0F, N), PartPose.offsetAndRotation(15.025F, -21.7F, -41.3F, -0.423F, -1.3586F, -0.8224F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(115, 151).addBox(-4.0091F, -2.305F, 0.0F, 7.8193F, 4.6088F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -25.8F, -41.3F, -1.5132F, -0.0002F, -1.4601F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(131, 151).addBox(-3.8103F, -2.305F, 0.0F, 7.8193F, 4.6088F, 0.0F, N), PartPose.offsetAndRotation(13.1F, -25.8F, -41.3F, -1.5132F, 0.0002F, 1.4601F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(96, 168).addBox(-2.3801F, -1.6387F, 0.0F, 4.7602F, 3.2773F, 0.0F, N), PartPose.offsetAndRotation(-11.7F, -30.7F, -41.3F, 0.4496F, 1.4739F, 1.1071F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(106, 168).addBox(-2.3801F, -1.6387F, 0.0F, 4.7602F, 3.2773F, 0.0F, N), PartPose.offsetAndRotation(11.7F, -30.7F, -41.3F, 0.4496F, -1.4739F, -1.1071F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(29, 151).addBox(-5.4499F, -2.309F, 0.0F, 10.8296F, 4.6186F, 0.0F, N), PartPose.offsetAndRotation(-5.35F, -32.4F, -41.3F, -1.4827F, 0.0001F, -0.0746F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(51, 151).addBox(-5.3797F, -2.309F, 0.0F, 10.8296F, 4.6186F, 0.0F, N), PartPose.offsetAndRotation(5.35F, -32.4F, -41.3F, -1.4827F, -0.0001F, 0.0746F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(361, 100).addBox(-4.3823F, -3.6727F, 0.0F, 8.7593F, 7.4953F, 0.0F, N), PartPose.offsetAndRotation(-18.5F, -16.075F, -34.75F, 1.5708F, 1.5355F, 1.5708F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(379, 100).addBox(-4.377F, -3.6727F, 0.0F, 8.7593F, 7.4953F, 0.0F, N), PartPose.offsetAndRotation(18.5F, -16.075F, -34.75F, 1.5708F, -1.5355F, -1.5708F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(98, 187).addBox(-4.2879F, -1.2801F, 0.0F, 8.5758F, 2.5603F, 0.0F, N), PartPose.offsetAndRotation(-17.7F, -20.75F, -34.75F, 0.8958F, 1.5355F, 1.5708F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(116, 187).addBox(-4.2879F, -1.2801F, 0.0F, 8.5758F, 2.5603F, 0.0F, N), PartPose.offsetAndRotation(17.7F, -20.75F, -34.75F, 0.8958F, -1.5355F, -1.5708F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(493, 163).addBox(-4.3035F, -1.6277F, 0.0F, 8.6159F, 3.4456F, 0.0F, N), PartPose.offsetAndRotation(-15.35F, -22.25F, -34.75F, -0.693F, 1.5178F, 0.565F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(119, 164).addBox(-4.3124F, -1.6277F, 0.0F, 8.6159F, 3.4456F, 0.0F, N), PartPose.offsetAndRotation(15.35F, -22.25F, -34.75F, -0.693F, -1.5178F, -0.565F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(397, 100).addBox(-4.4061F, -3.5446F, 0.0F, 8.8099F, 7.1388F, 0.0F, N), PartPose.offsetAndRotation(-13.4F, -26.275F, -34.75F, 0.6776F, 1.5049F, 0.7916F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(415, 100).addBox(-4.4038F, -3.5446F, 0.0F, 8.8099F, 7.1388F, 0.0F, N), PartPose.offsetAndRotation(13.4F, -26.275F, -34.75F, 0.6776F, -1.5049F, -0.7916F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(137, 164).addBox(-4.2735F, -1.6401F, 0.0F, 8.547F, 3.2801F, 0.0F, N), PartPose.offsetAndRotation(-12.0F, -31.1F, -34.75F, 0.1294F, 1.5043F, 0.7854F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(155, 164).addBox(-4.2735F, -1.6401F, 0.0F, 8.547F, 3.2801F, 0.0F, N), PartPose.offsetAndRotation(12.0F, -31.1F, -34.75F, 0.1294F, -1.5043F, -0.7854F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(85, 81).addBox(-5.6998F, -4.255F, 0.0F, 11.2285F, 8.5107F, 0.0F, N), PartPose.offsetAndRotation(-5.5F, -32.8F, -34.75F, -1.5222F, 0.0001F, -0.0726F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(411, 82).addBox(-5.5288F, -4.255F, 0.0F, 11.2285F, 8.5107F, 0.0F, N), PartPose.offsetAndRotation(5.5F, -32.8F, -34.75F, -1.5222F, -0.0001F, 0.0726F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(204, 187).addBox(-4.25F, -1.1402F, 0.0F, 8.5F, 2.2804F, 0.0F, N), PartPose.offsetAndRotation(-18.2F, -11.3F, -26.25F, 0.2663F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(221, 187).addBox(-4.25F, -1.1402F, 0.0F, 8.5F, 2.2804F, 0.0F, N), PartPose.offsetAndRotation(18.2F, -11.3F, -26.25F, 0.2663F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(433, 100).addBox(-4.3876F, -3.8226F, 0.0F, 8.7698F, 7.7951F, 0.0F, N), PartPose.offsetAndRotation(-18.5F, -16.225F, -26.25F, 1.5708F, 1.5355F, 1.5708F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(451, 100).addBox(-4.3823F, -3.8226F, 0.0F, 8.7698F, 7.7951F, 0.0F, N), PartPose.offsetAndRotation(18.5F, -16.225F, -26.25F, 1.5708F, -1.5355F, -1.5708F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(134, 187).addBox(-4.2879F, -1.2801F, 0.0F, 8.5758F, 2.5603F, 0.0F, N), PartPose.offsetAndRotation(-17.7F, -21.05F, -26.25F, 0.8958F, 1.5355F, 1.5708F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(152, 187).addBox(-4.2879F, -1.2801F, 0.0F, 8.5758F, 2.5603F, 0.0F, N), PartPose.offsetAndRotation(17.7F, -21.05F, -26.25F, 0.8958F, -1.5355F, -1.5708F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(173, 164).addBox(-4.2942F, -1.4389F, 0.0F, 8.5972F, 3.0651F, 0.0F, N), PartPose.offsetAndRotation(-15.55F, -22.55F, -26.25F, -0.6568F, 1.5187F, 0.5586F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(191, 164).addBox(-4.303F, -1.4389F, 0.0F, 8.5972F, 3.0651F, 0.0F, N), PartPose.offsetAndRotation(15.55F, -22.55F, -26.25F, -0.6568F, -1.5187F, -0.5586F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(469, 100).addBox(-4.4085F, -3.5942F, 0.0F, 8.8146F, 7.2381F, 0.0F, N), PartPose.offsetAndRotation(-13.8F, -26.625F, -26.25F, 0.6791F, 1.5049F, 0.7916F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(487, 100).addBox(-4.4061F, -3.5942F, 0.0F, 8.8146F, 7.2381F, 0.0F, N), PartPose.offsetAndRotation(13.8F, -26.625F, -26.25F, 0.6791F, -1.5049F, -0.7916F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(209, 164).addBox(-4.2735F, -1.6401F, 0.0F, 8.547F, 3.2801F, 0.0F, N), PartPose.offsetAndRotation(-12.4F, -31.5F, -26.25F, 0.1294F, 1.5043F, 0.7854F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(227, 164).addBox(-4.2735F, -1.6401F, 0.0F, 8.547F, 3.2801F, 0.0F, N), PartPose.offsetAndRotation(12.4F, -31.5F, -26.25F, 0.1294F, -1.5043F, -0.7854F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(464, 73).addBox(-5.8998F, -4.255F, 0.0F, 11.6275F, 8.5107F, 0.0F, N), PartPose.offsetAndRotation(-5.7F, -33.2F, -26.25F, -1.5222F, 0.0001F, -0.0701F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(108, 74).addBox(-5.7278F, -4.255F, 0.0F, 11.6275F, 8.5107F, 0.0F, N), PartPose.offsetAndRotation(5.7F, -33.2F, -26.25F, -1.5222F, -0.0001F, 0.0701F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(440, 187).addBox(-1.9552F, -1.1257F, 0.0F, 3.9104F, 2.2514F, 0.0F, N), PartPose.offsetAndRotation(17.7F, -11.1F, -20.2F, -2.9276F, -1.2743F, -3.1416F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(281, 164).addBox(-5.2F, -1.8822F, 0.0F, 8.2F, 3.7643F, 0.0F, N), PartPose.offsetAndRotation(17.95F, -15.2F, -20.2F, -1.8673F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(272, 187).addBox(-3.4367F, -1.0389F, 0.0F, 6.8733F, 2.0779F, 0.0F, N), PartPose.offsetAndRotation(17.2F, -19.1F, -20.2F, -2.7151F, -0.6709F, 1.8158F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(448, 187).addBox(-1.9552F, -1.1257F, 0.0F, 3.9104F, 2.2514F, 0.0F, N), PartPose.offsetAndRotation(-17.7F, -11.1F, -20.2F, -2.9276F, 1.2743F, 3.1416F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(298, 164).addBox(-5.2F, -1.8822F, 0.0F, 8.2F, 3.7643F, 0.0F, N), PartPose.offsetAndRotation(-17.95F, -15.2F, -20.2F, 1.8673F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(286, 187).addBox(-3.4367F, -1.0389F, 0.0F, 6.8733F, 2.0779F, 0.0F, N), PartPose.offsetAndRotation(-17.2F, -19.1F, -20.2F, -2.7151F, 0.6709F, -1.8158F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(279, 184).addBox(-6.2333F, -1.044F, 0.0F, 12.4667F, 2.0881F, 0.0F, N), PartPose.offsetAndRotation(-16.7F, -14.4F, -15.9667F, 0.2915F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(304, 184).addBox(-6.2333F, -1.044F, 0.0F, 12.4667F, 2.0881F, 0.0F, N), PartPose.offsetAndRotation(16.7F, -14.4F, -15.9667F, 0.2915F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(135, 63).addBox(-6.2333F, -4.8F, 0.0F, 12.4667F, 9.6F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -20.2F, -15.9667F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(0, 73).addBox(-6.2333F, -4.8F, 0.0F, 12.4667F, 9.6F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -20.2F, -15.9667F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(323, 92).addBox(-6.2333F, -3.5004F, 0.0F, 12.4667F, 7.0007F, 0.0F, N), PartPose.offsetAndRotation(-16.95F, -28.5F, -15.9667F, -0.0143F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(348, 92).addBox(-6.2333F, -3.5004F, 0.0F, 12.4667F, 7.0007F, 0.0F, N), PartPose.offsetAndRotation(16.95F, -28.5F, -15.9667F, -0.0143F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(329, 184).addBox(-6.2333F, -1.044F, 0.0F, 12.4667F, 2.0881F, 0.0F, N), PartPose.offsetAndRotation(-16.7F, -14.4F, -3.5F, 0.2915F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(354, 184).addBox(-6.2333F, -1.044F, 0.0F, 12.4667F, 2.0881F, 0.0F, N), PartPose.offsetAndRotation(16.7F, -14.4F, -3.5F, 0.2915F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(135, 73).addBox(-6.2333F, -4.8F, 0.0F, 12.4667F, 9.6F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -20.2F, -3.5F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(160, 73).addBox(-6.2333F, -4.8F, 0.0F, 12.4667F, 9.6F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -20.2F, -3.5F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(373, 92).addBox(-6.2333F, -3.5004F, 0.0F, 12.4667F, 7.0007F, 0.0F, N), PartPose.offsetAndRotation(-16.95F, -28.5F, -3.5F, -0.0143F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(35, 99).addBox(-6.2333F, -3.5004F, 0.0F, 12.4667F, 7.0007F, 0.0F, N), PartPose.offsetAndRotation(16.95F, -28.5F, -3.5F, -0.0143F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(379, 184).addBox(-6.2333F, -1.044F, 0.0F, 12.4667F, 2.0881F, 0.0F, N), PartPose.offsetAndRotation(-16.7F, -14.4F, 8.9667F, 0.2915F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(404, 184).addBox(-6.2333F, -1.044F, 0.0F, 12.4667F, 2.0881F, 0.0F, N), PartPose.offsetAndRotation(16.7F, -14.4F, 8.9667F, 0.2915F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(185, 73).addBox(-6.2333F, -4.8F, 0.0F, 12.4667F, 9.6F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -20.2F, 8.9667F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(210, 73).addBox(-6.2333F, -4.8F, 0.0F, 12.4667F, 9.6F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -20.2F, 8.9667F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(60, 99).addBox(-6.2333F, -3.5004F, 0.0F, 12.4667F, 7.0007F, 0.0F, N), PartPose.offsetAndRotation(-16.95F, -28.5F, 8.9667F, -0.0143F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(269, 100).addBox(-6.2333F, -3.5004F, 0.0F, 12.4667F, 7.0007F, 0.0F, N), PartPose.offsetAndRotation(16.95F, -28.5F, 8.9667F, -0.0143F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(10, 49).addBox(-6.2854F, -5.5333F, 0.0F, 15.2132F, 12.5333F, 0.0F, N), PartPose.offsetAndRotation(16.38F, -38.48F, -16.8667F, 1.5708F, 0.0F, -1.6124F));
        body.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(203, 49).addBox(-6.2854F, -7.0F, 0.0F, 15.2132F, 12.5333F, 0.0F, N), PartPose.offsetAndRotation(-16.38F, -38.48F, -16.8667F, -1.5708F, 0.0F, -1.5292F));
        body.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(234, 49).addBox(-7.6066F, -6.2667F, 0.0F, 15.2132F, 12.5333F, 0.0F, N), PartPose.offsetAndRotation(16.325F, -39.8F, -3.6F, 1.5708F, 0.0F, -1.6124F));
        body.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(265, 49).addBox(-7.6066F, -6.2667F, 0.0F, 15.2132F, 12.5333F, 0.0F, N), PartPose.offsetAndRotation(-16.325F, -39.8F, -3.6F, -1.5708F, 0.0F, -1.5292F));
        body.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(296, 49).addBox(-8.9277F, -5.1333F, 0.0F, 15.2132F, 12.5333F, 0.0F, N), PartPose.offsetAndRotation(16.38F, -38.48F, 10.0667F, -1.5708F, 0.0F, 1.5292F));
        body.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(327, 49).addBox(-8.9277F, -7.4F, 0.0F, 15.2132F, 12.5333F, 0.0F, N), PartPose.offsetAndRotation(-16.38F, -38.48F, 10.0667F, 1.5708F, 0.0F, 1.6124F));
        body.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(442, 195).addBox(-7.1028F, -0.7958F, 0.0F, 14.2056F, 1.5917F, 0.0F, N), PartPose.offsetAndRotation(15.8042F, -40.3F, 15.0F, -3.1416F, -0.0282F, 1.5708F));
        body.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(471, 195).addBox(-7.1028F, -0.7958F, 0.0F, 14.2056F, 1.5917F, 0.0F, N), PartPose.offsetAndRotation(-15.8042F, -40.3F, 15.0F, -3.1416F, -0.0282F, 1.5708F));
        body.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(136, 168).addBox(-1.944F, -1.5287F, 0.0F, 3.7996F, 3.1327F, 0.0F, N), PartPose.offsetAndRotation(-13.15F, -48.1F, -18.4F, 0.1613F, 1.3481F, 1.5387F));
        body.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(144, 168).addBox(-1.8557F, -1.5287F, 0.0F, 3.7996F, 3.1327F, 0.0F, N), PartPose.offsetAndRotation(13.15F, -48.1F, -18.4F, 0.1613F, -1.3481F, -1.5387F));
        body.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(25, 164).addBox(-5.8579F, -1.8975F, 0.0F, 11.7068F, 3.7956F, 0.0F, N), PartPose.offsetAndRotation(-5.825F, -48.6F, -18.4F, -1.2488F, 0.0F, -0.0343F));
        body.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(49, 164).addBox(-5.8489F, -1.8975F, 0.0F, 11.7068F, 3.7956F, 0.0F, N), PartPose.offsetAndRotation(5.825F, -48.6F, -18.4F, -1.2488F, 0.0F, 0.0343F));
        body.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(238, 187).addBox(-2.9201F, -0.765F, 0.0F, 8.0031F, 2.2949F, 0.0F, N), PartPose.offsetAndRotation(-15.3667F, -48.3F, -11.5333F, 1.5534F, 1.2521F, 1.9809F));
        body.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(255, 187).addBox(-5.083F, -0.765F, 0.0F, 8.0031F, 2.2949F, 0.0F, N), PartPose.offsetAndRotation(15.3667F, -48.3F, -11.5333F, 1.5534F, -1.2521F, -1.9809F));
        body.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(315, 164).addBox(-4.0204F, -1.5769F, 0.0F, 8.0407F, 3.1539F, 0.0F, N), PartPose.offsetAndRotation(-13.2F, -49.4F, -12.8F, 0.3137F, 1.3382F, 1.5708F));
        body.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(332, 164).addBox(-4.0204F, -1.5769F, 0.0F, 8.0407F, 3.1539F, 0.0F, N), PartPose.offsetAndRotation(13.2F, -49.4F, -12.8F, 0.3137F, -1.3382F, -1.5708F));
        body.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(294, 100).addBox(-5.8842F, -3.905F, 0.0F, 11.7683F, 7.81F, 0.0F, N), PartPose.offsetAndRotation(-5.85F, -50.1F, -12.8F, -1.3384F, 0.0F, -0.0342F));
        body.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(318, 100).addBox(-5.8842F, -3.905F, 0.0F, 11.7683F, 7.81F, 0.0F, N), PartPose.offsetAndRotation(5.85F, -50.1F, -12.8F, -1.3384F, 0.0F, 0.0342F));
        body.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(349, 164).addBox(-4.67F, -1.0059F, 0.0F, 8.2743F, 3.7852F, 0.0F, N), PartPose.offsetAndRotation(-15.9F, -48.55F, -5.5F, 1.4698F, 1.0364F, 1.656F));
        body.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(366, 164).addBox(-3.6043F, -1.0059F, 0.0F, 8.2743F, 3.7852F, 0.0F, N), PartPose.offsetAndRotation(15.9F, -48.55F, -5.5F, 1.4698F, -1.0364F, -1.656F));
        body.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(60, 187).addBox(-4.6476F, -1.0676F, 0.0F, 9.2952F, 2.1351F, 0.0F, N), PartPose.offsetAndRotation(-15.2F, -50.8F, -5.5F, 1.0834F, 1.0304F, 1.5708F));
        body.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(79, 187).addBox(-4.6476F, -1.0676F, 0.0F, 9.2952F, 2.1351F, 0.0F, N), PartPose.offsetAndRotation(15.2F, -50.8F, -5.5F, 1.0834F, -1.0304F, -1.5708F));
        body.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(245, 164).addBox(-4.3389F, -1.5601F, 0.0F, 8.6778F, 3.1201F, 0.0F, N), PartPose.offsetAndRotation(-13.2F, -52.4F, -5.5F, 0.2784F, 1.0304F, 1.5708F));
        body.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(263, 164).addBox(-4.3389F, -1.5601F, 0.0F, 8.6778F, 3.1201F, 0.0F, N), PartPose.offsetAndRotation(13.2F, -52.4F, -5.5F, 0.2784F, -1.0304F, -1.5708F));
        body.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(37, 81).addBox(-5.9252F, -4.081F, 0.0F, 11.8503F, 8.1621F, 0.0F, N), PartPose.offsetAndRotation(-5.85F, -53.1F, -5.5F, -1.0306F, 0.0F, -0.0342F));
        body.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(61, 81).addBox(-5.9252F, -4.081F, 0.0F, 11.8503F, 8.1621F, 0.0F, N), PartPose.offsetAndRotation(5.85F, -53.1F, -5.5F, -1.0306F, 0.0F, 0.0342F));
        body.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(41, 129).addBox(-2.608F, -2.5001F, 0.0F, 6.0136F, 5.0009F, 0.0F, N), PartPose.offsetAndRotation(-15.9F, -50.0F, 0.5F, -1.5585F, -0.0001F, -1.494F));
        body.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(54, 129).addBox(-3.4056F, -2.5001F, 0.0F, 6.0136F, 5.0009F, 0.0F, N), PartPose.offsetAndRotation(15.9F, -50.0F, 0.5F, -1.5585F, 0.0001F, 1.494F));
        body.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(326, 187).addBox(-2.9601F, -1.1609F, 0.0F, 5.9203F, 2.3217F, 0.0F, N), PartPose.offsetAndRotation(-15.2F, -53.7F, 0.5F, 1.1255F, 1.2611F, 1.5708F));
        body.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(338, 187).addBox(-2.9601F, -1.1609F, 0.0F, 5.9203F, 2.3217F, 0.0F, N), PartPose.offsetAndRotation(15.2F, -53.7F, 0.5F, 1.1255F, -1.2611F, -1.5708F));
        body.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(41, 168).addBox(-2.7773F, -1.5738F, 0.0F, 5.5545F, 3.1476F, 0.0F, N), PartPose.offsetAndRotation(-13.2F, -55.3F, 0.5F, 0.3074F, 1.2611F, 1.5708F));
        body.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(53, 168).addBox(-2.7773F, -1.5738F, 0.0F, 5.5545F, 3.1476F, 0.0F, N), PartPose.offsetAndRotation(13.2F, -55.3F, 0.5F, 0.3074F, -1.2611F, -1.5708F));
        body.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(444, 128).addBox(-5.8808F, -2.6247F, 0.0F, 11.7615F, 5.2495F, 0.0F, N), PartPose.offsetAndRotation(-5.85F, -56.0F, 0.5F, -1.2613F, 0.0F, -0.0342F));
        body.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(468, 128).addBox(-5.8808F, -2.6247F, 0.0F, 11.7615F, 5.2495F, 0.0F, N), PartPose.offsetAndRotation(5.85F, -56.0F, 0.5F, -1.2613F, 0.0F, 0.0342F));
        body.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(58, 122).addBox(-6.0517F, -3.0561F, 0.0F, 12.1017F, 6.212F, 0.0F, N), PartPose.offsetAndRotation(-15.9F, -50.45F, 9.0F, 1.538F, 1.5542F, 1.6035F));
        body.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(83, 122).addBox(-6.05F, -3.0561F, 0.0F, 12.1017F, 6.212F, 0.0F, N), PartPose.offsetAndRotation(15.9F, -50.45F, 9.0F, 1.538F, -1.5542F, -1.6035F));
        body.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(429, 184).addBox(-6.0192F, -1.2082F, 0.0F, 12.0383F, 2.4163F, 0.0F, N), PartPose.offsetAndRotation(-15.2F, -54.6F, 9.0F, 1.1441F, 1.5541F, 1.5708F));
        body.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(454, 184).addBox(-6.0192F, -1.2082F, 0.0F, 12.0383F, 2.4163F, 0.0F, N), PartPose.offsetAndRotation(15.2F, -54.6F, 9.0F, 1.1441F, -1.5541F, -1.5708F));
        body.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(468, 163).addBox(-6.0092F, -1.5811F, 0.0F, 12.0183F, 3.1622F, 0.0F, N), PartPose.offsetAndRotation(-13.2F, -56.2F, 9.0F, 0.3217F, 1.5541F, 1.5708F));
        body.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(0, 164).addBox(-6.0092F, -1.5811F, 0.0F, 12.0183F, 3.1622F, 0.0F, N), PartPose.offsetAndRotation(13.2F, -56.2F, 9.0F, -0.3217F, 1.5541F, 1.5708F));
        body.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(488, 47).addBox(-5.8568F, -6.0008F, 0.0F, 11.7137F, 12.0017F, 0.0F, N), PartPose.offsetAndRotation(-5.85F, -56.9F, 9.0F, -1.5541F, 0.0F, -0.0342F));
        body.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(358, 49).addBox(-5.8568F, -6.0008F, 0.0F, 11.7137F, 12.0017F, 0.0F, N), PartPose.offsetAndRotation(5.85F, -56.9F, 9.0F, -1.5541F, 0.0F, 0.0342F));
        body.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(147, 0).addBox(-16.9F, -9.9F, 0.0F, 33.8F, 19.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -23.5F, 15.2F, -3.1416F, 0.0F, -3.1416F));
        body.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(211, 20).addBox(-16.6F, -7.1028F, 0.0F, 33.2F, 14.2056F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -40.3F, 15.0F, 3.1134F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(176, 101).addBox(-16.1F, -3.1F, 0.0F, 32.2F, 6.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -50.5F, 15.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(166, 184).addBox(-15.7F, -1.1F, 0.0F, 31.4F, 2.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -54.7F, 15.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(262, 122).addBox(0.0F, -0.35F, -2.2F, 16.0F, 0.7F, 4.4F, NSEDU)
            .texOffs(303, 122).addBox(-16.0F, -0.35F, -2.2F, 16.0F, 0.7F, 4.4F, NSWDU), PartPose.offsetAndRotation(0.0F, -46.95F, -21.8F, 0.2094F, 0.0F, 0.0F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(250, 201).addBox(-14.4F, -20.0F, -45.8F, 28.8F, 1.0F, 0.0F, N)
            .texOffs(230, 193).addBox(-16.9F, -33.2F, -22.2F, 33.8F, 1.2F, 0.0F, N)
            .texOffs(61, 201).addBox(-16.4F, -33.5F, -22.2F, 32.8F, 0.3F, 0.0F, N)
            .texOffs(405, 0).addBox(10.5F, -37.0F, 15.1F, 1.0F, 17.0F, 0.5F, SWEU)
            .texOffs(408, 0).addBox(10.5F, -54.0F, 15.1F, 1.0F, 17.0F, 0.5F, SWED)
            .texOffs(411, 0).addBox(3.2F, -37.0F, 15.1F, 1.0F, 17.0F, 0.5F, SWEU)
            .texOffs(414, 0).addBox(3.2F, -54.0F, 15.1F, 1.0F, 17.0F, 0.5F, SWED)
            .texOffs(417, 0).addBox(-4.2F, -37.0F, 15.1F, 1.0F, 17.0F, 0.5F, SWEU)
            .texOffs(420, 0).addBox(-4.2F, -54.0F, 15.1F, 1.0F, 17.0F, 0.5F, SWED)
            .texOffs(423, 0).addBox(-11.5F, -37.0F, 15.1F, 1.0F, 17.0F, 0.5F, SWEU)
            .texOffs(426, 0).addBox(-11.5F, -54.0F, 15.1F, 1.0F, 17.0F, 0.5F, SWED), PartPose.ZERO);
        body_detail.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(481, 201).addBox(-1.9982F, -0.2171F, 0.0F, 5.6851F, 0.6513F, 0.0F, N), PartPose.offsetAndRotation(16.6F, -21.0F, -20.8F, -2.7421F, -0.6857F, 1.5708F));
        body_detail.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(493, 201).addBox(-2.0631F, -0.3339F, 0.0F, 5.7905F, 0.5009F, 0.0F, N), PartPose.offsetAndRotation(16.4333F, -19.4F, -19.6F, -2.4572F, 0.6709F, -1.3258F));
        body_detail.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(61, 202).addBox(-3.6869F, -0.2171F, 0.0F, 5.6851F, 0.6513F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -21.0F, -20.8F, -2.7421F, 0.6857F, -1.5708F));
        body_detail.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(73, 202).addBox(-3.7274F, -0.3339F, 0.0F, 5.7905F, 0.5009F, 0.0F, N), PartPose.offsetAndRotation(-16.4333F, -19.4F, -19.6F, -2.4572F, -0.6709F, 1.3258F));
        body_detail.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(0, 197).addBox(-6.2333F, -0.65F, 0.0F, 12.4667F, 1.3F, 0.0F, N), PartPose.offsetAndRotation(-16.65F, -32.6F, -15.9667F, -0.3948F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(25, 197).addBox(-6.2333F, -0.65F, 0.0F, 12.4667F, 1.3F, 0.0F, N), PartPose.offsetAndRotation(16.65F, -32.6F, -15.9667F, -0.3948F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(50, 197).addBox(-6.2333F, -0.65F, 0.0F, 12.4667F, 1.3F, 0.0F, N), PartPose.offsetAndRotation(-16.65F, -32.6F, -3.5F, -0.3948F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(75, 197).addBox(-6.2333F, -0.65F, 0.0F, 12.4667F, 1.3F, 0.0F, N), PartPose.offsetAndRotation(16.65F, -32.6F, -3.5F, -0.3948F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(100, 197).addBox(-6.2333F, -0.65F, 0.0F, 12.4667F, 1.3F, 0.0F, N), PartPose.offsetAndRotation(-16.65F, -32.6F, 8.9667F, -0.3948F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(125, 197).addBox(-6.2333F, -0.65F, 0.0F, 12.4667F, 1.3F, 0.0F, N), PartPose.offsetAndRotation(16.65F, -32.6F, 8.9667F, -0.3948F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(109, 195).addBox(-7.2068F, -0.3F, -0.3F, 14.4135F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(16.1242F, -40.3F, -21.2F, -1.5708F, 0.1673F, 1.5292F));
        body_detail.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(171, 195).addBox(-7.2067F, -0.3F, -0.3F, 14.4135F, 0.6F, 0.6F, NSWEU), PartPose.offsetAndRotation(-16.1242F, -40.3F, -21.2F, -1.5708F, 0.1673F, 1.6124F));
        body_detail.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(324, 195).addBox(-7.109F, -0.3F, -0.3F, 14.2179F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(16.1242F, -40.3F, 15.0F, -1.5708F, -0.0281F, 1.5292F));
        body_detail.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(354, 195).addBox(-7.1089F, -0.3F, -0.3F, 14.2179F, 0.6F, 0.6F, NSED), PartPose.offsetAndRotation(-16.1242F, -40.3F, 15.0F, -1.5708F, -0.0281F, 1.6124F));
        body_detail.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(85, 202).addBox(-1.8062F, -0.2061F, 0.0F, 3.6125F, 0.4122F, 0.0F, N), PartPose.offsetAndRotation(-15.85F, -47.45F, -18.4F, -1.3257F, 1.543F, 0.0F));
        body_detail.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(93, 202).addBox(-1.8062F, -0.2061F, 0.0F, 3.6125F, 0.4122F, 0.0F, N), PartPose.offsetAndRotation(15.85F, -47.45F, -18.4F, -1.3257F, -1.543F, 0.0F));
        body_detail.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(274, 199).addBox(-1.812F, -0.522F, 0.0F, 3.6185F, 1.1014F, 0.0F, N), PartPose.offsetAndRotation(-15.15F, -47.65F, -18.4F, 0.0863F, 1.5094F, 1.3658F));
        body_detail.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(282, 199).addBox(-1.8065F, -0.522F, 0.0F, 3.6185F, 1.1014F, 0.0F, N), PartPose.offsetAndRotation(15.15F, -47.65F, -18.4F, 0.0863F, -1.5094F, -1.3658F));
        body_detail.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(449, 201).addBox(-3.8012F, -0.2136F, 0.0F, 7.6021F, 0.4448F, 0.0F, N), PartPose.offsetAndRotation(-15.9F, -47.475F, -12.8F, 0.6435F, 1.5631F, 1.8555F));
        body_detail.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(465, 201).addBox(-3.8012F, -0.2312F, 0.0F, 7.6021F, 0.4448F, 0.0F, N), PartPose.offsetAndRotation(15.9F, -47.475F, -12.8F, -0.6435F, 1.5631F, 1.2861F));
        body_detail.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(255, 197).addBox(-5.2459F, -0.7236F, 0.0F, 8.0031F, 1.0853F, 0.0F, N), PartPose.offsetAndRotation(-15.0333F, -48.4333F, -14.0667F, 0.8482F, 1.2521F, 1.9809F));
        body_detail.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(272, 197).addBox(-2.7572F, -0.7236F, 0.0F, 8.0031F, 1.0853F, 0.0F, N), PartPose.offsetAndRotation(15.0333F, -48.4333F, -14.0667F, 0.8482F, -1.2521F, -1.9809F));
        body_detail.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(191, 201).addBox(-14.7F, -0.5F, 0.0F, 29.4F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -56.3F, 15.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(308, 201).addBox(-11.7F, -0.2667F, 0.0F, 23.4F, 0.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -56.9333F, 15.0F, 3.1416F, 0.0F, 3.1416F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(164, 50).addBox(0.0F, -22.75F, -47.6F, 12.2F, 9.75F, 2.0F, NSEU)
            .texOffs(41, 59).addBox(0.0F, -32.4F, -47.6F, 12.2F, 9.65F, 2.0F, NSE)
            .texOffs(70, 59).addBox(-12.2F, -22.75F, -47.6F, 12.2F, 9.75F, 2.0F, NSWU)
            .texOffs(416, 61).addBox(-12.2F, -32.4F, -47.6F, 12.2F, 9.65F, 2.0F, NSW)
            .texOffs(235, 73).addBox(0.0F, -22.5F, -47.95F, 11.0F, 8.5F, 0.55F, NEU)
            .texOffs(259, 73).addBox(0.0F, -31.0F, -47.95F, 11.0F, 8.5F, 0.55F, NED)
            .texOffs(283, 73).addBox(-11.0F, -22.5F, -47.95F, 11.0F, 8.5F, 0.55F, NWU)
            .texOffs(307, 73).addBox(-11.0F, -31.0F, -47.95F, 11.0F, 8.5F, 0.55F, NWD)
            .texOffs(234, 145).addBox(0.0F, -33.0F, -48.0F, 12.6F, 1.4F, 3.0F, NSEDU)
            .texOffs(266, 145).addBox(-12.6F, -33.0F, -48.0F, 12.6F, 1.4F, 3.0F, NSWDU)
            .texOffs(501, 167).addBox(-2.4F, -30.6F, -48.4F, 4.8F, 2.6F, 0.6F, NWEDU)
            .texOffs(20, 83).addBox(12.8F, -18.2F, -47.2F, 5.6F, 5.6F, 2.8F, CubeDeformation.NONE)
            .texOffs(445, 167).addBox(13.3F, -19.4F, -46.9F, 4.6F, 1.2F, 1.9F, NSWED)
            .texOffs(494, 82).addBox(9.3F, -14.3F, -18.6F, 9.0F, 9.0F, 0.0F, N)
            .texOffs(126, 83).addBox(9.3F, -14.3F, -16.1667F, 9.0F, 9.0F, 0.0F, N)
            .texOffs(162, 83).addBox(9.3F, -14.3F, -10.5F, 9.0F, 9.0F, 0.0F, N)
            .texOffs(198, 83).addBox(9.3F, -14.3F, -4.8333F, 9.0F, 9.0F, 0.0F, N)
            .texOffs(28, 201).addBox(4.65F, -52.15F, -17.0F, 1.5F, 1.5F, 0.0F, N)
            .texOffs(273, 190).addBox(4.15F, -52.65F, -18.6F, 2.5F, 2.5F, 0.0F, N)
            .texOffs(378, 83).addBox(-18.4F, -18.2F, -47.2F, 5.6F, 5.6F, 2.8F, CubeDeformation.NONE)
            .texOffs(459, 167).addBox(-17.9F, -19.4F, -46.9F, 4.6F, 1.2F, 1.9F, NSWED)
            .texOffs(234, 83).addBox(-18.3F, -14.3F, -18.6F, 9.0F, 9.0F, 0.0F, N)
            .texOffs(270, 83).addBox(-18.3F, -14.3F, -16.1667F, 9.0F, 9.0F, 0.0F, N)
            .texOffs(306, 83).addBox(-18.3F, -14.3F, -10.5F, 9.0F, 9.0F, 0.0F, N)
            .texOffs(342, 83).addBox(-18.3F, -14.3F, -4.8333F, 9.0F, 9.0F, 0.0F, N)
            .texOffs(34, 201).addBox(-6.15F, -52.15F, -17.0F, 1.5F, 1.5F, 0.0F, N)
            .texOffs(318, 190).addBox(-6.65F, -52.65F, -18.6F, 2.5F, 2.5F, 0.0F, N)
            .texOffs(0, 62).addBox(0.0F, -12.4F, -52.0F, 16.0F, 7.0F, 3.6F, NSEDU)
            .texOffs(164, 62).addBox(-16.0F, -12.4F, -52.0F, 16.0F, 7.0F, 3.6F, NSWDU)
            .texOffs(108, 122).addBox(-5.6F, -12.0F, -52.15F, 11.2F, 6.2F, 0.25F, NWEDU)
            .texOffs(303, 140).addBox(0.0F, -5.4F, -50.0F, 14.0F, 1.6F, 2.6F, NSEDU)
            .texOffs(337, 140).addBox(-14.0F, -5.4F, -50.0F, 14.0F, 1.6F, 2.6F, NSWDU)
            .texOffs(177, 151).addBox(-3.4F, -10.8F, -52.5F, 6.8F, 3.8F, 0.3F, NWEDU)
            .texOffs(28, 168).addBox(-3.0F, -10.4F, -52.7F, 6.0F, 3.0F, 0.4F, NWEDU)
            .texOffs(249, 35).addBox(19.6F, -43.0F, -22.4F, 2.4F, 12.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(505, 100).addBox(19.8F, -42.7F, -21.05F, 2.0F, 7.62F, 0.15F, SE)
            .texOffs(70, 172).addBox(19.8F, -34.6F, -21.05F, 2.0F, 3.3F, 0.15F, SE)
            .texOffs(257, 35).addBox(-22.0F, -43.0F, -22.4F, 2.4F, 12.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(0, 101).addBox(-21.8F, -42.7F, -21.05F, 2.0F, 7.62F, 0.15F, SE)
            .texOffs(75, 172).addBox(-21.8F, -34.6F, -21.05F, 2.0F, 3.3F, 0.15F, SE)
            .texOffs(371, 140).addBox(-8.0F, -11.9F, -45.5F, 16.0F, 3.1F, 1.0F, NSU)
            .texOffs(405, 140).addBox(-8.0F, -11.9F, -29.8333F, 16.0F, 3.1F, 1.0F, NSU)
            .texOffs(439, 140).addBox(-8.0F, -11.9F, -14.1667F, 16.0F, 3.1F, 1.0F, NSU)
            .texOffs(473, 140).addBox(-8.0F, -11.9F, 1.5F, 16.0F, 3.1F, 1.0F, NSU)
            .texOffs(21, 141).addBox(-8.0F, -11.9F, 17.1667F, 16.0F, 3.1F, 1.0F, NSU)
            .texOffs(55, 141).addBox(-8.0F, -11.9F, 32.8333F, 16.0F, 3.1F, 1.0F, NSDU)
            .texOffs(89, 141).addBox(-8.0F, -11.9F, 48.5F, 16.0F, 3.1F, 1.0F, N)
            .texOffs(64, 156).addBox(-12.6F, -9.0F, -35.0F, 25.2F, 2.0F, 2.0F, NSWEU)
            .texOffs(460, 155).addBox(-9.4F, -9.0F, 23.0F, 18.8F, 2.0F, 2.0F, CubeDeformation.NONE)
            .texOffs(342, 62).addBox(-2.6F, -10.4F, 21.4F, 5.2F, 4.8F, 5.2F, CubeDeformation.NONE)
            .texOffs(119, 156).addBox(-9.4F, -9.0F, 39.0F, 18.8F, 2.0F, 2.0F, CubeDeformation.NONE)
            .texOffs(363, 62).addBox(-2.6F, -10.4F, 37.4F, 5.2F, 4.8F, 5.2F, CubeDeformation.NONE)
            .texOffs(382, 49).addBox(9.8F, -13.4F, 50.0F, 8.0F, 11.6F, 0.5F, CubeDeformation.NONE)
            .texOffs(399, 49).addBox(-17.8F, -13.4F, 50.0F, 8.0F, 11.6F, 0.5F, CubeDeformation.NONE)
            .texOffs(214, 122).addBox(-9.4F, -13.2F, 16.6F, 18.8F, 1.0F, 5.0F, CubeDeformation.NONE)
            .texOffs(29, 107).addBox(-9.4F, -17.9F, 27.0F, 18.8F, 1.5F, 5.0F, CubeDeformation.NONE)
            .texOffs(298, 145).addBox(-6.6F, -17.9F, 24.4F, 13.2F, 1.5F, 2.6F, NWEDU)
            .texOffs(291, 168).addBox(1.6F, -17.6F, 15.0F, 1.6F, 1.6F, 1.6F, SWEDU)
            .texOffs(298, 168).addBox(-0.8F, -17.6F, 15.0F, 1.6F, 1.6F, 1.6F, SWEDU)
            .texOffs(305, 168).addBox(-3.2F, -17.6F, 15.0F, 1.6F, 1.6F, 1.6F, SWEDU)
            .texOffs(0, 121).addBox(0.0F, -12.6F, 48.6F, 13.0F, 5.0F, 1.2F, NSEDU)
            .texOffs(29, 122).addBox(-13.0F, -12.6F, 48.6F, 13.0F, 5.0F, 1.2F, NSWDU)
            .texOffs(295, 18).addBox(-15.8F, -33.4F, -21.6F, 31.6F, 15.4F, 0.6F, NSDU)
            .texOffs(141, 122).addBox(-15.8F, -35.0F, -22.0F, 31.6F, 1.2F, 4.4F, CubeDeformation.NONE)
            .texOffs(234, 140).addBox(-15.8F, -33.8F, -20.8F, 31.6F, 2.2F, 2.8F, NS)
            .texOffs(392, 155).addBox(-15.8F, -31.6F, -20.8F, 31.6F, 1.6F, 2.0F, S)
            .texOffs(493, 150).addBox(6.0F, -36.0F, -20.0F, 6.0F, 1.6F, 2.7F, NSWED)
            .texOffs(336, 168).addBox(-2.2F, -29.2F, -12.4F, 1.5F, 1.8F, 1.5F, NWED)
            .texOffs(269, 92).addBox(5.0F, -23.4F, -15.5F, 8.0F, 2.4F, 5.2F, SW)
            .texOffs(454, 82).addBox(6.4F, -21.4F, -14.4F, 5.2F, 3.4F, 4.8F, SW)
            .texOffs(63, 0).addBox(9.4F, -47.0F, -0.4F, 6.2F, 29.0F, 0.8F, NSW)
            .texOffs(296, 92).addBox(-13.0F, -23.4F, -15.5F, 8.0F, 2.4F, 5.2F, SE)
            .texOffs(0, 83).addBox(-11.6F, -21.4F, -14.4F, 5.2F, 3.4F, 4.8F, SED)
            .texOffs(77, 0).addBox(-15.6F, -47.0F, -0.4F, 6.2F, 29.0F, 0.8F, NSEU)
            .texOffs(295, 0).addBox(0.0F, -25.0F, 4.0F, 15.8F, 7.0F, 10.5F, NE)
            .texOffs(348, 0).addBox(-15.8F, -25.0F, 4.0F, 15.8F, 7.0F, 10.5F, NWD)
            .texOffs(278, 34).addBox(0.0F, -32.5F, 14.5F, 15.8F, 14.5F, 0.5F, NEU)
            .texOffs(311, 34).addBox(0.0F, -47.0F, 14.5F, 15.8F, 14.5F, 0.5F, NSD)
            .texOffs(344, 34).addBox(-15.8F, -32.5F, 14.5F, 15.8F, 14.5F, 0.5F, NW)
            .texOffs(377, 34).addBox(-15.8F, -47.0F, 14.5F, 15.8F, 14.5F, 0.5F, NSD), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(429, 0).addBox(-19.1334F, -9.8085F, 0.0F, 37.6F, 15.2132F, 0.0F, N), PartPose.offsetAndRotation(15.9671F, -37.5813F, -3.2667F, -0.0416F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(429, 16).addBox(-18.4666F, -9.8085F, 0.0F, 37.6F, 15.2132F, 0.0F, N), PartPose.offsetAndRotation(-15.9671F, -37.5813F, -3.2667F, -0.0416F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(445, 61).addBox(-7.64F, -6.2454F, 0.0F, 13.4F, 11.0095F, 0.0F, N), PartPose.offsetAndRotation(16.1352F, -39.5517F, -10.96F, -0.0416F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(472, 61).addBox(-5.76F, -6.2454F, 0.0F, 13.4F, 11.0095F, 0.0F, N), PartPose.offsetAndRotation(-16.1352F, -39.5517F, -10.96F, -0.0416F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(492, 128).addBox(-3.6F, -2.6022F, 0.0F, 7.2F, 5.2045F, 0.0F, N), PartPose.offsetAndRotation(16.1168F, -39.9917F, 8.2F, -0.0416F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(26, 129).addBox(-3.6F, -2.6022F, 0.0F, 7.2F, 5.2045F, 0.0F, N), PartPose.offsetAndRotation(-16.1168F, -39.9917F, 8.2F, -0.0416F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(63, 30).addBox(-15.8F, -7.2007F, 0.0F, 31.6F, 14.4014F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -40.28F, -21.0817F, -0.1674F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-15.6F, -17.2F, 0.0F, 31.2F, 34.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -47.2F, -2.2F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(127, 36).addBox(0.0F, 9.25F, -14.0F, 16.0F, 12.35F, 0.8F, SEU)
            .texOffs(161, 36).addBox(0.0F, -3.25F, -14.0F, 16.0F, 12.5F, 0.8F, NSE)
            .texOffs(48, 45).addBox(0.0F, -15.6F, -14.0F, 16.0F, 12.35F, 0.8F, NSED)
            .texOffs(82, 45).addBox(-16.0F, 9.25F, -14.0F, 16.0F, 12.35F, 0.8F, SWU)
            .texOffs(420, 47).addBox(-16.0F, -3.25F, -14.0F, 16.0F, 12.5F, 0.8F, NSW)
            .texOffs(454, 47).addBox(-16.0F, -15.6F, -14.0F, 16.0F, 12.35F, 0.8F, NSWD)
            .texOffs(116, 50).addBox(14.0F, 5.6F, -7.7F, 5.0F, 11.8F, 0.7F, NSEDU)
            .texOffs(128, 50).addBox(14.0F, 5.6F, -12.3F, 5.0F, 11.8F, 0.7F, NSEDU)
            .texOffs(91, 0).addBox(10.4F, -13.6F, -13.2F, 7.0F, 14.2F, 6.8F, CubeDeformation.NONE)
            .texOffs(140, 50).addBox(-19.0F, 5.6F, -7.7F, 5.0F, 11.8F, 0.7F, NSWDU)
            .texOffs(152, 50).addBox(-19.0F, 5.6F, -12.3F, 5.0F, 11.8F, 0.7F, NSWDU)
            .texOffs(119, 0).addBox(-17.4F, -13.6F, -13.2F, 7.0F, 14.2F, 6.8F, CubeDeformation.NONE)
            .texOffs(256, 168).addBox(9.3F, 16.0F, -49.4F, 2.2F, 2.6F, 1.0F, CubeDeformation.NONE)
            .texOffs(263, 168).addBox(4.1F, 16.0F, -49.4F, 2.2F, 2.6F, 1.0F, CubeDeformation.NONE)
            .texOffs(270, 168).addBox(-1.1F, 16.0F, -49.4F, 2.2F, 2.6F, 1.0F, CubeDeformation.NONE)
            .texOffs(277, 168).addBox(-6.3F, 16.0F, -49.4F, 2.2F, 2.6F, 1.0F, NSWEU)
            .texOffs(284, 168).addBox(-11.5F, 16.0F, -49.4F, 2.2F, 2.6F, 1.0F, CubeDeformation.NONE)
            .texOffs(384, 62).addBox(-1.8F, -27.4F, -9.6F, 3.6F, 6.8F, 3.2F, CubeDeformation.NONE)
            .texOffs(410, 34).addBox(7.0F, -31.0F, -9.5F, 2.0F, 14.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(115, 63).addBox(7.0F, -29.2F, -10.1F, 2.0F, 10.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(5, 101).addBox(7.0F, -27.4F, -10.7F, 2.0F, 6.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(415, 34).addBox(-9.0F, -31.0F, -9.5F, 2.0F, 14.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(120, 63).addBox(-9.0F, -29.2F, -10.1F, 2.0F, 10.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(10, 101).addBox(-9.0F, -27.4F, -10.7F, 2.0F, 6.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(398, 62).addBox(-1.8F, -43.4F, -9.6F, 3.6F, 6.8F, 3.2F, CubeDeformation.NONE)
            .texOffs(0, 35).addBox(7.0F, -47.0F, -9.5F, 2.0F, 14.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(125, 63).addBox(7.0F, -45.2F, -10.1F, 2.0F, 10.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(15, 101).addBox(7.0F, -43.4F, -10.7F, 2.0F, 6.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(5, 35).addBox(-9.0F, -47.0F, -9.5F, 2.0F, 14.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(130, 63).addBox(-9.0F, -45.2F, -10.1F, 2.0F, 10.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(20, 101).addBox(-9.0F, -43.4F, -10.7F, 2.0F, 6.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(265, 35).addBox(7.2F, -38.0F, -13.4F, 2.4F, 12.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(85, 99).addBox(1.6F, -38.4F, -17.9F, 7.8F, 6.4F, 1.5F, NSWED)
            .texOffs(195, 36).addBox(-9.6F, -38.0F, -13.4F, 2.4F, 12.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(342, 100).addBox(-9.4F, -38.4F, -17.9F, 7.8F, 6.4F, 1.5F, NSWED)
            .texOffs(105, 190).addBox(-1.5F, -34.0F, -17.0F, 3.0F, 2.0F, 0.4F, NSD)
            .texOffs(204, 62).addBox(5.25F, 10.75F, -18.0F, 10.55F, 10.25F, 0.6F, NSU)
            .texOffs(227, 62).addBox(5.25F, 0.6F, -18.0F, 10.55F, 10.15F, 0.6F, N)
            .texOffs(250, 62).addBox(-5.25F, 10.75F, -18.0F, 10.5F, 10.25F, 0.6F, NSU)
            .texOffs(273, 62).addBox(-5.25F, 0.6F, -18.0F, 10.5F, 10.15F, 0.6F, ND)
            .texOffs(296, 62).addBox(-15.8F, 10.75F, -18.0F, 10.55F, 10.25F, 0.6F, NSU)
            .texOffs(319, 62).addBox(-15.8F, 0.6F, -18.0F, 10.55F, 10.15F, 0.6F, ND)
            .texOffs(10, 35).addBox(0.0F, -14.5F, -28.0F, 15.6F, 10.5F, 3.0F, NEU)
            .texOffs(211, 35).addBox(-15.6F, -14.5F, -28.0F, 15.6F, 10.5F, 3.0F, NWU)
            .texOffs(99, 59).addBox(-15.4F, -14.4F, -30.0F, 6.0F, 9.4F, 2.0F, NWEU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(499, 72).addBox(-1.5F, -3.5F, -1.3F, 3.0F, 7.0F, 2.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(17.2F, -8.9F, -49.5F, 0.0F, -0.3491F, 0.0F));
        trim.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(330, 145).addBox(-6.5F, -2.6F, -0.6967F, 13.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(17.6F, -27.5F, -25.5F, -1.309F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(359, 145).addBox(-6.5F, -2.6F, -0.6967F, 13.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(17.6F, -27.5F, -25.5F, -0.7854F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(388, 145).addBox(-6.5F, -2.6F, -0.6967F, 13.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(17.6F, -27.5F, -25.5F, -0.2618F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(417, 145).addBox(-6.5F, -2.6F, -0.6967F, 13.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(17.6F, -27.5F, -25.5F, 0.2618F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(446, 145).addBox(-6.5F, -2.6F, -0.6967F, 13.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(17.6F, -27.5F, -25.5F, 0.7854F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(475, 145).addBox(-6.5F, -2.6F, -0.6967F, 13.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(17.6F, -27.5F, -25.5F, 1.309F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(0, 146).addBox(-6.5F, -2.6F, -0.6967F, 13.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(17.6F, -27.5F, -25.5F, 1.8326F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(29, 146).addBox(-6.5F, -2.6F, -0.6967F, 13.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(17.6F, -27.5F, -25.5F, 2.3562F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(58, 146).addBox(-6.5F, -2.6F, -0.6967F, 13.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(17.6F, -27.5F, -25.5F, 2.8798F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(87, 146).addBox(-6.5F, -2.6F, -0.6967F, 13.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(17.6F, -27.5F, -25.5F, -2.8798F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(116, 146).addBox(-6.5F, -2.6F, -0.6967F, 13.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(17.6F, -27.5F, -25.5F, -2.3562F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(145, 146).addBox(-6.5F, -2.6F, -0.6967F, 13.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(17.6F, -27.5F, -25.5F, -1.8326F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(187, 134).addBox(-2.75F, -2.75F, 0.0F, 5.5F, 5.5F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -21.0F, -25.5F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(198, 134).addBox(-2.75F, -2.75F, 0.0F, 5.5F, 5.5F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -34.0F, -25.5F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(224, 151).addBox(-0.7771F, -2.9F, -0.8F, 1.5541F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(17.6F, -34.4F, -25.5F, -1.5708F, 0.2618F, 0.0F));
        trim.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(231, 155).addBox(-0.7771F, -2.9F, -0.8F, 1.5541F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(17.6F, -34.4F, -25.5F, -1.5708F, 0.7854F, 0.0F));
        trim.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(238, 155).addBox(-0.7771F, -2.9F, -0.8F, 1.5541F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(17.6F, -34.4F, -25.5F, -1.5708F, 1.309F, 0.0F));
        trim.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(245, 155).addBox(-0.7771F, -2.9F, -0.8F, 1.5541F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(17.6F, -34.4F, -25.5F, 1.5708F, 1.309F, 3.1416F));
        trim.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(252, 155).addBox(-0.7771F, -2.9F, -0.8F, 1.5541F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(17.6F, -34.4F, -25.5F, 1.5708F, 0.7854F, 3.1416F));
        trim.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(259, 155).addBox(-0.7771F, -2.9F, -0.8F, 1.5541F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(17.6F, -34.4F, -25.5F, 1.5708F, 0.2618F, 3.1416F));
        trim.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(266, 155).addBox(-0.7771F, -2.9F, -0.8F, 1.5541F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(17.6F, -34.4F, -25.5F, 1.5708F, -0.2618F, -3.1416F));
        trim.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(273, 155).addBox(-0.7771F, -2.9F, -0.8F, 1.5541F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(17.6F, -34.4F, -25.5F, 1.5708F, -0.7854F, -3.1416F));
        trim.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(280, 155).addBox(-0.7771F, -2.9F, -0.8F, 1.5541F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(17.6F, -34.4F, -25.5F, 1.5708F, -1.309F, -3.1416F));
        trim.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(287, 155).addBox(-0.7771F, -2.9F, -0.8F, 1.5541F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(17.6F, -34.4F, -25.5F, -1.5708F, -1.309F, 0.0F));
        trim.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(294, 155).addBox(-0.7771F, -2.9F, -0.8F, 1.5541F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(17.6F, -34.4F, -25.5F, -1.5708F, -0.7854F, 0.0F));
        trim.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(301, 155).addBox(-0.7771F, -2.9F, -0.8F, 1.5541F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(17.6F, -34.4F, -25.5F, -1.5708F, -0.2618F, 0.0F));
        trim.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(67, 129).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -33.6F, -25.5F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(79, 129).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -35.2F, -25.5F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(152, 168).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -35.2F, -25.5F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(160, 168).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -36.2F, -25.5F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(342, 168).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(17.6F, -23.25F, -25.5F, -1.5708F, 0.2618F, 0.0F));
        trim.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(347, 168).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(17.6F, -23.25F, -25.5F, -1.5708F, 0.7854F, 0.0F));
        trim.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(352, 168).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(17.6F, -23.25F, -25.5F, -1.5708F, 1.309F, 0.0F));
        trim.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(357, 168).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(17.6F, -23.25F, -25.5F, 1.5708F, 1.309F, 3.1416F));
        trim.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(362, 168).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(17.6F, -23.25F, -25.5F, 1.5708F, 0.7854F, 3.1416F));
        trim.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(367, 168).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(17.6F, -23.25F, -25.5F, 1.5708F, 0.2618F, 3.1416F));
        trim.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(372, 168).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(17.6F, -23.25F, -25.5F, 1.5708F, -0.2618F, -3.1416F));
        trim.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(377, 168).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(17.6F, -23.25F, -25.5F, 1.5708F, -0.7854F, -3.1416F));
        trim.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(382, 171).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(17.6F, -23.25F, -25.5F, 1.5708F, -1.309F, -3.1416F));
        trim.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(392, 171).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(17.6F, -23.25F, -25.5F, -1.5708F, -0.7854F, 0.0F));
        trim.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(397, 171).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(17.6F, -23.25F, -25.5F, -1.5708F, -0.2618F, 0.0F));
        trim.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(91, 129).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -22.9F, -25.5F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(103, 129).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -23.6F, -25.5F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(402, 171).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(17.6F, -30.45F, -25.5F, -1.5708F, 0.2618F, 0.0F));
        trim.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(407, 171).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(17.6F, -30.45F, -25.5F, -1.5708F, 0.7854F, 0.0F));
        trim.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(412, 171).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(17.6F, -30.45F, -25.5F, -1.5708F, 1.309F, 0.0F));
        trim.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(417, 171).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(17.6F, -30.45F, -25.5F, 1.5708F, 1.309F, 3.1416F));
        trim.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(422, 171).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(17.6F, -30.45F, -25.5F, 1.5708F, 0.7854F, 3.1416F));
        trim.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(427, 171).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(17.6F, -30.45F, -25.5F, 1.5708F, 0.2618F, 3.1416F));
        trim.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(432, 171).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(17.6F, -30.45F, -25.5F, 1.5708F, -0.2618F, -3.1416F));
        trim.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(437, 171).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(17.6F, -30.45F, -25.5F, 1.5708F, -0.7854F, -3.1416F));
        trim.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(442, 171).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(17.6F, -30.45F, -25.5F, 1.5708F, -1.309F, -3.1416F));
        trim.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(447, 171).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(17.6F, -30.45F, -25.5F, -1.5708F, -1.309F, 0.0F));
        trim.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(452, 171).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(17.6F, -30.45F, -25.5F, -1.5708F, -0.7854F, 0.0F));
        trim.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(457, 171).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(17.6F, -30.45F, -25.5F, -1.5708F, -0.2618F, 0.0F));
        trim.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(115, 129).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -30.1F, -25.5F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(127, 129).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -30.8F, -25.5F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(253, 190).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(18.7F, -15.0F, 12.2F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(258, 190).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(18.7F, -65.0F, 12.2F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(161, 156).addBox(-8.84F, -1.7F, -0.7042F, 17.68F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(18.7F, -44.64F, 12.2F, -1.1781F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(392, 159).addBox(-8.84F, -1.7F, -0.7042F, 17.68F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(18.7F, -44.64F, 12.2F, -0.3927F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(431, 159).addBox(-8.84F, -1.7F, -0.7042F, 17.68F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(18.7F, -44.64F, 12.2F, 0.3927F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(470, 159).addBox(-8.84F, -1.7F, -0.7042F, 17.68F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(18.7F, -44.64F, 12.2F, 1.1781F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(0, 160).addBox(-8.84F, -1.7F, -0.7042F, 17.68F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(18.7F, -44.64F, 12.2F, 1.9635F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(39, 160).addBox(-8.84F, -1.7F, -0.7042F, 17.68F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(18.7F, -44.64F, 12.2F, 2.7489F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(78, 160).addBox(-8.84F, -1.7F, -0.7042F, 17.68F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(18.7F, -44.64F, 12.2F, -2.7489F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(117, 160).addBox(-8.84F, -1.7F, -0.7042F, 17.68F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(18.7F, -44.64F, 12.2F, -1.9635F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(168, 168).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(18.7F, -35.8F, 12.2F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(176, 168).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(18.7F, -53.48F, 12.2F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(263, 190).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(18.7F, -64.8059F, 12.1516F, 1.3265F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(268, 190).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(18.7F, -66.9406F, 12.6838F, -1.8151F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(116, 108).addBox(-8.5F, -4.2F, -1.1254F, 17.0F, 4.2F, 2.2508F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -10.1F, 0.7854F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(155, 108).addBox(-8.5F, -4.2F, -1.1254F, 17.0F, 4.2F, 2.2508F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -10.1F, 1.309F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(194, 108).addBox(-8.5F, -4.2F, -1.1254F, 17.0F, 4.2F, 2.2508F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -10.1F, 1.8326F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(233, 108).addBox(-8.5F, -4.2F, -1.1254F, 17.0F, 4.2F, 2.2508F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -10.1F, 2.3562F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(272, 108).addBox(-8.5F, -4.2F, -1.1254F, 17.0F, 4.2F, 2.2508F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -10.1F, 2.8798F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(311, 108).addBox(-8.5F, -4.2F, -1.1254F, 17.0F, 4.2F, 2.2508F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -10.1F, -2.8798F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(350, 108).addBox(-8.5F, -4.2F, -1.1254F, 17.0F, 4.2F, 2.2508F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -10.1F, -2.3562F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(389, 108).addBox(-8.5F, -4.2F, -1.1254F, 17.0F, 4.2F, 2.2508F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -10.1F, -1.8326F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(428, 108).addBox(-8.5F, -4.2F, -1.1254F, 17.0F, 4.2F, 2.2508F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -10.1F, -1.309F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(108, 83).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(13.8F, -9.8F, -1.6F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(246, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -15.7667F, 0.0F, 0.0F, 0.7854F));
        trim.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(253, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -15.7667F, 0.0F, 0.0F, 1.309F));
        trim.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(260, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -15.7667F, 0.0F, 0.0F, 1.8326F));
        trim.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(267, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -15.7667F, 0.0F, 0.0F, 2.3562F));
        trim.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(274, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -15.7667F, 0.0F, 0.0F, 2.8798F));
        trim.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(281, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -15.7667F, 0.0F, 0.0F, -2.8798F));
        trim.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(288, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -15.7667F, 0.0F, 0.0F, -2.3562F));
        trim.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(295, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -15.7667F, 0.0F, 0.0F, -1.8326F));
        trim.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(144, 83).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(13.8F, -9.8F, -15.3667F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(323, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -10.1F, 0.0F, 0.0F, 0.2618F));
        trim.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(330, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -10.1F, 0.0F, 0.0F, 0.7854F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim = root.getChild("trim");
        trim.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(337, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -10.1F, 0.0F, 0.0F, 1.309F));
        trim.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(344, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -10.1F, 0.0F, 0.0F, 1.8326F));
        trim.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(351, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -10.1F, 0.0F, 0.0F, 2.3562F));
        trim.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(358, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -10.1F, 0.0F, 0.0F, 2.8798F));
        trim.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(365, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -10.1F, 0.0F, 0.0F, -2.8798F));
        trim.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(372, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -10.1F, 0.0F, 0.0F, -2.3562F));
        trim.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(379, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -10.1F, 0.0F, 0.0F, -1.8326F));
        trim.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(180, 83).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(13.8F, -9.8F, -9.7F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(407, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -4.4333F, 0.0F, 0.0F, 0.2618F));
        trim.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(414, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -4.4333F, 0.0F, 0.0F, 0.7854F));
        trim.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(421, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -4.4333F, 0.0F, 0.0F, 1.309F));
        trim.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(428, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -4.4333F, 0.0F, 0.0F, 1.8326F));
        trim.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(435, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -4.4333F, 0.0F, 0.0F, 2.3562F));
        trim.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(442, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -4.4333F, 0.0F, 0.0F, 2.8798F));
        trim.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(449, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -4.4333F, 0.0F, 0.0F, -2.8798F));
        trim.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(456, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -4.4333F, 0.0F, 0.0F, -2.3562F));
        trim.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(463, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -4.4333F, 0.0F, 0.0F, -1.8326F));
        trim.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(477, 134).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(13.8F, -9.8F, -4.4333F, 0.0F, 0.0F, -0.7854F));
        trim.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(216, 83).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(13.8F, -9.8F, -4.0333F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(0, 128).addBox(0.4F, -12.6F, -17.7F, 12.2F, 5.4F, 0.4F, NWEDU)
            .texOffs(418, 128).addBox(0.4F, -12.6F, 17.3F, 12.2F, 5.4F, 0.4F, SWEDU)
            .texOffs(344, 122).addBox(-46.0F, -12.2F, -8.7F, 13.75F, 3.6F, 1.4F, NSWDU)
            .texOffs(375, 122).addBox(-32.25F, -12.2F, -8.7F, 13.75F, 3.6F, 1.4F, NSU)
            .texOffs(406, 122).addBox(-18.5F, -12.2F, -8.7F, 13.75F, 3.6F, 1.4F, NSU)
            .texOffs(358, 128).addBox(-4.75F, -12.2F, -8.7F, 13.5F, 3.6F, 1.4F, NSU)
            .texOffs(437, 122).addBox(8.75F, -12.2F, -8.7F, 13.75F, 3.6F, 1.4F, NSDU)
            .texOffs(468, 122).addBox(22.5F, -12.2F, -8.7F, 13.75F, 3.6F, 1.4F, NSDU)
            .texOffs(141, 128).addBox(36.25F, -12.2F, -8.7F, 13.75F, 3.6F, 1.4F, NSEDU)
            .texOffs(172, 128).addBox(-46.0F, -12.2F, 7.3F, 13.75F, 3.6F, 1.4F, NSWDU)
            .texOffs(203, 128).addBox(-32.25F, -12.2F, 7.3F, 13.75F, 3.6F, 1.4F, NSU)
            .texOffs(234, 128).addBox(-18.5F, -12.2F, 7.3F, 13.75F, 3.6F, 1.4F, NSU)
            .texOffs(388, 128).addBox(-4.75F, -12.2F, 7.3F, 13.5F, 3.6F, 1.4F, NSU)
            .texOffs(265, 128).addBox(8.75F, -12.2F, 7.3F, 13.75F, 3.6F, 1.4F, NSDU)
            .texOffs(296, 128).addBox(22.5F, -12.2F, 7.3F, 13.75F, 3.6F, 1.4F, NSDU)
            .texOffs(327, 128).addBox(36.25F, -12.2F, 7.3F, 13.75F, 3.6F, 1.4F, NSEDU)
            .texOffs(473, 167).addBox(-16.2F, -25.55F, -13.3F, 5.9F, 2.35F, 1.0F, SD)
            .texOffs(487, 167).addBox(-16.2F, -25.55F, -5.7F, 5.9F, 2.35F, 1.0F, NSD)
            .texOffs(0, 168).addBox(-16.2F, -25.55F, 4.7F, 5.9F, 2.35F, 1.0F, NSD)
            .texOffs(14, 168).addBox(-16.2F, -25.55F, 12.3F, 5.9F, 2.35F, 1.0F, NWD)
            .texOffs(395, 83).addBox(-18.6F, -26.25F, 15.5F, 7.1F, 7.85F, 0.5F, NU)
            .texOffs(37, 90).addBox(-11.5F, -26.25F, 15.5F, 7.3F, 7.85F, 0.5F, NE)
            .texOffs(53, 90).addBox(-18.6F, -34.0F, 15.5F, 7.1F, 7.75F, 0.5F, NSD)
            .texOffs(69, 90).addBox(-11.5F, -34.0F, 15.5F, 7.3F, 7.75F, 0.5F, NSED)
            .texOffs(85, 90).addBox(-18.6F, -26.25F, -16.0F, 7.1F, 7.85F, 0.5F, SWU)
            .texOffs(411, 91).addBox(-11.5F, -26.25F, -16.0F, 7.3F, 7.85F, 0.5F, SE)
            .texOffs(427, 91).addBox(-18.6F, -34.0F, -16.0F, 7.1F, 7.75F, 0.5F, NSWD)
            .texOffs(443, 91).addBox(-11.5F, -34.0F, -16.0F, 7.3F, 7.75F, 0.5F, NSED)
            .texOffs(226, 190).addBox(-17.4F, -21.6F, 15.3F, 2.4F, 2.4F, 0.3F, NED)
            .texOffs(232, 190).addBox(-17.4F, -21.6F, -15.6F, 2.4F, 2.4F, 0.3F, SD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(31, 201).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(5.4F, -51.4F, -9.4F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(278, 190).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(5.4F, -51.4F, -17.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(25, 73).addBox(-1.5F, -3.5F, -1.3F, 3.0F, 7.0F, 2.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-17.2F, -8.9F, -49.5F, 0.0F, 0.3491F, 0.0F));
        trim.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(174, 146).addBox(-6.5F, -2.6F, -0.6967F, 13.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(-17.6F, -27.5F, -25.5F, -1.309F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(203, 146).addBox(-6.5F, -2.6F, -0.6967F, 13.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(-17.6F, -27.5F, -25.5F, -0.7854F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(232, 150).addBox(-6.5F, -2.6F, -0.6967F, 13.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(-17.6F, -27.5F, -25.5F, -0.2618F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(261, 150).addBox(-6.5F, -2.6F, -0.6967F, 13.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(-17.6F, -27.5F, -25.5F, 0.2618F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(290, 150).addBox(-6.5F, -2.6F, -0.6967F, 13.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(-17.6F, -27.5F, -25.5F, 0.7854F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(319, 150).addBox(-6.5F, -2.6F, -0.6967F, 13.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(-17.6F, -27.5F, -25.5F, 1.309F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(348, 150).addBox(-6.5F, -2.6F, -0.6967F, 13.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(-17.6F, -27.5F, -25.5F, 1.8326F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(377, 150).addBox(-6.5F, -2.6F, -0.6967F, 13.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(-17.6F, -27.5F, -25.5F, 2.3562F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(406, 150).addBox(-6.5F, -2.6F, -0.6967F, 13.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(-17.6F, -27.5F, -25.5F, 2.8798F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(435, 150).addBox(-6.5F, -2.6F, -0.6967F, 13.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(-17.6F, -27.5F, -25.5F, -2.8798F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(464, 150).addBox(-6.5F, -2.6F, -0.6967F, 13.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(-17.6F, -27.5F, -25.5F, -2.3562F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(0, 151).addBox(-6.5F, -2.6F, -0.6967F, 13.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(-17.6F, -27.5F, -25.5F, -1.8326F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(209, 134).addBox(-2.75F, -2.75F, 0.0F, 5.5F, 5.5F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -21.0F, -25.5F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(220, 134).addBox(-2.75F, -2.75F, 0.0F, 5.5F, 5.5F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -34.0F, -25.5F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(308, 155).addBox(-0.7771F, -2.9F, -0.8F, 1.5541F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(-17.6F, -34.4F, -25.5F, -1.5708F, 0.2618F, 0.0F));
        trim.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(315, 155).addBox(-0.7771F, -2.9F, -0.8F, 1.5541F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(-17.6F, -34.4F, -25.5F, -1.5708F, 0.7854F, 0.0F));
        trim.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(322, 155).addBox(-0.7771F, -2.9F, -0.8F, 1.5541F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(-17.6F, -34.4F, -25.5F, -1.5708F, 1.309F, 0.0F));
        trim.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(329, 155).addBox(-0.7771F, -2.9F, -0.8F, 1.5541F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(-17.6F, -34.4F, -25.5F, 1.5708F, 1.309F, 3.1416F));
        trim.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(336, 155).addBox(-0.7771F, -2.9F, -0.8F, 1.5541F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(-17.6F, -34.4F, -25.5F, 1.5708F, 0.7854F, 3.1416F));
        trim.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(343, 155).addBox(-0.7771F, -2.9F, -0.8F, 1.5541F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(-17.6F, -34.4F, -25.5F, 1.5708F, 0.2618F, 3.1416F));
        trim.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(350, 155).addBox(-0.7771F, -2.9F, -0.8F, 1.5541F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(-17.6F, -34.4F, -25.5F, 1.5708F, -0.2618F, -3.1416F));
        trim.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(357, 155).addBox(-0.7771F, -2.9F, -0.8F, 1.5541F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(-17.6F, -34.4F, -25.5F, 1.5708F, -0.7854F, -3.1416F));
        trim.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(364, 155).addBox(-0.7771F, -2.9F, -0.8F, 1.5541F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(-17.6F, -34.4F, -25.5F, 1.5708F, -1.309F, -3.1416F));
        trim.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(371, 155).addBox(-0.7771F, -2.9F, -0.8F, 1.5541F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(-17.6F, -34.4F, -25.5F, -1.5708F, -1.309F, 0.0F));
        trim.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(378, 155).addBox(-0.7771F, -2.9F, -0.8F, 1.5541F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(-17.6F, -34.4F, -25.5F, -1.5708F, -0.7854F, 0.0F));
        trim.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(385, 155).addBox(-0.7771F, -2.9F, -0.8F, 1.5541F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(-17.6F, -34.4F, -25.5F, -1.5708F, -0.2618F, 0.0F));
        trim.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(0, 134).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -33.6F, -25.5F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(12, 134).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -35.2F, -25.5F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(184, 168).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -35.2F, -25.5F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(192, 168).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -36.2F, -25.5F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(462, 171).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(-17.6F, -23.25F, -25.5F, -1.5708F, 0.2618F, 0.0F));
        trim.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(467, 171).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(-17.6F, -23.25F, -25.5F, -1.5708F, 0.7854F, 0.0F));
        trim.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(472, 171).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(-17.6F, -23.25F, -25.5F, -1.5708F, 1.309F, 0.0F));
        trim.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(477, 171).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(-17.6F, -23.25F, -25.5F, 1.5708F, 1.309F, 3.1416F));
        trim.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(482, 171).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(-17.6F, -23.25F, -25.5F, 1.5708F, 0.7854F, 3.1416F));
        trim.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(487, 171).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(-17.6F, -23.25F, -25.5F, 1.5708F, 0.2618F, 3.1416F));
        trim.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(492, 171).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(-17.6F, -23.25F, -25.5F, 1.5708F, -0.2618F, -3.1416F));
        trim.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(497, 171).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(-17.6F, -23.25F, -25.5F, 1.5708F, -0.7854F, -3.1416F));
        trim.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(502, 171).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(-17.6F, -23.25F, -25.5F, 1.5708F, -1.309F, -3.1416F));
        trim.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(507, 171).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(-17.6F, -23.25F, -25.5F, -1.5708F, -1.309F, 0.0F));
        trim.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(0, 172).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(-17.6F, -23.25F, -25.5F, -1.5708F, -0.7854F, 0.0F));
        trim.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(5, 172).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(-17.6F, -23.25F, -25.5F, -1.5708F, -0.2618F, 0.0F));
        trim.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(139, 134).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -22.9F, -25.5F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(151, 134).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -23.6F, -25.5F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(10, 172).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(-17.6F, -30.45F, -25.5F, -1.5708F, 0.2618F, 0.0F));
        trim.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(15, 172).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(-17.6F, -30.45F, -25.5F, -1.5708F, 0.7854F, 0.0F));
        trim.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(20, 172).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(-17.6F, -30.45F, -25.5F, -1.5708F, 1.309F, 0.0F));
        trim.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(25, 172).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(-17.6F, -30.45F, -25.5F, 1.5708F, 1.309F, 3.1416F));
        trim.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(30, 172).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(-17.6F, -30.45F, -25.5F, 1.5708F, 0.7854F, 3.1416F));
        trim.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(35, 172).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(-17.6F, -30.45F, -25.5F, 1.5708F, 0.2618F, 3.1416F));
        trim.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(40, 172).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(-17.6F, -30.45F, -25.5F, 1.5708F, -0.2618F, -3.1416F));
        trim.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(45, 172).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(-17.6F, -30.45F, -25.5F, 1.5708F, -0.7854F, -3.1416F));
        trim.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(50, 172).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(-17.6F, -30.45F, -25.5F, 1.5708F, -1.309F, -3.1416F));
        trim.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(55, 172).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(-17.6F, -30.45F, -25.5F, -1.5708F, -1.309F, 0.0F));
        trim.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(60, 172).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(-17.6F, -30.45F, -25.5F, -1.5708F, -0.7854F, 0.0F));
        trim.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(65, 172).addBox(-0.7503F, -2.8F, -0.35F, 1.5005F, 2.8F, 0.7F, D), PartPose.offsetAndRotation(-17.6F, -30.45F, -25.5F, -1.5708F, -0.2618F, 0.0F));
        trim.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(163, 134).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -30.1F, -25.5F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(175, 134).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -30.8F, -25.5F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(298, 190).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-18.7F, -15.0F, 12.2F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(303, 190).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-18.7F, -65.0F, 12.2F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(156, 160).addBox(-8.84F, -1.7F, -0.7042F, 17.68F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(-18.7F, -44.64F, 12.2F, -1.1781F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(195, 160).addBox(-8.84F, -1.7F, -0.7042F, 17.68F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(-18.7F, -44.64F, 12.2F, -0.3927F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(234, 160).addBox(-8.84F, -1.7F, -0.7042F, 17.68F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(-18.7F, -44.64F, 12.2F, 0.3927F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(273, 160).addBox(-8.84F, -1.7F, -0.7042F, 17.68F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(-18.7F, -44.64F, 12.2F, 1.1781F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(312, 160).addBox(-8.84F, -1.7F, -0.7042F, 17.68F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(-18.7F, -44.64F, 12.2F, 1.9635F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(351, 160).addBox(-8.84F, -1.7F, -0.7042F, 17.68F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(-18.7F, -44.64F, 12.2F, 2.7489F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(390, 163).addBox(-8.84F, -1.7F, -0.7042F, 17.68F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(-18.7F, -44.64F, 12.2F, -2.7489F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(429, 163).addBox(-8.84F, -1.7F, -0.7042F, 17.68F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(-18.7F, -44.64F, 12.2F, -1.9635F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(200, 168).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-18.7F, -35.8F, 12.2F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(208, 168).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-18.7F, -53.48F, 12.2F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(308, 190).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-18.7F, -64.8059F, 12.1516F, 1.3265F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(313, 190).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-18.7F, -66.9406F, 12.6838F, -1.8151F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(117, 115).addBox(-8.5F, -4.2F, -1.1254F, 17.0F, 4.2F, 2.2508F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -10.1F, 1.309F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(156, 115).addBox(-8.5F, -4.2F, -1.1254F, 17.0F, 4.2F, 2.2508F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -10.1F, 1.8326F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(195, 115).addBox(-8.5F, -4.2F, -1.1254F, 17.0F, 4.2F, 2.2508F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -10.1F, 2.3562F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(234, 115).addBox(-8.5F, -4.2F, -1.1254F, 17.0F, 4.2F, 2.2508F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -10.1F, 2.8798F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(273, 115).addBox(-8.5F, -4.2F, -1.1254F, 17.0F, 4.2F, 2.2508F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -10.1F, -2.8798F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(312, 115).addBox(-8.5F, -4.2F, -1.1254F, 17.0F, 4.2F, 2.2508F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -10.1F, -2.3562F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(351, 115).addBox(-8.5F, -4.2F, -1.1254F, 17.0F, 4.2F, 2.2508F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -10.1F, -1.8326F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(390, 115).addBox(-8.5F, -4.2F, -1.1254F, 17.0F, 4.2F, 2.2508F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -10.1F, -1.309F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(429, 115).addBox(-8.5F, -4.2F, -1.1254F, 17.0F, 4.2F, 2.2508F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -10.1F, -0.7854F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(252, 83).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-13.8F, -9.8F, -1.6F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(24, 135).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -15.7667F, 0.0F, 0.0F, 1.8326F));
        trim.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(31, 135).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -15.7667F, 0.0F, 0.0F, 2.3562F));
        trim.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(38, 135).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -15.7667F, 0.0F, 0.0F, 2.8798F));
        trim.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(45, 135).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -15.7667F, 0.0F, 0.0F, -2.8798F));
        trim.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(52, 135).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -15.7667F, 0.0F, 0.0F, -2.3562F));
        trim.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(59, 135).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -15.7667F, 0.0F, 0.0F, -1.8326F));
        trim.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(66, 135).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -15.7667F, 0.0F, 0.0F, -1.309F));
        trim.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(73, 135).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -15.7667F, 0.0F, 0.0F, -0.7854F));
        trim.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(288, 83).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-13.8F, -9.8F, -15.3667F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(108, 135).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -10.1F, 0.0F, 0.0F, 1.8326F));
        trim.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(115, 135).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -10.1F, 0.0F, 0.0F, 2.3562F));
        trim.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(122, 135).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -10.1F, 0.0F, 0.0F, 2.8798F));
        trim.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(129, 135).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -10.1F, 0.0F, 0.0F, -2.8798F));
        trim.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(0, 140).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -10.1F, 0.0F, 0.0F, -2.3562F));
        trim.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(7, 140).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -10.1F, 0.0F, 0.0F, -1.8326F));
        trim.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(14, 140).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -10.1F, 0.0F, 0.0F, -1.309F));
        trim.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(136, 140).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -10.1F, 0.0F, 0.0F, -0.7854F));
        trim.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(324, 83).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-13.8F, -9.8F, -9.7F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(150, 140).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -4.4333F, 0.0F, 0.0F, 0.2618F));
        trim.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(171, 140).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -4.4333F, 0.0F, 0.0F, 1.8326F));
        trim.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(178, 140).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -4.4333F, 0.0F, 0.0F, 2.3562F));
        trim.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(185, 140).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -4.4333F, 0.0F, 0.0F, 2.8798F));
        trim.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(192, 140).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -4.4333F, 0.0F, 0.0F, -2.8798F));
        trim.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(199, 140).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -4.4333F, 0.0F, 0.0F, -2.3562F));
        trim.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(206, 140).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -4.4333F, 0.0F, 0.0F, -1.8326F));
        trim.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(213, 140).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -4.4333F, 0.0F, 0.0F, -1.309F));
        trim.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(220, 140).addBox(-1.1656F, -4.35F, -0.4F, 2.3312F, 4.35F, 0.8F, D), PartPose.offsetAndRotation(-13.8F, -9.8F, -4.4333F, 0.0F, 0.0F, -0.7854F));
        trim.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(360, 83).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-13.8F, -9.8F, -4.0333F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(37, 201).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-5.4F, -51.4F, -9.4F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(323, 190).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-5.4F, -51.4F, -17.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(131, 122).addBox(-2.2169F, -3.0F, -10.0F, 4.4339F, 6.0F, 0.2F, NSWDU), PartPose.offsetAndRotation(15.0F, -8.0F, -34.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(131, 122).addBox(-2.2169F, -3.0F, -10.0F, 4.4339F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(15.0F, -8.0F, -34.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(131, 122).addBox(-2.2169F, -3.0F, -10.0F, 4.4339F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(15.0F, -8.0F, -34.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(131, 122).addBox(-2.2169F, -3.0F, -10.0F, 4.4339F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(15.0F, -8.0F, -34.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(131, 122).addBox(-2.2169F, -3.0F, -10.0F, 4.4339F, 6.0F, 0.2F, SDU), PartPose.offsetAndRotation(15.0F, -8.0F, -34.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(131, 122).addBox(-2.2169F, -3.0F, -10.0F, 4.4339F, 6.0F, 0.2F, SDU), PartPose.offsetAndRotation(15.0F, -8.0F, -34.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(131, 122).addBox(-2.2169F, -3.0F, -10.0F, 4.4339F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(15.0F, -8.0F, -34.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(131, 122).addBox(-2.2169F, -3.0F, -10.0F, 4.4339F, 6.0F, 0.2F, NSEDU), PartPose.offsetAndRotation(15.0F, -8.0F, -34.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(215, 0).addBox(-9.8F, -9.8F, 0.0F, 19.6F, 19.6F, 0.0F, N), PartPose.offsetAndRotation(12.0F, -8.0F, -34.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(131, 122).addBox(-2.2169F, -3.0F, -10.0F, 4.4339F, 6.0F, 0.2F, NSWDU), PartPose.offsetAndRotation(-15.0F, -8.0F, -34.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(131, 122).addBox(-2.2169F, -3.0F, -10.0F, 4.4339F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-15.0F, -8.0F, -34.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(131, 122).addBox(-2.2169F, -3.0F, -10.0F, 4.4339F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-15.0F, -8.0F, -34.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(131, 122).addBox(-2.2169F, -3.0F, -10.0F, 4.4339F, 6.0F, 0.2F, SDU), PartPose.offsetAndRotation(-15.0F, -8.0F, -34.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(131, 122).addBox(-2.2169F, -3.0F, -10.0F, 4.4339F, 6.0F, 0.2F, SDU), PartPose.offsetAndRotation(-15.0F, -8.0F, -34.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(131, 122).addBox(-2.2169F, -3.0F, -10.0F, 4.4339F, 6.0F, 0.2F, SDU), PartPose.offsetAndRotation(-15.0F, -8.0F, -34.0F, -3.1416F, -0.9163F, 1.5708F));
    }

    private static void trim3(PartDefinition root) {
        PartDefinition trim = root.getChild("trim");
        trim.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(131, 122).addBox(-2.2169F, -3.0F, -10.0F, 4.4339F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-15.0F, -8.0F, -34.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(131, 122).addBox(-2.2169F, -3.0F, -10.0F, 4.4339F, 6.0F, 0.2F, NSEDU), PartPose.offsetAndRotation(-15.0F, -8.0F, -34.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(255, 0).addBox(-9.8F, -9.8F, 0.0F, 19.6F, 19.6F, 0.0F, N), PartPose.offsetAndRotation(-12.0F, -8.0F, -34.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(101, 90).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSWDU), PartPose.offsetAndRotation(14.1F, -8.0F, 24.0F, 0.0F, -0.4072F, -1.5708F));
        trim.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(459, 91).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(14.1F, -8.0F, 24.0F, 0.0F, -0.6981F, -1.5708F));
        trim.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(466, 91).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(14.1F, -8.0F, 24.0F, 0.0F, -0.989F, -1.5708F));
        trim.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(473, 91).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(14.1F, -8.0F, 24.0F, 0.0F, -1.2799F, -1.5708F));
        trim.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(480, 91).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(14.1F, -8.0F, 24.0F, -1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(487, 91).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(14.1F, -8.0F, 24.0F, -3.1416F, -1.2799F, 1.5708F));
        trim.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(494, 91).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(14.1F, -8.0F, 24.0F, -3.1416F, -0.989F, 1.5708F));
        trim.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(501, 91).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(14.1F, -8.0F, 24.0F, -3.1416F, -0.6981F, 1.5708F));
        trim.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(0, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSEDU), PartPose.offsetAndRotation(14.1F, -8.0F, 24.0F, -3.1416F, -0.4072F, 1.5708F));
        trim.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(7, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSWDU), PartPose.offsetAndRotation(-14.1F, -8.0F, 24.0F, 0.0F, -0.4072F, -1.5708F));
        trim.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(14, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(-14.1F, -8.0F, 24.0F, 0.0F, -0.6981F, -1.5708F));
        trim.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(21, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(-14.1F, -8.0F, 24.0F, 0.0F, -0.989F, -1.5708F));
        trim.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(28, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(-14.1F, -8.0F, 24.0F, 0.0F, -1.2799F, -1.5708F));
        trim.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(108, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(-14.1F, -8.0F, 24.0F, -1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(115, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(-14.1F, -8.0F, 24.0F, -3.1416F, -1.2799F, 1.5708F));
        trim.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(122, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(-14.1F, -8.0F, 24.0F, -3.1416F, -0.989F, 1.5708F));
        trim.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(129, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(-14.1F, -8.0F, 24.0F, -3.1416F, -0.6981F, 1.5708F));
        trim.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(136, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSEDU), PartPose.offsetAndRotation(-14.1F, -8.0F, 24.0F, -3.1416F, -0.4072F, 1.5708F));
        trim.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(143, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSWDU), PartPose.offsetAndRotation(14.1F, -8.0F, 40.0F, 0.0F, -0.4072F, -1.5708F));
        trim.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(150, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(14.1F, -8.0F, 40.0F, 0.0F, -0.6981F, -1.5708F));
        trim.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(157, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(14.1F, -8.0F, 40.0F, 0.0F, -0.989F, -1.5708F));
        trim.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(164, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(14.1F, -8.0F, 40.0F, 0.0F, -1.2799F, -1.5708F));
        trim.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(171, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(14.1F, -8.0F, 40.0F, -1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(178, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(14.1F, -8.0F, 40.0F, -3.1416F, -1.2799F, 1.5708F));
        trim.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(185, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(14.1F, -8.0F, 40.0F, -3.1416F, -0.989F, 1.5708F));
        trim.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(192, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(14.1F, -8.0F, 40.0F, -3.1416F, -0.6981F, 1.5708F));
        trim.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(199, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSEDU), PartPose.offsetAndRotation(14.1F, -8.0F, 40.0F, -3.1416F, -0.4072F, 1.5708F));
        trim.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(206, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSWDU), PartPose.offsetAndRotation(-14.1F, -8.0F, 40.0F, 0.0F, -0.4072F, -1.5708F));
        trim.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(213, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(-14.1F, -8.0F, 40.0F, 0.0F, -0.6981F, -1.5708F));
        trim.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(220, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(-14.1F, -8.0F, 40.0F, 0.0F, -0.989F, -1.5708F));
        trim.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(227, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(-14.1F, -8.0F, 40.0F, 0.0F, -1.2799F, -1.5708F));
        trim.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(234, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(-14.1F, -8.0F, 40.0F, -1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(241, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(-14.1F, -8.0F, 40.0F, -3.1416F, -1.2799F, 1.5708F));
        trim.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(248, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(-14.1F, -8.0F, 40.0F, -3.1416F, -0.989F, 1.5708F));
        trim.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(255, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSDU), PartPose.offsetAndRotation(-14.1F, -8.0F, 40.0F, -3.1416F, -0.6981F, 1.5708F));
        trim.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(262, 92).addBox(-1.4428F, -3.9F, -9.85F, 2.8856F, 7.8F, 0.5F, NSEDU), PartPose.offsetAndRotation(-14.1F, -8.0F, 40.0F, -3.1416F, -0.4072F, 1.5708F));
        trim.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(383, 167).addBox(-4.0F, -1.9647F, 0.0F, 8.0F, 3.9294F, 0.0F, N), PartPose.offsetAndRotation(8.5F, -14.7F, 32.0F, -0.2573F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(73, 151).addBox(-3.9F, -0.8F, -1.2F, 7.8F, 1.6F, 2.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.5F, -16.2F, 39.4F, -0.3142F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(399, 167).addBox(-4.0F, -1.9647F, 0.0F, 8.0F, 3.9294F, 0.0F, N), PartPose.offsetAndRotation(-8.5F, -14.7F, 32.0F, -0.2573F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(94, 151).addBox(-3.9F, -0.8F, -1.2F, 7.8F, 1.6F, 2.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.5F, -16.2F, 39.4F, -0.3142F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(220, 190).addBox(8.0F, -32.2F, -15.15F, 2.0F, 1.6F, 0.75F, SWED), PartPose.offsetAndRotation(0.0F, -9.1967F, 11.8836F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(434, 82).addBox(-4.2F, -3.35F, -0.7F, 8.4F, 6.7F, 1.4F, NWD), PartPose.offsetAndRotation(9.0F, -24.1F, -13.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(127, 21).addBox(4.9F, -37.0F, -10.7F, 8.2F, 12.6F, 1.4F, NSWED)
            .texOffs(0, 50).addBox(12.3F, -35.0F, -11.5F, 1.0F, 9.4F, 2.0F, NWED)
            .texOffs(193, 50).addBox(4.7F, -35.0F, -11.5F, 1.0F, 9.4F, 2.0F, NWED)
            .texOffs(192, 151).addBox(6.9F, -41.3F, -10.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE)
            .texOffs(488, 32).addBox(-13.1F, -37.0F, -10.7F, 8.2F, 12.6F, 1.4F, NSWED)
            .texOffs(499, 60).addBox(-5.7F, -35.0F, -11.5F, 1.0F, 9.4F, 2.0F, NSWED)
            .texOffs(505, 60).addBox(-13.3F, -35.0F, -11.5F, 1.0F, 9.4F, 2.0F, NWED)
            .texOffs(204, 151).addBox(-11.1F, -41.3F, -10.9F, 4.2F, 2.7F, 1.5F, NWEDU), PartPose.offsetAndRotation(0.0F, 1.5875F, -5.2959F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(73, 164).addBox(-4.0F, -0.2F, -1.6F, 8.0F, 0.4F, 3.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(8.0F, -45.2F, -18.0F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(474, 82).addBox(-4.2F, -3.35F, -0.7F, 8.4F, 6.7F, 1.4F, NEDU), PartPose.offsetAndRotation(-9.0F, -24.1F, -13.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(96, 164).addBox(-4.0F, -0.2F, -1.6F, 8.0F, 0.4F, 3.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(-8.0F, -45.2F, -18.0F, -0.2094F, 0.0F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(401, 0).addBox(-0.5F, -31.0F, -48.2F, 1.0F, 17.0F, 0.6F, NWEDU)
            .texOffs(248, 190).addBox(6.9F, -5.6F, -53.0F, 1.0F, 0.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(435, 199).addBox(6.9F, -4.8F, -53.0F, 1.0F, 0.8F, 0.6F, NSWEU)
            .texOffs(312, 168).addBox(12.7F, -27.4F, -25.4F, 1.3F, 1.6F, 1.4F, NWEDU)
            .texOffs(21, 190).addBox(16.4F, -31.8F, 11.6F, 2.0F, 0.8F, 1.2F, NSWDU)
            .texOffs(28, 190).addBox(16.4F, -53.4F, 11.6F, 2.0F, 0.8F, 1.2F, NSWDU)
            .texOffs(479, 199).addBox(16.6F, -19.0F, -3.6F, 1.2F, 0.8F, 0.8F, CubeDeformation.NONE)
            .texOffs(483, 199).addBox(16.6F, -38.4F, -3.6F, 1.2F, 0.8F, 0.8F, NSEDU)
            .texOffs(443, 190).addBox(5.0F, -51.2F, -14.0F, 0.8F, 1.8F, 1.0F, NSWE)
            .texOffs(293, 190).addBox(-7.9F, -5.6F, -53.0F, 1.0F, 0.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(487, 199).addBox(-7.9F, -4.8F, -53.0F, 1.0F, 0.8F, 0.6F, NSWEU)
            .texOffs(318, 168).addBox(-14.3F, -27.4F, -25.4F, 1.3F, 1.6F, 1.4F, CubeDeformation.NONE)
            .texOffs(91, 190).addBox(-18.4F, -31.8F, 11.6F, 2.0F, 0.8F, 1.2F, NSEDU)
            .texOffs(98, 190).addBox(-18.4F, -53.4F, 11.6F, 2.0F, 0.8F, 1.2F, NSEDU)
            .texOffs(20, 201).addBox(-17.8F, -19.0F, -3.6F, 1.2F, 0.8F, 0.8F, CubeDeformation.NONE)
            .texOffs(24, 201).addBox(-17.8F, -38.4F, -3.6F, 1.2F, 0.8F, 0.8F, NSWDU)
            .texOffs(507, 190).addBox(-5.8F, -51.2F, -14.0F, 0.8F, 1.8F, 1.0F, NSWE)
            .texOffs(362, 193).addBox(-14.2F, -33.4F, -23.0F, 28.4F, 0.45F, 1.2F, NWEDU)
            .texOffs(51, 199).addBox(9.8F, -3.2F, 50.45F, 8.0F, 1.4F, 0.25F, SWEDU)
            .texOffs(68, 199).addBox(-17.8F, -3.2F, 50.45F, 8.0F, 1.4F, 0.25F, SWEDU)
            .texOffs(8, 193).addBox(11.9F, -11.2F, 49.5F, 1.4F, 2.2F, 0.6F, NEDU)
            .texOffs(12, 193).addBox(-13.3F, -11.2F, 49.5F, 1.4F, 2.2F, 0.6F, NWDU)
            .texOffs(127, 201).addBox(-15.8F, -33.4F, -18.1F, 31.6F, 0.4F, 0.22F, SD)
            .texOffs(397, 199).addBox(13.3F, -33.15F, -18.1F, 2.2F, 1.1F, 0.35F, SWD)
            .texOffs(403, 199).addBox(-15.5F, -33.15F, -18.1F, 2.2F, 1.1F, 0.35F, SED)
            .texOffs(409, 199).addBox(-4.7F, -33.15F, -18.1F, 2.2F, 1.1F, 0.35F, SWED)
            .texOffs(189, 199).addBox(-11.6F, -31.5F, -18.9F, 5.2F, 1.2F, 0.3F, SWE)
            .texOffs(373, 190).addBox(-15.6F, -25.5F, -14.8F, 0.5F, 0.5F, 1.6F, SED)
            .texOffs(378, 190).addBox(15.1F, -25.5F, -14.8F, 0.5F, 0.5F, 1.6F, SWD), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(150, 197).addBox(-5.5193F, -0.56F, -0.36F, 11.0386F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(16.0855F, -40.2633F, -17.821F, -1.5708F, 0.0725F, 1.5292F));
        trim_detail.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(174, 197).addBox(-5.5193F, -0.56F, -0.36F, 11.0386F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-16.0855F, -40.2633F, -17.821F, -1.5708F, 0.0725F, 1.6124F));
        trim_detail.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(220, 199).addBox(-1.6647F, -0.56F, -0.36F, 3.3295F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(16.2627F, -36.0105F, -6.8055F, 1.6203F, -0.9991F, -1.6124F));
        trim_detail.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(229, 199).addBox(-1.6648F, -0.56F, -0.36F, 3.3295F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-16.2627F, -36.0105F, -6.8055F, 1.5213F, -0.9991F, -1.5292F));
        trim_detail.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(16, 195).addBox(-7.2068F, -0.42F, -0.3F, 14.4135F, 0.84F, 0.6F, SWEDU), PartPose.offsetAndRotation(15.7047F, -40.275F, -20.85F, -1.5708F, 0.1673F, 1.5292F));
        trim_detail.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(47, 195).addBox(-7.2068F, -0.42F, -0.3F, 14.4135F, 0.84F, 0.6F, NWEDU), PartPose.offsetAndRotation(-15.7047F, -40.275F, -20.85F, -1.5708F, 0.1673F, 1.6124F));
        trim_detail.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(264, 195).addBox(-7.109F, -0.42F, -0.3F, 14.2179F, 0.84F, 0.6F, SDU), PartPose.offsetAndRotation(15.7047F, -40.275F, 14.65F, -1.5708F, -0.0281F, 1.5292F));
        trim_detail.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(294, 195).addBox(-7.109F, -0.42F, -0.3F, 14.2179F, 0.84F, 0.6F, NEDU), PartPose.offsetAndRotation(-15.7047F, -40.275F, 14.65F, -1.5708F, -0.0281F, 1.6124F));
        trim_detail.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(78, 195).addBox(-7.2068F, -0.24F, -0.5F, 14.4135F, 0.48F, 1.0F, NSEDU), PartPose.offsetAndRotation(15.1042F, -40.3F, -21.2F, -1.5708F, 0.1673F, 1.5292F));
        trim_detail.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(140, 195).addBox(-7.2067F, -0.24F, -0.5F, 14.4135F, 0.48F, 1.0F, NSEDU), PartPose.offsetAndRotation(-15.1042F, -40.3F, -21.2F, -1.5708F, 0.1673F, 1.6124F));
        trim_detail.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(202, 195).addBox(-7.109F, -0.24F, -0.5F, 14.2179F, 0.48F, 1.0F, NSEDU), PartPose.offsetAndRotation(15.1042F, -40.3F, 15.0F, -1.5708F, -0.0281F, 1.5292F));
        trim_detail.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(233, 195).addBox(-7.1089F, -0.24F, -0.5F, 14.2179F, 0.48F, 1.0F, NSEDU), PartPose.offsetAndRotation(-15.1042F, -40.3F, 15.0F, -1.5708F, -0.0281F, 1.6124F));
        trim_detail.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(16, 193).addBox(-17.85F, -0.28F, -0.28F, 35.7F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(16.6749F, -33.8042F, -2.95F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(89, 193).addBox(-17.85F, -0.28F, -0.28F, 35.7F, 0.56F, 0.56F, NWEDU), PartPose.offsetAndRotation(-16.6749F, -33.8042F, -2.95F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(508, 0).addBox(-0.4F, -14.0F, -0.3F, 0.8F, 13.4F, 0.6F, NSWED), PartPose.offsetAndRotation(0.0F, -33.2F, -22.4F, 0.1676F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(200, 199).addBox(-45.2F, -34.6F, -0.5F, 3.6F, 1.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(219, 197).addBox(-42.0F, -27.2F, -13.65F, 8.0F, 0.8F, 0.6F, CubeDeformation.NONE)
            .texOffs(85, 199).addBox(-41.0F, -25.7F, -13.65F, 7.0F, 0.8F, 0.6F, CubeDeformation.NONE)
            .texOffs(149, 199).addBox(-40.0F, -24.2F, -13.65F, 6.0F, 0.8F, 0.6F, CubeDeformation.NONE)
            .texOffs(415, 199).addBox(5.6F, -10.6F, -17.9F, 1.8F, 1.2F, 0.6F, NWEDU)
            .texOffs(237, 197).addBox(-42.0F, -27.2F, 13.05F, 8.0F, 0.8F, 0.6F, CubeDeformation.NONE)
            .texOffs(101, 199).addBox(-41.0F, -25.7F, 13.05F, 7.0F, 0.8F, 0.6F, CubeDeformation.NONE)
            .texOffs(163, 199).addBox(-40.0F, -24.2F, 13.05F, 6.0F, 0.8F, 0.6F, CubeDeformation.NONE)
            .texOffs(420, 199).addBox(5.6F, -10.6F, 17.5F, 1.8F, 1.2F, 0.6F, SWEDU)
            .texOffs(425, 199).addBox(-8.6F, -30.55F, -16.87F, 2.2F, 1.1F, 0.08F, N)
            .texOffs(505, 201).addBox(-8.8F, -30.45F, -17.4F, 2.8F, 0.5F, 0.45F, NWEDU)
            .texOffs(430, 199).addBox(-8.6F, -30.55F, 16.83F, 2.2F, 1.1F, 0.08F, S)
            .texOffs(101, 202).addBox(-8.8F, -30.45F, 16.95F, 2.8F, 0.5F, 0.45F, SWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(470, 187).addBox(-1.3F, -0.7F, -0.35F, 2.6F, 1.4F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -35.1F, -42.7F, -1.5708F, -1.1519F, 1.5708F));
        trim_detail.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(16.95F, -15.4F, -47.3F, 0.0F, 0.0F, 0.3142F));
        trim_detail.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(16.95F, -15.4F, -47.3F, 0.0F, 0.0F, 0.9425F));
        trim_detail.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(16.95F, -15.4F, -47.3F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(16.95F, -15.4F, -47.3F, 0.0F, 0.0F, 2.1991F));
        trim_detail.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(16.95F, -15.4F, -47.3F, 0.0F, 0.0F, 2.8274F));
        trim_detail.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(16.95F, -15.4F, -47.3F, 0.0F, 0.0F, -2.8274F));
        trim_detail.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(16.95F, -15.4F, -47.3F, 0.0F, 0.0F, -2.1991F));
        trim_detail.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NU), PartPose.offsetAndRotation(16.95F, -15.4F, -47.3F, 0.0F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(16.95F, -15.4F, -47.3F, 0.0F, 0.0F, -0.9425F));
        trim_detail.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(16.95F, -15.4F, -47.3F, 0.0F, 0.0F, -0.3142F));
        trim_detail.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(14.25F, -15.4F, -47.3F, 0.0F, 0.0F, 0.3142F));
        trim_detail.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(14.25F, -15.4F, -47.3F, 0.0F, 0.0F, 0.9425F));
        trim_detail.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NU), PartPose.offsetAndRotation(14.25F, -15.4F, -47.3F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(14.25F, -15.4F, -47.3F, 0.0F, 0.0F, 2.1991F));
        trim_detail.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(14.25F, -15.4F, -47.3F, 0.0F, 0.0F, 2.8274F));
        trim_detail.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(14.25F, -15.4F, -47.3F, 0.0F, 0.0F, -2.8274F));
        trim_detail.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(14.25F, -15.4F, -47.3F, 0.0F, 0.0F, -2.1991F));
        trim_detail.addOrReplaceChild("r485", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(14.25F, -15.4F, -47.3F, 0.0F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r486", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(14.25F, -15.4F, -47.3F, 0.0F, 0.0F, -0.9425F));
        trim_detail.addOrReplaceChild("r487", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(14.25F, -15.4F, -47.3F, 0.0F, 0.0F, -0.3142F));
        trim_detail.addOrReplaceChild("r488", CubeListBuilder.create()
            .texOffs(122, 202).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(11.6F, -8.9F, -52.3F, 0.0F, 0.0F, 0.3142F));
        trim_detail.addOrReplaceChild("r489", CubeListBuilder.create()
            .texOffs(122, 202).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(11.6F, -8.9F, -52.3F, 0.0F, 0.0F, 0.9425F));
        trim_detail.addOrReplaceChild("r490", CubeListBuilder.create()
            .texOffs(122, 202).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(11.6F, -8.9F, -52.3F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r491", CubeListBuilder.create()
            .texOffs(122, 202).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(11.6F, -8.9F, -52.3F, 0.0F, 0.0F, 2.1991F));
        trim_detail.addOrReplaceChild("r492", CubeListBuilder.create()
            .texOffs(122, 202).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(11.6F, -8.9F, -52.3F, 0.0F, 0.0F, 2.8274F));
        trim_detail.addOrReplaceChild("r493", CubeListBuilder.create()
            .texOffs(122, 202).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(11.6F, -8.9F, -52.3F, 0.0F, 0.0F, -2.8274F));
        trim_detail.addOrReplaceChild("r494", CubeListBuilder.create()
            .texOffs(122, 202).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(11.6F, -8.9F, -52.3F, 0.0F, 0.0F, -2.1991F));
        trim_detail.addOrReplaceChild("r495", CubeListBuilder.create()
            .texOffs(122, 202).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(11.6F, -8.9F, -52.3F, 0.0F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r496", CubeListBuilder.create()
            .texOffs(122, 202).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(11.6F, -8.9F, -52.3F, 0.0F, 0.0F, -0.9425F));
        trim_detail.addOrReplaceChild("r497", CubeListBuilder.create()
            .texOffs(122, 202).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(11.6F, -8.9F, -52.3F, 0.0F, 0.0F, -0.3142F));
        trim_detail.addOrReplaceChild("r498", CubeListBuilder.create()
            .texOffs(383, 190).addBox(-0.4823F, -1.8F, -0.5F, 0.9646F, 1.8F, 1.0F, D), PartPose.offsetAndRotation(17.6F, -35.7F, -25.5F, -1.5708F, 0.2618F, 0.0F));
        trim_detail.addOrReplaceChild("r499", CubeListBuilder.create()
            .texOffs(387, 190).addBox(-0.4823F, -1.8F, -0.5F, 0.9646F, 1.8F, 1.0F, D), PartPose.offsetAndRotation(17.6F, -35.7F, -25.5F, -1.5708F, 0.7854F, 0.0F));
        trim_detail.addOrReplaceChild("r500", CubeListBuilder.create()
            .texOffs(391, 190).addBox(-0.4823F, -1.8F, -0.5F, 0.9646F, 1.8F, 1.0F, D), PartPose.offsetAndRotation(17.6F, -35.7F, -25.5F, -1.5708F, 1.309F, 0.0F));
        trim_detail.addOrReplaceChild("r501", CubeListBuilder.create()
            .texOffs(395, 190).addBox(-0.4823F, -1.8F, -0.5F, 0.9646F, 1.8F, 1.0F, D), PartPose.offsetAndRotation(17.6F, -35.7F, -25.5F, 1.5708F, 1.309F, 3.1416F));
        trim_detail.addOrReplaceChild("r502", CubeListBuilder.create()
            .texOffs(399, 190).addBox(-0.4823F, -1.8F, -0.5F, 0.9646F, 1.8F, 1.0F, D), PartPose.offsetAndRotation(17.6F, -35.7F, -25.5F, 1.5708F, 0.7854F, 3.1416F));
        trim_detail.addOrReplaceChild("r503", CubeListBuilder.create()
            .texOffs(403, 190).addBox(-0.4823F, -1.8F, -0.5F, 0.9646F, 1.8F, 1.0F, D), PartPose.offsetAndRotation(17.6F, -35.7F, -25.5F, 1.5708F, 0.2618F, 3.1416F));
        trim_detail.addOrReplaceChild("r504", CubeListBuilder.create()
            .texOffs(407, 190).addBox(-0.4823F, -1.8F, -0.5F, 0.9646F, 1.8F, 1.0F, D), PartPose.offsetAndRotation(17.6F, -35.7F, -25.5F, 1.5708F, -0.2618F, -3.1416F));
        trim_detail.addOrReplaceChild("r505", CubeListBuilder.create()
            .texOffs(411, 190).addBox(-0.4823F, -1.8F, -0.5F, 0.9646F, 1.8F, 1.0F, D), PartPose.offsetAndRotation(17.6F, -35.7F, -25.5F, 1.5708F, -0.7854F, -3.1416F));
        trim_detail.addOrReplaceChild("r506", CubeListBuilder.create()
            .texOffs(415, 190).addBox(-0.4823F, -1.8F, -0.5F, 0.9646F, 1.8F, 1.0F, D), PartPose.offsetAndRotation(17.6F, -35.7F, -25.5F, 1.5708F, -1.309F, -3.1416F));
        trim_detail.addOrReplaceChild("r507", CubeListBuilder.create()
            .texOffs(419, 190).addBox(-0.4823F, -1.8F, -0.5F, 0.9646F, 1.8F, 1.0F, D), PartPose.offsetAndRotation(17.6F, -35.7F, -25.5F, -1.5708F, -1.309F, 0.0F));
        trim_detail.addOrReplaceChild("r508", CubeListBuilder.create()
            .texOffs(423, 190).addBox(-0.4823F, -1.8F, -0.5F, 0.9646F, 1.8F, 1.0F, D), PartPose.offsetAndRotation(17.6F, -35.7F, -25.5F, -1.5708F, -0.7854F, 0.0F));
        trim_detail.addOrReplaceChild("r509", CubeListBuilder.create()
            .texOffs(427, 190).addBox(-0.4823F, -1.8F, -0.5F, 0.9646F, 1.8F, 1.0F, D), PartPose.offsetAndRotation(17.6F, -35.7F, -25.5F, -1.5708F, -0.2618F, 0.0F));
        trim_detail.addOrReplaceChild("r510", CubeListBuilder.create()
            .texOffs(242, 172).addBox(-25.0F, -1.1F, -0.4556F, 50.0F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(18.7F, -40.0F, 12.2F, -1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r511", CubeListBuilder.create()
            .texOffs(87, 175).addBox(-25.0F, -1.1F, -0.4556F, 50.0F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(18.7F, -40.0F, 12.2F, -0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r512", CubeListBuilder.create()
            .texOffs(189, 175).addBox(-25.0F, -1.1F, -0.4556F, 50.0F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(18.7F, -40.0F, 12.2F, 0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r513", CubeListBuilder.create()
            .texOffs(291, 175).addBox(-25.0F, -1.1F, -0.4556F, 50.0F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(18.7F, -40.0F, 12.2F, 1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r514", CubeListBuilder.create()
            .texOffs(393, 175).addBox(-25.0F, -1.1F, -0.4556F, 50.0F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(18.7F, -40.0F, 12.2F, 1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r515", CubeListBuilder.create()
            .texOffs(0, 178).addBox(-25.0F, -1.1F, -0.4556F, 50.0F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(18.7F, -40.0F, 12.2F, 2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r516", CubeListBuilder.create()
            .texOffs(102, 178).addBox(-25.0F, -1.1F, -0.4556F, 50.0F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(18.7F, -40.0F, 12.2F, -2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r517", CubeListBuilder.create()
            .texOffs(204, 178).addBox(-25.0F, -1.1F, -0.4556F, 50.0F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(18.7F, -40.0F, 12.2F, -1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r518", CubeListBuilder.create()
            .texOffs(477, 187).addBox(-1.1F, -1.2F, -0.497F, 2.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(18.7F, -65.8733F, 12.4177F, -1.1781F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r519", CubeListBuilder.create()
            .texOffs(484, 187).addBox(-1.1F, -1.2F, -0.497F, 2.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(18.7F, -65.8733F, 12.4177F, -0.3927F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r520", CubeListBuilder.create()
            .texOffs(491, 187).addBox(-1.1F, -1.2F, -0.497F, 2.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(18.7F, -65.8733F, 12.4177F, 0.3927F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r521", CubeListBuilder.create()
            .texOffs(498, 187).addBox(-1.1F, -1.2F, -0.497F, 2.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(18.7F, -65.8733F, 12.4177F, 1.1781F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r522", CubeListBuilder.create()
            .texOffs(505, 187).addBox(-1.1F, -1.2F, -0.497F, 2.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(18.7F, -65.8733F, 12.4177F, 1.9635F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r523", CubeListBuilder.create()
            .texOffs(0, 190).addBox(-1.1F, -1.2F, -0.497F, 2.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(18.7F, -65.8733F, 12.4177F, 2.7489F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r524", CubeListBuilder.create()
            .texOffs(7, 190).addBox(-1.1F, -1.2F, -0.497F, 2.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(18.7F, -65.8733F, 12.4177F, -2.7489F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r525", CubeListBuilder.create()
            .texOffs(14, 190).addBox(-1.1F, -1.2F, -0.497F, 2.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(18.7F, -65.8733F, 12.4177F, -1.9635F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r526", CubeListBuilder.create()
            .texOffs(355, 199).addBox(18.04F, -67.08F, 11.54F, 1.32F, 0.28F, 1.32F, CubeDeformation.NONE)
            .texOffs(367, 199).addBox(-19.36F, -67.08F, 11.54F, 1.32F, 0.28F, 1.32F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -4.8822F, -15.3625F, -0.2443F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r527", CubeListBuilder.create()
            .texOffs(422, 193).addBox(-9.7F, -0.32F, -0.32F, 19.4F, 0.64F, 0.64F, CubeDeformation.NONE), PartPose.offsetAndRotation(17.6F, -28.3F, -3.2F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r528", CubeListBuilder.create()
            .texOffs(289, 197).addBox(-3.8F, -0.55F, -0.2278F, 7.6F, 0.55F, 0.4556F, D), PartPose.offsetAndRotation(5.4F, -51.4F, -13.2F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r529", CubeListBuilder.create()
            .texOffs(306, 197).addBox(-3.8F, -0.55F, -0.2278F, 7.6F, 0.55F, 0.4556F, D), PartPose.offsetAndRotation(5.4F, -51.4F, -13.2F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r530", CubeListBuilder.create()
            .texOffs(323, 197).addBox(-3.8F, -0.55F, -0.2278F, 7.6F, 0.55F, 0.4556F, D), PartPose.offsetAndRotation(5.4F, -51.4F, -13.2F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r531", CubeListBuilder.create()
            .texOffs(340, 197).addBox(-3.8F, -0.55F, -0.2278F, 7.6F, 0.55F, 0.4556F, D), PartPose.offsetAndRotation(5.4F, -51.4F, -13.2F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r532", CubeListBuilder.create()
            .texOffs(357, 197).addBox(-3.8F, -0.55F, -0.2278F, 7.6F, 0.55F, 0.4556F, D), PartPose.offsetAndRotation(5.4F, -51.4F, -13.2F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r533", CubeListBuilder.create()
            .texOffs(374, 197).addBox(-3.8F, -0.55F, -0.2278F, 7.6F, 0.55F, 0.4556F, D), PartPose.offsetAndRotation(5.4F, -51.4F, -13.2F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r534", CubeListBuilder.create()
            .texOffs(391, 197).addBox(-3.8F, -0.55F, -0.2278F, 7.6F, 0.55F, 0.4556F, D), PartPose.offsetAndRotation(5.4F, -51.4F, -13.2F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r535", CubeListBuilder.create()
            .texOffs(408, 197).addBox(-3.8F, -0.55F, -0.2278F, 7.6F, 0.55F, 0.4556F, D), PartPose.offsetAndRotation(5.4F, -51.4F, -13.2F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r536", CubeListBuilder.create()
            .texOffs(118, 190).addBox(-0.4971F, -1.2F, -0.8F, 0.9941F, 1.2F, 1.6F, D), PartPose.offsetAndRotation(5.4F, -51.4F, -17.8F, 0.0F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r537", CubeListBuilder.create()
            .texOffs(124, 190).addBox(-0.4971F, -1.2F, -0.8F, 0.9941F, 1.2F, 1.6F, D), PartPose.offsetAndRotation(5.4F, -51.4F, -17.8F, 0.0F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r538", CubeListBuilder.create()
            .texOffs(130, 190).addBox(-0.4971F, -1.2F, -0.8F, 0.9941F, 1.2F, 1.6F, D), PartPose.offsetAndRotation(5.4F, -51.4F, -17.8F, 0.0F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r539", CubeListBuilder.create()
            .texOffs(136, 190).addBox(-0.4971F, -1.2F, -0.8F, 0.9941F, 1.2F, 1.6F, D), PartPose.offsetAndRotation(5.4F, -51.4F, -17.8F, 0.0F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r540", CubeListBuilder.create()
            .texOffs(142, 190).addBox(-0.4971F, -1.2F, -0.8F, 0.9941F, 1.2F, 1.6F, D), PartPose.offsetAndRotation(5.4F, -51.4F, -17.8F, 0.0F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r541", CubeListBuilder.create()
            .texOffs(148, 190).addBox(-0.4971F, -1.2F, -0.8F, 0.9941F, 1.2F, 1.6F, D), PartPose.offsetAndRotation(5.4F, -51.4F, -17.8F, 0.0F, 0.0F, -1.9635F));
    }

    private static void trim4(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r542", CubeListBuilder.create()
            .texOffs(154, 190).addBox(-0.4971F, -1.2F, -0.8F, 0.9941F, 1.2F, 1.6F, D), PartPose.offsetAndRotation(5.4F, -51.4F, -17.8F, 0.0F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r543", CubeListBuilder.create()
            .texOffs(160, 190).addBox(-0.4971F, -1.2F, -0.8F, 0.9941F, 1.2F, 1.6F, D), PartPose.offsetAndRotation(5.4F, -51.4F, -17.8F, 0.0F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r544", CubeListBuilder.create()
            .texOffs(397, 201).addBox(-6.2394F, -0.16F, -0.16F, 12.4788F, 0.32F, 0.32F, CubeDeformation.NONE), PartPose.offsetAndRotation(15.4F, -53.8F, -18.3F, -1.5708F, 0.1124F, 1.5708F));
        trim_detail.addOrReplaceChild("r545", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-14.25F, -15.4F, -47.3F, 0.0F, 0.0F, 0.3142F));
        trim_detail.addOrReplaceChild("r546", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-14.25F, -15.4F, -47.3F, 0.0F, 0.0F, 0.9425F));
        trim_detail.addOrReplaceChild("r547", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-14.25F, -15.4F, -47.3F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r548", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-14.25F, -15.4F, -47.3F, 0.0F, 0.0F, 2.1991F));
        trim_detail.addOrReplaceChild("r549", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-14.25F, -15.4F, -47.3F, 0.0F, 0.0F, 2.8274F));
        trim_detail.addOrReplaceChild("r550", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-14.25F, -15.4F, -47.3F, 0.0F, 0.0F, -2.8274F));
        trim_detail.addOrReplaceChild("r551", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-14.25F, -15.4F, -47.3F, 0.0F, 0.0F, -2.1991F));
        trim_detail.addOrReplaceChild("r552", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NU), PartPose.offsetAndRotation(-14.25F, -15.4F, -47.3F, 0.0F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r553", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-14.25F, -15.4F, -47.3F, 0.0F, 0.0F, -0.9425F));
        trim_detail.addOrReplaceChild("r554", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-14.25F, -15.4F, -47.3F, 0.0F, 0.0F, -0.3142F));
        trim_detail.addOrReplaceChild("r555", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-16.95F, -15.4F, -47.3F, 0.0F, 0.0F, 0.3142F));
        trim_detail.addOrReplaceChild("r556", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-16.95F, -15.4F, -47.3F, 0.0F, 0.0F, 0.9425F));
        trim_detail.addOrReplaceChild("r557", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NU), PartPose.offsetAndRotation(-16.95F, -15.4F, -47.3F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r558", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-16.95F, -15.4F, -47.3F, 0.0F, 0.0F, 2.1991F));
        trim_detail.addOrReplaceChild("r559", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-16.95F, -15.4F, -47.3F, 0.0F, 0.0F, 2.8274F));
        trim_detail.addOrReplaceChild("r560", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-16.95F, -15.4F, -47.3F, 0.0F, 0.0F, -2.8274F));
        trim_detail.addOrReplaceChild("r561", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-16.95F, -15.4F, -47.3F, 0.0F, 0.0F, -2.1991F));
        trim_detail.addOrReplaceChild("r562", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-16.95F, -15.4F, -47.3F, 0.0F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r563", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-16.95F, -15.4F, -47.3F, 0.0F, 0.0F, -0.9425F));
        trim_detail.addOrReplaceChild("r564", CubeListBuilder.create()
            .texOffs(118, 202).addBox(-0.4711F, -1.45F, -0.3F, 0.9423F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-16.95F, -15.4F, -47.3F, 0.0F, 0.0F, -0.3142F));
        trim_detail.addOrReplaceChild("r565", CubeListBuilder.create()
            .texOffs(122, 202).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-11.6F, -8.9F, -52.3F, 0.0F, 0.0F, 0.3142F));
        trim_detail.addOrReplaceChild("r566", CubeListBuilder.create()
            .texOffs(122, 202).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-11.6F, -8.9F, -52.3F, 0.0F, 0.0F, 0.9425F));
        trim_detail.addOrReplaceChild("r567", CubeListBuilder.create()
            .texOffs(122, 202).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-11.6F, -8.9F, -52.3F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r568", CubeListBuilder.create()
            .texOffs(122, 202).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-11.6F, -8.9F, -52.3F, 0.0F, 0.0F, 2.1991F));
        trim_detail.addOrReplaceChild("r569", CubeListBuilder.create()
            .texOffs(122, 202).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-11.6F, -8.9F, -52.3F, 0.0F, 0.0F, 2.8274F));
        trim_detail.addOrReplaceChild("r570", CubeListBuilder.create()
            .texOffs(122, 202).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-11.6F, -8.9F, -52.3F, 0.0F, 0.0F, -2.8274F));
        trim_detail.addOrReplaceChild("r571", CubeListBuilder.create()
            .texOffs(122, 202).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-11.6F, -8.9F, -52.3F, 0.0F, 0.0F, -2.1991F));
        trim_detail.addOrReplaceChild("r572", CubeListBuilder.create()
            .texOffs(122, 202).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-11.6F, -8.9F, -52.3F, 0.0F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r573", CubeListBuilder.create()
            .texOffs(122, 202).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-11.6F, -8.9F, -52.3F, 0.0F, 0.0F, -0.9425F));
        trim_detail.addOrReplaceChild("r574", CubeListBuilder.create()
            .texOffs(122, 202).addBox(-0.4874F, -1.5F, -0.3F, 0.9748F, 0.3F, 0.6F, NDU), PartPose.offsetAndRotation(-11.6F, -8.9F, -52.3F, 0.0F, 0.0F, -0.3142F));
        trim_detail.addOrReplaceChild("r575", CubeListBuilder.create()
            .texOffs(447, 190).addBox(-0.4823F, -1.8F, -0.5F, 0.9646F, 1.8F, 1.0F, D), PartPose.offsetAndRotation(-17.6F, -35.7F, -25.5F, -1.5708F, 0.2618F, 0.0F));
        trim_detail.addOrReplaceChild("r576", CubeListBuilder.create()
            .texOffs(451, 190).addBox(-0.4823F, -1.8F, -0.5F, 0.9646F, 1.8F, 1.0F, D), PartPose.offsetAndRotation(-17.6F, -35.7F, -25.5F, -1.5708F, 0.7854F, 0.0F));
        trim_detail.addOrReplaceChild("r577", CubeListBuilder.create()
            .texOffs(455, 190).addBox(-0.4823F, -1.8F, -0.5F, 0.9646F, 1.8F, 1.0F, D), PartPose.offsetAndRotation(-17.6F, -35.7F, -25.5F, -1.5708F, 1.309F, 0.0F));
        trim_detail.addOrReplaceChild("r578", CubeListBuilder.create()
            .texOffs(459, 190).addBox(-0.4823F, -1.8F, -0.5F, 0.9646F, 1.8F, 1.0F, D), PartPose.offsetAndRotation(-17.6F, -35.7F, -25.5F, 1.5708F, 1.309F, 3.1416F));
        trim_detail.addOrReplaceChild("r579", CubeListBuilder.create()
            .texOffs(463, 190).addBox(-0.4823F, -1.8F, -0.5F, 0.9646F, 1.8F, 1.0F, D), PartPose.offsetAndRotation(-17.6F, -35.7F, -25.5F, 1.5708F, 0.7854F, 3.1416F));
        trim_detail.addOrReplaceChild("r580", CubeListBuilder.create()
            .texOffs(467, 190).addBox(-0.4823F, -1.8F, -0.5F, 0.9646F, 1.8F, 1.0F, D), PartPose.offsetAndRotation(-17.6F, -35.7F, -25.5F, 1.5708F, 0.2618F, 3.1416F));
        trim_detail.addOrReplaceChild("r581", CubeListBuilder.create()
            .texOffs(471, 190).addBox(-0.4823F, -1.8F, -0.5F, 0.9646F, 1.8F, 1.0F, D), PartPose.offsetAndRotation(-17.6F, -35.7F, -25.5F, 1.5708F, -0.2618F, -3.1416F));
        trim_detail.addOrReplaceChild("r582", CubeListBuilder.create()
            .texOffs(475, 190).addBox(-0.4823F, -1.8F, -0.5F, 0.9646F, 1.8F, 1.0F, D), PartPose.offsetAndRotation(-17.6F, -35.7F, -25.5F, 1.5708F, -0.7854F, -3.1416F));
        trim_detail.addOrReplaceChild("r583", CubeListBuilder.create()
            .texOffs(479, 190).addBox(-0.4823F, -1.8F, -0.5F, 0.9646F, 1.8F, 1.0F, D), PartPose.offsetAndRotation(-17.6F, -35.7F, -25.5F, 1.5708F, -1.309F, -3.1416F));
        trim_detail.addOrReplaceChild("r584", CubeListBuilder.create()
            .texOffs(483, 190).addBox(-0.4823F, -1.8F, -0.5F, 0.9646F, 1.8F, 1.0F, D), PartPose.offsetAndRotation(-17.6F, -35.7F, -25.5F, -1.5708F, -1.309F, 0.0F));
        trim_detail.addOrReplaceChild("r585", CubeListBuilder.create()
            .texOffs(487, 190).addBox(-0.4823F, -1.8F, -0.5F, 0.9646F, 1.8F, 1.0F, D), PartPose.offsetAndRotation(-17.6F, -35.7F, -25.5F, -1.5708F, -0.7854F, 0.0F));
        trim_detail.addOrReplaceChild("r586", CubeListBuilder.create()
            .texOffs(491, 190).addBox(-0.4823F, -1.8F, -0.5F, 0.9646F, 1.8F, 1.0F, D), PartPose.offsetAndRotation(-17.6F, -35.7F, -25.5F, -1.5708F, -0.2618F, 0.0F));
        trim_detail.addOrReplaceChild("r587", CubeListBuilder.create()
            .texOffs(306, 178).addBox(-25.0F, -1.1F, -0.4556F, 50.0F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-18.7F, -40.0F, 12.2F, -1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r588", CubeListBuilder.create()
            .texOffs(408, 178).addBox(-25.0F, -1.1F, -0.4556F, 50.0F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-18.7F, -40.0F, 12.2F, -0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r589", CubeListBuilder.create()
            .texOffs(0, 181).addBox(-25.0F, -1.1F, -0.4556F, 50.0F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-18.7F, -40.0F, 12.2F, 0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r590", CubeListBuilder.create()
            .texOffs(102, 181).addBox(-25.0F, -1.1F, -0.4556F, 50.0F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-18.7F, -40.0F, 12.2F, 1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r591", CubeListBuilder.create()
            .texOffs(204, 181).addBox(-25.0F, -1.1F, -0.4556F, 50.0F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-18.7F, -40.0F, 12.2F, 1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r592", CubeListBuilder.create()
            .texOffs(306, 181).addBox(-25.0F, -1.1F, -0.4556F, 50.0F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-18.7F, -40.0F, 12.2F, 2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r593", CubeListBuilder.create()
            .texOffs(408, 181).addBox(-25.0F, -1.1F, -0.4556F, 50.0F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-18.7F, -40.0F, 12.2F, -2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r594", CubeListBuilder.create()
            .texOffs(0, 184).addBox(-25.0F, -1.1F, -0.4556F, 50.0F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-18.7F, -40.0F, 12.2F, -1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r595", CubeListBuilder.create()
            .texOffs(35, 190).addBox(-1.1F, -1.2F, -0.497F, 2.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(-18.7F, -65.8733F, 12.4177F, -1.1781F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r596", CubeListBuilder.create()
            .texOffs(42, 190).addBox(-1.1F, -1.2F, -0.497F, 2.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(-18.7F, -65.8733F, 12.4177F, -0.3927F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r597", CubeListBuilder.create()
            .texOffs(49, 190).addBox(-1.1F, -1.2F, -0.497F, 2.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(-18.7F, -65.8733F, 12.4177F, 0.3927F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r598", CubeListBuilder.create()
            .texOffs(56, 190).addBox(-1.1F, -1.2F, -0.497F, 2.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(-18.7F, -65.8733F, 12.4177F, 1.1781F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r599", CubeListBuilder.create()
            .texOffs(63, 190).addBox(-1.1F, -1.2F, -0.497F, 2.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(-18.7F, -65.8733F, 12.4177F, 1.9635F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r600", CubeListBuilder.create()
            .texOffs(70, 190).addBox(-1.1F, -1.2F, -0.497F, 2.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(-18.7F, -65.8733F, 12.4177F, 2.7489F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r601", CubeListBuilder.create()
            .texOffs(77, 190).addBox(-1.1F, -1.2F, -0.497F, 2.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(-18.7F, -65.8733F, 12.4177F, -2.7489F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r602", CubeListBuilder.create()
            .texOffs(84, 190).addBox(-1.1F, -1.2F, -0.497F, 2.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(-18.7F, -65.8733F, 12.4177F, -1.9635F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r603", CubeListBuilder.create()
            .texOffs(463, 193).addBox(-9.7F, -0.32F, -0.32F, 19.4F, 0.64F, 0.64F, CubeDeformation.NONE), PartPose.offsetAndRotation(-17.6F, -28.3F, -3.2F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r604", CubeListBuilder.create()
            .texOffs(425, 197).addBox(-3.8F, -0.55F, -0.2278F, 7.6F, 0.55F, 0.4556F, D), PartPose.offsetAndRotation(-5.4F, -51.4F, -13.2F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r605", CubeListBuilder.create()
            .texOffs(442, 197).addBox(-3.8F, -0.55F, -0.2278F, 7.6F, 0.55F, 0.4556F, D), PartPose.offsetAndRotation(-5.4F, -51.4F, -13.2F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r606", CubeListBuilder.create()
            .texOffs(459, 197).addBox(-3.8F, -0.55F, -0.2278F, 7.6F, 0.55F, 0.4556F, D), PartPose.offsetAndRotation(-5.4F, -51.4F, -13.2F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r607", CubeListBuilder.create()
            .texOffs(476, 197).addBox(-3.8F, -0.55F, -0.2278F, 7.6F, 0.55F, 0.4556F, D), PartPose.offsetAndRotation(-5.4F, -51.4F, -13.2F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r608", CubeListBuilder.create()
            .texOffs(493, 197).addBox(-3.8F, -0.55F, -0.2278F, 7.6F, 0.55F, 0.4556F, D), PartPose.offsetAndRotation(-5.4F, -51.4F, -13.2F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r609", CubeListBuilder.create()
            .texOffs(0, 199).addBox(-3.8F, -0.55F, -0.2278F, 7.6F, 0.55F, 0.4556F, D), PartPose.offsetAndRotation(-5.4F, -51.4F, -13.2F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r610", CubeListBuilder.create()
            .texOffs(17, 199).addBox(-3.8F, -0.55F, -0.2278F, 7.6F, 0.55F, 0.4556F, D), PartPose.offsetAndRotation(-5.4F, -51.4F, -13.2F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r611", CubeListBuilder.create()
            .texOffs(34, 199).addBox(-3.8F, -0.55F, -0.2278F, 7.6F, 0.55F, 0.4556F, D), PartPose.offsetAndRotation(-5.4F, -51.4F, -13.2F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r612", CubeListBuilder.create()
            .texOffs(172, 190).addBox(-0.4971F, -1.2F, -0.8F, 0.9941F, 1.2F, 1.6F, D), PartPose.offsetAndRotation(-5.4F, -51.4F, -17.8F, 0.0F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r613", CubeListBuilder.create()
            .texOffs(178, 190).addBox(-0.4971F, -1.2F, -0.8F, 0.9941F, 1.2F, 1.6F, D), PartPose.offsetAndRotation(-5.4F, -51.4F, -17.8F, 0.0F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r614", CubeListBuilder.create()
            .texOffs(184, 190).addBox(-0.4971F, -1.2F, -0.8F, 0.9941F, 1.2F, 1.6F, D), PartPose.offsetAndRotation(-5.4F, -51.4F, -17.8F, 0.0F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r615", CubeListBuilder.create()
            .texOffs(190, 190).addBox(-0.4971F, -1.2F, -0.8F, 0.9941F, 1.2F, 1.6F, D), PartPose.offsetAndRotation(-5.4F, -51.4F, -17.8F, 0.0F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r616", CubeListBuilder.create()
            .texOffs(196, 190).addBox(-0.4971F, -1.2F, -0.8F, 0.9941F, 1.2F, 1.6F, D), PartPose.offsetAndRotation(-5.4F, -51.4F, -17.8F, 0.0F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r617", CubeListBuilder.create()
            .texOffs(202, 190).addBox(-0.4971F, -1.2F, -0.8F, 0.9941F, 1.2F, 1.6F, D), PartPose.offsetAndRotation(-5.4F, -51.4F, -17.8F, 0.0F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r618", CubeListBuilder.create()
            .texOffs(208, 190).addBox(-0.4971F, -1.2F, -0.8F, 0.9941F, 1.2F, 1.6F, D), PartPose.offsetAndRotation(-5.4F, -51.4F, -17.8F, 0.0F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r619", CubeListBuilder.create()
            .texOffs(214, 190).addBox(-0.4971F, -1.2F, -0.8F, 0.9941F, 1.2F, 1.6F, D), PartPose.offsetAndRotation(-5.4F, -51.4F, -17.8F, 0.0F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r620", CubeListBuilder.create()
            .texOffs(423, 201).addBox(-6.2394F, -0.16F, -0.16F, 12.4788F, 0.32F, 0.32F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.4F, -53.8F, -18.3F, -1.5708F, 0.1124F, 1.5708F));
        trim_detail.addOrReplaceChild("r621", CubeListBuilder.create()
            .texOffs(238, 199).addBox(-1.7263F, -0.3F, -0.3F, 3.4525F, 0.6F, 0.6F, NSDU), PartPose.offsetAndRotation(17.9F, -32.68F, -21.3F, -3.1416F, -0.1747F, 3.1416F));
        trim_detail.addOrReplaceChild("r622", CubeListBuilder.create()
            .texOffs(247, 199).addBox(-1.7263F, -0.3F, -0.3F, 3.4525F, 0.6F, 0.6F, NSDU), PartPose.offsetAndRotation(17.9F, -40.6F, -21.3F, -3.1416F, -0.1747F, 3.1416F));
        trim_detail.addOrReplaceChild("r623", CubeListBuilder.create()
            .texOffs(256, 199).addBox(-1.7263F, -0.3F, -0.3F, 3.4525F, 0.6F, 0.6F, NSDU), PartPose.offsetAndRotation(-17.9F, -32.68F, -21.3F, 0.0F, -0.1747F, 0.0F));
        trim_detail.addOrReplaceChild("r624", CubeListBuilder.create()
            .texOffs(265, 199).addBox(-1.7263F, -0.3F, -0.3F, 3.4525F, 0.6F, 0.6F, NSDU), PartPose.offsetAndRotation(-17.9F, -40.6F, -21.3F, 0.0F, -0.1747F, 0.0F));
        trim_detail.addOrReplaceChild("r625", CubeListBuilder.create()
            .texOffs(87, 172).addBox(-38.0F, -0.55F, -0.55F, 76.0F, 1.1F, 1.1F, NSEDU), PartPose.offsetAndRotation(0.0F, -9.2F, 2.0F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r626", CubeListBuilder.create()
            .texOffs(177, 199).addBox(-2.6173F, -0.3F, -0.3F, 5.2345F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.0F, -15.6F, 33.3F, -3.1416F, 0.1149F, 3.1416F));
        trim_detail.addOrReplaceChild("r627", CubeListBuilder.create()
            .texOffs(379, 199).addBox(-0.9239F, -0.35F, -0.35F, 1.8478F, 0.7F, 0.7F, NSWDU), PartPose.offsetAndRotation(2.34F, -17.0F, 17.5F, 1.272F, 1.3428F, 1.2793F));
        trim_detail.addOrReplaceChild("r628", CubeListBuilder.create()
            .texOffs(306, 199).addBox(-1.3094F, -0.35F, -0.35F, 2.6187F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(2.16F, -16.5F, 19.5F, -1.3695F, 0.9975F, -1.401F));
        trim_detail.addOrReplaceChild("r629", CubeListBuilder.create()
            .texOffs(313, 199).addBox(-1.25F, -0.35F, -0.35F, 2.4999F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(1.86F, -14.6F, 20.9F, -1.5708F, 0.2424F, -1.4219F));
        trim_detail.addOrReplaceChild("r630", CubeListBuilder.create()
            .texOffs(385, 199).addBox(-0.922F, -0.35F, -0.35F, 1.8439F, 0.7F, 0.7F, NSWDU), PartPose.offsetAndRotation(0.0F, -17.0F, 17.5F, 1.5708F, 1.3521F, 1.5708F));
        trim_detail.addOrReplaceChild("r631", CubeListBuilder.create()
            .texOffs(320, 199).addBox(-1.3038F, -0.35F, -0.35F, 2.6077F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -16.5F, 19.5F, -1.5708F, 1.0041F, -1.5708F));
        trim_detail.addOrReplaceChild("r632", CubeListBuilder.create()
            .texOffs(327, 199).addBox(-1.2369F, -0.35F, -0.35F, 2.4739F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -14.6F, 20.9F, -1.5708F, 0.245F, -1.5708F));
        trim_detail.addOrReplaceChild("r633", CubeListBuilder.create()
            .texOffs(391, 199).addBox(-0.9239F, -0.35F, -0.35F, 1.8478F, 0.7F, 0.7F, NSWDU), PartPose.offsetAndRotation(-2.34F, -17.0F, 17.5F, 1.8695F, 1.3428F, 1.8623F));
        trim_detail.addOrReplaceChild("r634", CubeListBuilder.create()
            .texOffs(334, 199).addBox(-1.3094F, -0.35F, -0.35F, 2.6187F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(-2.16F, -16.5F, 19.5F, -1.7721F, 0.9975F, -1.7406F));
        trim_detail.addOrReplaceChild("r635", CubeListBuilder.create()
            .texOffs(341, 199).addBox(-1.25F, -0.35F, -0.35F, 2.4999F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(-1.86F, -14.6F, 20.9F, -1.5708F, 0.2424F, -1.7197F));
        trim_detail.addOrReplaceChild("r636", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SDU), PartPose.offsetAndRotation(6.4F, -10.1F, 49.9F, 0.0F, 0.0F, 0.3142F));
        trim_detail.addOrReplaceChild("r637", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SD), PartPose.offsetAndRotation(6.4F, -10.1F, 49.9F, 0.0F, 0.0F, 0.9425F));
        trim_detail.addOrReplaceChild("r638", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, S), PartPose.offsetAndRotation(6.4F, -10.1F, 49.9F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r639", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SD), PartPose.offsetAndRotation(6.4F, -10.1F, 49.9F, 0.0F, 0.0F, 2.1991F));
        trim_detail.addOrReplaceChild("r640", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SDU), PartPose.offsetAndRotation(6.4F, -10.1F, 49.9F, 0.0F, 0.0F, 2.8274F));
        trim_detail.addOrReplaceChild("r641", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SDU), PartPose.offsetAndRotation(6.4F, -10.1F, 49.9F, 0.0F, 0.0F, -2.8274F));
        trim_detail.addOrReplaceChild("r642", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SDU), PartPose.offsetAndRotation(6.4F, -10.1F, 49.9F, 0.0F, 0.0F, -2.1991F));
        trim_detail.addOrReplaceChild("r643", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SD), PartPose.offsetAndRotation(6.4F, -10.1F, 49.9F, 0.0F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r644", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SD), PartPose.offsetAndRotation(6.4F, -10.1F, 49.9F, 0.0F, 0.0F, -0.9425F));
        trim_detail.addOrReplaceChild("r645", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SDU), PartPose.offsetAndRotation(6.4F, -10.1F, 49.9F, 0.0F, 0.0F, -0.3142F));
        trim_detail.addOrReplaceChild("r646", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SDU), PartPose.offsetAndRotation(9.0F, -10.1F, 49.9F, 0.0F, 0.0F, 0.3142F));
        trim_detail.addOrReplaceChild("r647", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SD), PartPose.offsetAndRotation(9.0F, -10.1F, 49.9F, 0.0F, 0.0F, 0.9425F));
        trim_detail.addOrReplaceChild("r648", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, D), PartPose.offsetAndRotation(9.0F, -10.1F, 49.9F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r649", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SD), PartPose.offsetAndRotation(9.0F, -10.1F, 49.9F, 0.0F, 0.0F, 2.1991F));
        trim_detail.addOrReplaceChild("r650", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SDU), PartPose.offsetAndRotation(9.0F, -10.1F, 49.9F, 0.0F, 0.0F, 2.8274F));
        trim_detail.addOrReplaceChild("r651", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SDU), PartPose.offsetAndRotation(9.0F, -10.1F, 49.9F, 0.0F, 0.0F, -2.8274F));
        trim_detail.addOrReplaceChild("r652", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, S), PartPose.offsetAndRotation(9.0F, -10.1F, 49.9F, 0.0F, 0.0F, -2.1991F));
        trim_detail.addOrReplaceChild("r653", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, S), PartPose.offsetAndRotation(9.0F, -10.1F, 49.9F, 0.0F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r654", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, S), PartPose.offsetAndRotation(9.0F, -10.1F, 49.9F, 0.0F, 0.0F, -0.9425F));
        trim_detail.addOrReplaceChild("r655", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SDU), PartPose.offsetAndRotation(9.0F, -10.1F, 49.9F, 0.0F, 0.0F, -0.3142F));
        trim_detail.addOrReplaceChild("r656", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, D), PartPose.offsetAndRotation(11.6F, -10.1F, 49.9F, 0.0F, 0.0F, 0.3142F));
        trim_detail.addOrReplaceChild("r657", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, D), PartPose.offsetAndRotation(11.6F, -10.1F, 49.9F, 0.0F, 0.0F, 2.1991F));
        trim_detail.addOrReplaceChild("r658", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, D), PartPose.offsetAndRotation(11.6F, -10.1F, 49.9F, 0.0F, 0.0F, 2.8274F));
        trim_detail.addOrReplaceChild("r659", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, D), PartPose.offsetAndRotation(11.6F, -10.1F, 49.9F, 0.0F, 0.0F, -2.8274F));
        trim_detail.addOrReplaceChild("r660", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, D), PartPose.offsetAndRotation(11.6F, -10.1F, 49.9F, 0.0F, 0.0F, -2.1991F));
        trim_detail.addOrReplaceChild("r661", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, D), PartPose.offsetAndRotation(11.6F, -10.1F, 49.9F, 0.0F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r662", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, D), PartPose.offsetAndRotation(11.6F, -10.1F, 49.9F, 0.0F, 0.0F, -0.9425F));
        trim_detail.addOrReplaceChild("r663", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, D), PartPose.offsetAndRotation(11.6F, -10.1F, 49.9F, 0.0F, 0.0F, -0.3142F));
        trim_detail.addOrReplaceChild("r664", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SDU), PartPose.offsetAndRotation(-6.4F, -10.1F, 49.9F, 0.0F, 0.0F, 0.3142F));
        trim_detail.addOrReplaceChild("r665", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SDU), PartPose.offsetAndRotation(-6.4F, -10.1F, 49.9F, 0.0F, 0.0F, 0.9425F));
        trim_detail.addOrReplaceChild("r666", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SD), PartPose.offsetAndRotation(-6.4F, -10.1F, 49.9F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r667", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SD), PartPose.offsetAndRotation(-6.4F, -10.1F, 49.9F, 0.0F, 0.0F, 2.1991F));
        trim_detail.addOrReplaceChild("r668", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SDU), PartPose.offsetAndRotation(-6.4F, -10.1F, 49.9F, 0.0F, 0.0F, 2.8274F));
        trim_detail.addOrReplaceChild("r669", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SDU), PartPose.offsetAndRotation(-6.4F, -10.1F, 49.9F, 0.0F, 0.0F, -2.8274F));
        trim_detail.addOrReplaceChild("r670", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SD), PartPose.offsetAndRotation(-6.4F, -10.1F, 49.9F, 0.0F, 0.0F, -2.1991F));
        trim_detail.addOrReplaceChild("r671", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, S), PartPose.offsetAndRotation(-6.4F, -10.1F, 49.9F, 0.0F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r672", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SD), PartPose.offsetAndRotation(-6.4F, -10.1F, 49.9F, 0.0F, 0.0F, -0.9425F));
        trim_detail.addOrReplaceChild("r673", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SDU), PartPose.offsetAndRotation(-6.4F, -10.1F, 49.9F, 0.0F, 0.0F, -0.3142F));
        trim_detail.addOrReplaceChild("r674", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SDU), PartPose.offsetAndRotation(-9.0F, -10.1F, 49.9F, 0.0F, 0.0F, 0.3142F));
        trim_detail.addOrReplaceChild("r675", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, S), PartPose.offsetAndRotation(-9.0F, -10.1F, 49.9F, 0.0F, 0.0F, 0.9425F));
        trim_detail.addOrReplaceChild("r676", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, S), PartPose.offsetAndRotation(-9.0F, -10.1F, 49.9F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r677", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, S), PartPose.offsetAndRotation(-9.0F, -10.1F, 49.9F, 0.0F, 0.0F, 2.1991F));
        trim_detail.addOrReplaceChild("r678", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SDU), PartPose.offsetAndRotation(-9.0F, -10.1F, 49.9F, 0.0F, 0.0F, 2.8274F));
        trim_detail.addOrReplaceChild("r679", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SDU), PartPose.offsetAndRotation(-9.0F, -10.1F, 49.9F, 0.0F, 0.0F, -2.8274F));
        trim_detail.addOrReplaceChild("r680", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SD), PartPose.offsetAndRotation(-9.0F, -10.1F, 49.9F, 0.0F, 0.0F, -2.1991F));
        trim_detail.addOrReplaceChild("r681", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, D), PartPose.offsetAndRotation(-9.0F, -10.1F, 49.9F, 0.0F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r682", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SD), PartPose.offsetAndRotation(-9.0F, -10.1F, 49.9F, 0.0F, 0.0F, -0.9425F));
        trim_detail.addOrReplaceChild("r683", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, SDU), PartPose.offsetAndRotation(-9.0F, -10.1F, 49.9F, 0.0F, 0.0F, -0.3142F));
        trim_detail.addOrReplaceChild("r684", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, D), PartPose.offsetAndRotation(-11.6F, -10.1F, 49.9F, 0.0F, 0.0F, 0.3142F));
        trim_detail.addOrReplaceChild("r685", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, D), PartPose.offsetAndRotation(-11.6F, -10.1F, 49.9F, 0.0F, 0.0F, 0.9425F));
        trim_detail.addOrReplaceChild("r686", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, D), PartPose.offsetAndRotation(-11.6F, -10.1F, 49.9F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r687", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, D), PartPose.offsetAndRotation(-11.6F, -10.1F, 49.9F, 0.0F, 0.0F, 2.1991F));
        trim_detail.addOrReplaceChild("r688", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, D), PartPose.offsetAndRotation(-11.6F, -10.1F, 49.9F, 0.0F, 0.0F, 2.8274F));
        trim_detail.addOrReplaceChild("r689", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, D), PartPose.offsetAndRotation(-11.6F, -10.1F, 49.9F, 0.0F, 0.0F, -2.8274F));
        trim_detail.addOrReplaceChild("r690", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, D), PartPose.offsetAndRotation(-11.6F, -10.1F, 49.9F, 0.0F, 0.0F, -0.9425F));
        trim_detail.addOrReplaceChild("r691", CubeListBuilder.create()
            .texOffs(126, 202).addBox(-0.4061F, -1.25F, -0.2F, 0.8123F, 0.25F, 0.4F, D), PartPose.offsetAndRotation(-11.6F, -10.1F, 49.9F, 0.0F, 0.0F, -0.3142F));
        trim_detail.addOrReplaceChild("r692", CubeListBuilder.create()
            .texOffs(348, 199).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(9.0F, -31.4F, -14.8F, 0.4174F, -0.131F, 0.2864F));
        trim_detail.addOrReplaceChild("r693", CubeListBuilder.create()
            .texOffs(348, 199).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(9.0F, -31.4F, -14.8F, 0.2675F, -0.3489F, 0.8951F));
        trim_detail.addOrReplaceChild("r694", CubeListBuilder.create()
            .texOffs(348, 199).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(9.0F, -31.4F, -14.8F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r695", CubeListBuilder.create()
            .texOffs(348, 199).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, SU), PartPose.offsetAndRotation(9.0F, -31.4F, -14.8F, -0.2675F, -0.3489F, 2.2465F));
        trim_detail.addOrReplaceChild("r696", CubeListBuilder.create()
            .texOffs(348, 199).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, SU), PartPose.offsetAndRotation(9.0F, -31.4F, -14.8F, -0.4174F, -0.131F, 2.8552F));
        trim_detail.addOrReplaceChild("r697", CubeListBuilder.create()
            .texOffs(348, 199).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, SU), PartPose.offsetAndRotation(9.0F, -31.4F, -14.8F, -0.4174F, 0.131F, -2.8552F));
        trim_detail.addOrReplaceChild("r698", CubeListBuilder.create()
            .texOffs(348, 199).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(9.0F, -31.4F, -14.8F, -0.2675F, 0.3489F, -2.2465F));
        trim_detail.addOrReplaceChild("r699", CubeListBuilder.create()
            .texOffs(348, 199).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(9.0F, -31.4F, -14.8F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r700", CubeListBuilder.create()
            .texOffs(348, 199).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(9.0F, -31.4F, -14.8F, 0.2675F, 0.3489F, -0.8951F));
        trim_detail.addOrReplaceChild("r701", CubeListBuilder.create()
            .texOffs(348, 199).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(9.0F, -31.4F, -14.8F, 0.4174F, 0.131F, -0.2864F));
        trim_detail.addOrReplaceChild("r702", CubeListBuilder.create()
            .texOffs(85, 172).addBox(8.65F, -35.1F, -14.92F, 0.7F, 3.3F, 0.24F, SW), PartPose.offsetAndRotation(-22.4F, -45.8115F, -5.1902F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r703", CubeListBuilder.create()
            .texOffs(85, 172).addBox(8.65F, -35.1F, -14.92F, 0.7F, 3.3F, 0.24F, SE), PartPose.offsetAndRotation(40.4F, -29.498F, 2.4169F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r704", CubeListBuilder.create()
            .texOffs(85, 172).addBox(8.65F, -35.1F, -14.92F, 0.7F, 3.3F, 0.24F, SWE), PartPose.offsetAndRotation(18.0F, -66.1128F, -14.6569F, -0.4363F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r705", CubeListBuilder.create()
            .texOffs(210, 199).addBox(-18.8F, -31.9F, -9.5F, 3.7F, 1.0F, 1.0F, NSD), PartPose.offsetAndRotation(0.0F, -9.1967F, 11.8836F, 1.5708F, -1.1345F, -1.5708F));
    }

    private static void trim5(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r706", CubeListBuilder.create()
            .texOffs(108, 202).addBox(9.4F, -31.55F, -16.4F, 2.0F, 0.25F, 0.3F, SED)
            .texOffs(113, 202).addBox(6.6F, -31.55F, -16.4F, 2.0F, 0.25F, 0.3F, SWD), PartPose.offsetAndRotation(0.0F, -9.1967F, 11.8836F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r707", CubeListBuilder.create()
            .texOffs(40, 201).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWD), PartPose.offsetAndRotation(10.6F, -19.4F, -20.25F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r708", CubeListBuilder.create()
            .texOffs(43, 201).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWD), PartPose.offsetAndRotation(9.0F, -19.4F, -20.25F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r709", CubeListBuilder.create()
            .texOffs(46, 201).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(7.4F, -19.4F, -20.25F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r710", CubeListBuilder.create()
            .texOffs(198, 197).addBox(-4.7802F, -0.3F, -0.3F, 9.5603F, 0.6F, 0.6F, NSU), PartPose.offsetAndRotation(-0.9F, -23.0F, -12.8F, -1.5708F, 0.2538F, 1.4625F));
        trim_detail.addOrReplaceChild("r711", CubeListBuilder.create()
            .texOffs(117, 199).addBox(5.7F, -37.7F, -10.5F, 6.6F, 0.7F, 1.1F, NSWED)
            .texOffs(53, 201).addBox(9.9F, -39.0F, -10.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(55, 201).addBox(7.7F, -39.0F, -10.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(412, 62).addBox(13.0F, -37.5F, -9.3F, 0.8F, 10.5F, 0.15F, NSWED)
            .texOffs(133, 199).addBox(-12.3F, -37.7F, -10.5F, 6.6F, 0.7F, 1.1F, NWED)
            .texOffs(57, 201).addBox(-8.1F, -39.0F, -10.1F, 0.4F, 1.4F, 0.4F, NWE)
            .texOffs(59, 201).addBox(-10.3F, -39.0F, -10.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(414, 62).addBox(-13.8F, -37.5F, -9.3F, 0.8F, 10.5F, 0.15F, NSWED), PartPose.offsetAndRotation(0.0F, 1.5875F, -5.2959F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r712", CubeListBuilder.create()
            .texOffs(104, 99).addBox(-15.6F, 8.4F, -23.8F, 1.2F, 6.6F, 0.8F, NE)
            .texOffs(25, 101).addBox(14.4F, 8.4F, -23.8F, 1.2F, 6.6F, 0.8F, NWD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(238, 190).addBox(15.7F, -16.65F, -47.4F, 2.5F, 2.5F, 0.0F, N)
            .texOffs(243, 190).addBox(13.0F, -16.65F, -47.4F, 2.5F, 2.5F, 0.0F, N)
            .texOffs(112, 190).addBox(10.3F, -10.2F, -52.4F, 2.6F, 2.6F, 0.0F, N)
            .texOffs(116, 168).addBox(7.6F, -47.4F, 14.8F, 3.6F, 2.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(283, 190).addBox(-15.5F, -16.65F, -47.4F, 2.5F, 2.5F, 0.0F, N)
            .texOffs(288, 190).addBox(-18.2F, -16.65F, -47.4F, 2.5F, 2.5F, 0.0F, N)
            .texOffs(166, 190).addBox(-12.9F, -10.2F, -52.4F, 2.6F, 2.6F, 0.0F, N)
            .texOffs(126, 168).addBox(-11.2F, -47.4F, 14.8F, 3.6F, 2.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(216, 168).addBox(9.5F, -49.9F, -18.9F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(224, 168).addBox(4.3F, -49.9F, -18.9F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(232, 168).addBox(-0.9F, -49.9F, -18.9F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(240, 168).addBox(-6.1F, -49.9F, -18.9F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(248, 168).addBox(-11.3F, -49.9F, -18.9F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(343, 190).addBox(5.45F, -11.05F, 49.6F, 1.9F, 1.9F, 0.45F, SWDU)
            .texOffs(348, 190).addBox(8.05F, -11.05F, 49.6F, 1.9F, 1.9F, 0.45F, SEDU)
            .texOffs(353, 190).addBox(10.65F, -11.05F, 49.6F, 1.9F, 1.9F, 0.45F, WDU)
            .texOffs(358, 190).addBox(-7.35F, -11.05F, 49.6F, 1.9F, 1.9F, 0.45F, SEDU)
            .texOffs(363, 190).addBox(-9.95F, -11.05F, 49.6F, 1.9F, 1.9F, 0.45F, SWDU)
            .texOffs(368, 190).addBox(-12.55F, -11.05F, 49.6F, 1.9F, 1.9F, 0.45F, EDU)
            .texOffs(350, 187).addBox(6.4F, -35.7F, -17.65F, 5.2F, 2.4F, 0.4F, SWE)
            .texOffs(65, 168).addBox(-2.3F, -35.3F, -18.0F, 4.6F, 2.9F, 0.5F, NSWED), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(431, 190).addBox(16.8F, -15.2F, 1.0F, 0.45F, 0.8F, 1.2F, CubeDeformation.NONE)
            .texOffs(435, 190).addBox(16.8F, -15.2F, 5.0F, 0.45F, 0.8F, 1.2F, CubeDeformation.NONE)
            .texOffs(439, 190).addBox(16.8F, -15.2F, 9.0F, 0.45F, 0.8F, 1.2F, NSEDU)
            .texOffs(361, 199).addBox(11.6F, -55.6F, 14.6F, 2.0F, 1.0F, 0.9F, CubeDeformation.NONE)
            .texOffs(495, 190).addBox(-17.3F, -15.2F, 1.0F, 0.45F, 0.8F, 1.2F, CubeDeformation.NONE)
            .texOffs(499, 190).addBox(-17.3F, -15.2F, 5.0F, 0.45F, 0.8F, 1.2F, CubeDeformation.NONE)
            .texOffs(503, 190).addBox(-17.3F, -15.2F, 9.0F, 0.45F, 0.8F, 1.2F, NSWDU)
            .texOffs(373, 199).addBox(-13.6F, -55.6F, 14.6F, 2.0F, 1.0F, 0.9F, CubeDeformation.NONE), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r713", CubeListBuilder.create()
            .texOffs(290, 199).addBox(-42.6F, -19.6F, -18.8F, 3.0F, 1.2F, 0.7F, CubeDeformation.NONE)
            .texOffs(298, 199).addBox(-42.6F, -19.6F, 18.2F, 3.0F, 1.2F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(415, 167).addBox(13.17F, -19.53F, -47.03F, 4.86F, 1.46F, 2.16F, CubeDeformation.NONE)
            .texOffs(324, 168).addBox(11.77F, -11.33F, 49.37F, 1.66F, 2.46F, 0.86F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(430, 167).addBox(-18.03F, -19.53F, -47.03F, 4.86F, 1.46F, 2.16F, CubeDeformation.NONE)
            .texOffs(330, 168).addBox(-13.43F, -11.33F, 49.37F, 1.66F, 2.46F, 0.86F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(49, 201).addBox(1.7552F, -1.9862F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(49, 201).addBox(1.7552F, -1.3375F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(49, 201).addBox(1.7552F, -0.288F, 1.4976F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(49, 201).addBox(1.7552F, 0.7615F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(49, 201).addBox(1.7552F, 1.4102F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(49, 201).addBox(1.7552F, 1.4102F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(49, 201).addBox(1.7552F, 0.7615F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(49, 201).addBox(1.7552F, -0.288F, -2.0736F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(49, 201).addBox(1.7552F, -1.3375F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(49, 201).addBox(1.7552F, -1.9862F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU), PartPose.offset(15.4F, 16.0F, -34.0F));
        wheel_fl.addOrReplaceChild("r714", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r715", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r716", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r717", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r718", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r719", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r720", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r721", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r722", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r723", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r724", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r725", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r726", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r727", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r728", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r729", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r730", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r731", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r732", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r733", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r734", CubeListBuilder.create()
            .texOffs(360, 18).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r735", CubeListBuilder.create()
            .texOffs(392, 18).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r736", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9965F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6726F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r737", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9965F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6726F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r738", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9965F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.6726F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r739", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9965F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6726F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r740", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9965F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6726F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r741", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9965F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.6726F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r742", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9965F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6726F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r743", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9965F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6726F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r744", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9965F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6726F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r745", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9965F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.6726F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r746", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9965F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.6726F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r747", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9965F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6726F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r748", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9965F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6726F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r749", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9965F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6726F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r750", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9965F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6726F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r751", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9965F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWU), PartPose.offsetAndRotation(1.6726F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r752", CubeListBuilder.create()
            .texOffs(331, 73).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8052F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r753", CubeListBuilder.create()
            .texOffs(351, 73).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(0.7052F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r754", CubeListBuilder.create()
            .texOffs(333, 190).addBox(-34.992F, -8.992F, -17.4852F, 1.984F, 1.984F, 0.48F, NWEDU), PartPose.offsetAndRotation(-15.4F, 8.0F, 34.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r755", CubeListBuilder.create()
            .texOffs(0, 193).addBox(-0.38F, -0.6944F, -0.6944F, 0.4F, 1.3888F, 1.3888F, NSEDU), PartPose.offsetAndRotation(2.0852F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-15.4F, 16.0F, -34.0F));
        wheel_fr.addOrReplaceChild("r756", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_fr.addOrReplaceChild("r757", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_fr.addOrReplaceChild("r758", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r759", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_fr.addOrReplaceChild("r760", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_fr.addOrReplaceChild("r761", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_fr.addOrReplaceChild("r762", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_fr.addOrReplaceChild("r763", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r764", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_fr.addOrReplaceChild("r765", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_fr.addOrReplaceChild("r766", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_fr.addOrReplaceChild("r767", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_fr.addOrReplaceChild("r768", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r769", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_fr.addOrReplaceChild("r770", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_fr.addOrReplaceChild("r771", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_fr.addOrReplaceChild("r772", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_fr.addOrReplaceChild("r773", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r774", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_fr.addOrReplaceChild("r775", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-1.2671F, -2.2F, -8.0F, 2.5342F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_fr.addOrReplaceChild("r776", CubeListBuilder.create()
            .texOffs(360, 18).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r777", CubeListBuilder.create()
            .texOffs(392, 18).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r778", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9966F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6726F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r779", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9966F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6726F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r780", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9966F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.6726F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r781", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9966F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6726F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r782", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9966F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6726F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r783", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9966F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.6726F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r784", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9966F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6726F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r785", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9966F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6726F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r786", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9966F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6726F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r787", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9966F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.6726F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r788", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9966F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.6726F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r789", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9966F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6726F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r790", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9966F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6726F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r791", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9966F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6726F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r792", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9966F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6726F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r793", CubeListBuilder.create()
            .texOffs(328, 190).addBox(-0.9966F, -0.9474F, -5.01F, 1.9931F, 1.8948F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.6726F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r794", CubeListBuilder.create()
            .texOffs(331, 73).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8052F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r795", CubeListBuilder.create()
            .texOffs(351, 73).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-0.7052F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r796", CubeListBuilder.create()
            .texOffs(333, 190).addBox(-0.992F, -0.992F, -2.0852F, 1.984F, 1.984F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r797", CubeListBuilder.create()
            .texOffs(0, 193).addBox(-0.38F, -0.6944F, -0.6944F, 0.4F, 1.3888F, 1.3888F, NSEDU), PartPose.offsetAndRotation(-2.0852F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r798", CubeListBuilder.create()
            .texOffs(49, 201).addBox(1.7552F, -1.9862F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(49, 201).addBox(1.7552F, -1.3375F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(49, 201).addBox(1.7552F, -0.288F, 1.4976F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(49, 201).addBox(1.7552F, 0.7615F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(49, 201).addBox(1.7552F, 1.4102F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(49, 201).addBox(1.7552F, 1.4102F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(49, 201).addBox(1.7552F, 0.7615F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(49, 201).addBox(1.7552F, -0.288F, -2.0736F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(49, 201).addBox(1.7552F, -1.3375F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(49, 201).addBox(1.7552F, -1.9862F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(51, 201).addBox(1.75F, -1.9377F, 0.3953F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, -0.9713F, 1.3617F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, 0.3953F, 1.3617F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, 1.3617F, 0.3953F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, 1.3617F, -0.9713F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, 0.3953F, -1.9377F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, -0.9713F, -1.9377F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, -1.9377F, -0.9713F, 0.356F, 0.576F, 0.576F, NSEDU), PartPose.offset(13.9F, 16.0F, 24.0F));
        wheel_rl.addOrReplaceChild("r799", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r800", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r801", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r802", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r803", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r804", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r805", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r806", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r807", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r808", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r809", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r810", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r811", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r812", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r813", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r814", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r815", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r816", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r817", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r818", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r819", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r820", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r821", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r822", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r823", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r824", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r825", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r826", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r827", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r828", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r829", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r830", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r831", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r832", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r833", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r834", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r835", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r836", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r837", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r838", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r839", CubeListBuilder.create()
            .texOffs(147, 20).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r840", CubeListBuilder.create()
            .texOffs(147, 20).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r841", CubeListBuilder.create()
            .texOffs(147, 20).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r842", CubeListBuilder.create()
            .texOffs(179, 20).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r843", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r844", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r845", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r846", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r847", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r848", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r849", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r850", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r851", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r852", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r853", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r854", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r855", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r856", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r857", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r858", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r859", CubeListBuilder.create()
            .texOffs(371, 73).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r860", CubeListBuilder.create()
            .texOffs(391, 73).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(0.7F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r861", CubeListBuilder.create()
            .texOffs(338, 190).addBox(23.008F, -8.992F, -15.98F, 1.984F, 1.984F, 0.48F, NWEDU), PartPose.offsetAndRotation(-13.9F, 8.0F, -24.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r862", CubeListBuilder.create()
            .texOffs(4, 193).addBox(-0.38F, -0.6944F, -0.6944F, 0.4F, 1.3888F, 1.3888F, NSEDU), PartPose.offsetAndRotation(2.08F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-13.9F, 16.0F, 24.0F));
        wheel_rr.addOrReplaceChild("r863", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r864", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r865", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r866", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r867", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r868", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r869", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r870", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r871", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r872", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r873", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r874", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r875", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r876", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r877", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r878", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r879", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r880", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r881", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r882", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r883", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r884", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r885", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r886", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r887", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r888", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r889", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r890", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r891", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r892", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r893", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r894", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r895", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r896", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r897", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r898", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r899", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r900", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r901", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r902", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r903", CubeListBuilder.create()
            .texOffs(147, 20).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r904", CubeListBuilder.create()
            .texOffs(147, 20).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r905", CubeListBuilder.create()
            .texOffs(147, 20).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r906", CubeListBuilder.create()
            .texOffs(179, 20).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r907", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r908", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r909", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r910", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r911", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r912", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r913", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r914", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r915", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r916", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r917", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r918", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r919", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r920", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r921", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r922", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r923", CubeListBuilder.create()
            .texOffs(371, 73).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r924", CubeListBuilder.create()
            .texOffs(391, 73).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-0.7F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r925", CubeListBuilder.create()
            .texOffs(338, 190).addBox(-0.992F, -0.992F, -2.08F, 1.984F, 1.984F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r926", CubeListBuilder.create()
            .texOffs(4, 193).addBox(-0.38F, -0.6944F, -0.6944F, 0.4F, 1.3888F, 1.3888F, NSEDU), PartPose.offsetAndRotation(-2.08F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r927", CubeListBuilder.create()
            .texOffs(51, 201).addBox(1.75F, -1.9377F, 0.3953F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, -0.9713F, 1.3617F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, 0.3953F, 1.3617F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, 1.3617F, 0.3953F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, 1.3617F, -0.9713F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, 0.3953F, -1.9377F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, -0.9713F, -1.9377F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, -1.9377F, -0.9713F, 0.356F, 0.576F, 0.576F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void wheelRl2(PartDefinition root) {
        PartDefinition wheel_rl2 = root.addOrReplaceChild("wheel_rl2", CubeListBuilder.create()
            .texOffs(51, 201).addBox(1.75F, -1.9377F, 0.3953F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, -0.9713F, 1.3617F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, 0.3953F, 1.3617F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, 1.3617F, 0.3953F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, 1.3617F, -0.9713F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, 0.3953F, -1.9377F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, -0.9713F, -1.9377F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, -1.9377F, -0.9713F, 0.356F, 0.576F, 0.576F, NSEDU), PartPose.offset(13.9F, 16.0F, 40.0F));
        wheel_rl2.addOrReplaceChild("r928", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r929", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r930", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r931", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r932", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r933", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r934", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r935", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r936", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r937", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r938", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r939", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r940", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r941", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r942", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r943", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r944", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r945", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r946", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r947", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r948", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r949", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r950", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r951", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r952", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r953", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r954", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r955", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r956", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r957", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r958", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r959", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r960", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r961", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r962", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r963", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r964", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r965", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r966", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r967", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r968", CubeListBuilder.create()
            .texOffs(147, 20).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r969", CubeListBuilder.create()
            .texOffs(147, 20).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r970", CubeListBuilder.create()
            .texOffs(147, 20).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r971", CubeListBuilder.create()
            .texOffs(179, 20).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r972", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r973", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r974", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r975", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r976", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r977", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r978", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r979", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r980", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r981", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r982", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r983", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r984", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r985", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r986", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r987", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r988", CubeListBuilder.create()
            .texOffs(371, 73).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r989", CubeListBuilder.create()
            .texOffs(391, 73).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(0.7F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r990", CubeListBuilder.create()
            .texOffs(338, 190).addBox(39.008F, -8.992F, -15.98F, 1.984F, 1.984F, 0.48F, NWEDU), PartPose.offsetAndRotation(-13.9F, 8.0F, -40.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r991", CubeListBuilder.create()
            .texOffs(4, 193).addBox(-0.38F, -0.6944F, -0.6944F, 0.4F, 1.3888F, 1.3888F, NSEDU), PartPose.offsetAndRotation(2.08F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr2(PartDefinition root) {
        PartDefinition wheel_rr2 = root.addOrReplaceChild("wheel_rr2", CubeListBuilder.create(), PartPose.offset(-13.9F, 16.0F, 40.0F));
        wheel_rr2.addOrReplaceChild("r992", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r993", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r994", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r995", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r996", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r997", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r998", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r999", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r1000", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r1001", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r1002", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1003", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1004", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1005", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1006", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1007", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1008", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1009", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1010", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1011", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1012", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r1013", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r1014", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r1015", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r1016", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r1017", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r1018", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r1019", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r1020", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r1021", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r1022", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1023", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1024", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1025", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1026", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1027", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1028", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1029", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1030", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1031", CubeListBuilder.create()
            .texOffs(216, 151).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1032", CubeListBuilder.create()
            .texOffs(147, 20).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r1033", CubeListBuilder.create()
            .texOffs(147, 20).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r1034", CubeListBuilder.create()
            .texOffs(147, 20).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r1035", CubeListBuilder.create()
            .texOffs(179, 20).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r1036", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r1037", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r1038", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r1039", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r1040", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r1041", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r1042", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r1043", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r1044", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1045", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1046", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1047", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1048", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1049", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1050", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1051", CubeListBuilder.create()
            .texOffs(80, 172).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1052", CubeListBuilder.create()
            .texOffs(371, 73).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r1053", CubeListBuilder.create()
            .texOffs(391, 73).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-0.7F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r1054", CubeListBuilder.create()
            .texOffs(338, 190).addBox(-0.992F, -0.992F, -2.08F, 1.984F, 1.984F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r1055", CubeListBuilder.create()
            .texOffs(4, 193).addBox(-0.38F, -0.6944F, -0.6944F, 0.4F, 1.3888F, 1.3888F, NSEDU), PartPose.offsetAndRotation(-2.08F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_rr2.addOrReplaceChild("r1056", CubeListBuilder.create()
            .texOffs(51, 201).addBox(1.75F, -1.9377F, 0.3953F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, -0.9713F, 1.3617F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, 0.3953F, 1.3617F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, 1.3617F, 0.3953F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, 1.3617F, -0.9713F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, 0.3953F, -1.9377F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, -0.9713F, -1.9377F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(51, 201).addBox(1.75F, -1.9377F, -0.9713F, 0.356F, 0.576F, 0.576F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }
}
