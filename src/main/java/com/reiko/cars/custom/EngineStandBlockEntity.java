package com.reiko.cars.custom;

import com.reiko.cars.custom.PartPicker.Spot;
import com.reiko.cars.gears.Cases;
import com.reiko.cars.registry.ModBlockEntities;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.fuel.FuelSystems;
import com.reiko.cars.turbo.Turbos;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** The engine on an Engine Stand, to be put together or taken apart by hand by the rules in {@link Engines}. */
public final class EngineStandBlockEntity extends BlockEntity implements Workpiece {
    /** The stands in the client's world, for finding the one somebody's pointing at: an engine's bigger than its stand's block. */
    public static final Set<EngineStandBlockEntity> IN_SIGHT = ConcurrentHashMap.newKeySet();
    /** How much bigger than in a car an engine's drawn, to work on. */
    private static final double SCALE = 1.6;
    /** Where the middle of its crank is over the ground, and its back behind the block's middle, in blocks. */
    private static final double HEIGHT = 12.0 / 16.0;
    private static final double BACK = 3.6 / 16.0;
    private static final String ENGINE = "Engine";
    private static final String WORN = "Condition";
    private static final String TURNED = "Turned";

    @Nullable
    private Fitted engine;
    /** How worn the engine is, 1 for new. */
    private float condition = 1.0F;
    private com.reiko.cars.service.Service service = com.reiko.cars.service.Service.NEW;
    /** Quarter turns it's been rolled over, and on the client, how far it's got in degrees. */
    private int turned;
    private float shown;
    private float shownBefore;
    private boolean shownOnce;

    private final Rust.Brushing brushing = new Rust.Brushing();

    @Nullable
    private Layout layout;
    @Nullable
    private Fitted layoutFor;

    public EngineStandBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ENGINE_STAND.get(), pos, state);
    }

    /** What's on it: a block, with whatever's in it so far; or null. */
    @Nullable
    public Fitted engine() {
        return engine;
    }

    public float condition() {
        return condition;
    }

    /** Why the engine in {@code stack} can't go on it, or null if it can. */
    @Nullable
    public Component refusal(ItemStack stack) {
        CustomPart part = CustomPartItem.of(stack);
        if (part == null || part.kind() != PartKind.ENGINE && !part.isCase()) {
            if (part != null && Cases.isWhole(part)) {
                return Component.translatable("custom.reikocars.one_piece", part.displayName());
            }
            return engine == null ? Component.translatable("custom.reikocars.stand_wants_block") : Component.translatable("custom.reikocars.not_in_engine", part == null
                    ? stack.getHoverName() : part.displayName());
        }
        if (engine != null) {
            return Component.translatable("custom.reikocars.stand_taken", Engines.name(engine));
        }
        return Engines.opens(part) ? null : Component.translatable("custom.reikocars.sealed", part.displayName());
    }

    /** Puts the engine in {@code stack} on it: one in one piece is opened up. */
    public void put(ItemStack stack) {
        Fitted put = CustomPartItem.fitted(stack, CustomPartItem.of(stack).kind().bolts);
        engine = Engines.opened(put);
        condition = stack.getOrDefault(ModDataComponents.PART_CONDITION.get(), 1.0F);
        service = stack.getOrDefault(ModDataComponents.SERVICE.get(), com.reiko.cars.service.Service.NEW);
        turned = 0;
        changed();
    }

    /** Takes the engine off, as an item. */
    public ItemStack take() {
        if (engine == null) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = CustomPartItem.stack(engine);
        if (condition < 0.995F) {
            stack.set(ModDataComponents.PART_CONDITION.get(), Math.round(condition * 100.0F) / 100.0F);
        }
        if (!service.isNew()) {
            stack.set(ModDataComponents.SERVICE.get(), service);
        }
        engine = null;
        condition = 1.0F;
        service = com.reiko.cars.service.Service.NEW;
        turned = 0;
        changed();
        return stack;
    }

    /** Rolls the engine over a quarter turn, to get at its other side. */
    public void turnOver() {
        turned = (turned + 1) % 4;
        changed();
    }

    /** 0 empty, 1 for a bare block, up to 15 for a finished engine. */
    int signal() {
        if (engine == null) {
            return 0;
        }
        int slots = Engines.slots(engine.part()).size();
        return Engines.isFinished(engine) ? 15 : 1 + 13 * engine.inside().size() / slots;
    }

    private void changed() {
        setChanged();
        if (level == null || level.isClientSide || !level.getBlockState(worldPosition).is(getBlockState().getBlock())) {
            return; // (or it's on its way out, with its engine)
        }
        if (getBlockState().getValue(EngineStandBlock.LOADED) != (engine != null)) {
            level.setBlock(worldPosition, getBlockState().setValue(EngineStandBlock.LOADED, engine != null), 3);
        }
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    // ---- turning it over, on the client ----

    /** Moves what's shown on toward where it's turned to. Client side, every tick. */
    public void clientTick() {
        shownBefore = shown;
        float to = turned * 90.0F;
        shown = Mth.approachDegrees(shown, to, 9.0F);
        if (!shownOnce) {
            shownOnce = true;
            shown = shownBefore = to;
        }
    }

    /** How far over the engine is, in degrees. */
    public float roll(float partialTick) {
        return shownBefore + Mth.wrapDegrees(shown - shownBefore) * partialTick;
    }

    // ---- working on it, by the rules in Assembly ----

    @Override
    public Build build() {
        return engine == null ? Build.EMPTY : engine.inside();
    }

    @Override
    public void setBuild(Build build) {
        if (engine != null) {
            engine = engine.withInside(build);
            changed();
        }
    }

    @Override
    public Layout layout() {
        if (engine == null) {
            throw new IllegalStateException("There's no engine on this stand");
        }
        if (layout == null || layoutFor != engine) {
            layout = Layout.of(engine);
            layoutFor = engine;
        }
        return layout;
    }

    @Override
    public Spot spot() {
        return spot(1.0F);
    }

    /** Where the engine is, with its back against the post. */
    public Spot spot(float partialTick) {
        Direction facing = getBlockState().getValue(HorizontalDirectionalBlock.FACING);
        boolean small = engine != null && engine.part().isCase();
        double pixel = SCALE * (small ? engine.part().isTurboCore() ? 2.6 : engine.part().isBlowerCase() ? 1.6 : engine.part().isFuelCase() || engine.part().isWaterPump() ? 2.2 : engine.part().isOwnBottle() ? 1.5 : engine.part().isStage() ? 2.6 : engine.part().isRadiatorCore() ? 1.1 : 1.3 : 1.0) / 16.0; // (a turbo's no bigger than a football, and a carburetor than a loaf)
        boolean about = small && (engine.part().kind() == PartKind.DIFFERENTIAL || engine.part().isCoolingCase()); // (an axle's open at the back; and that's where a fan goes)
        boolean middle = about && !engine.part().isRadiatorCore() || small && (engine.part().isTurboCore() || engine.part().isFuelCase() || engine.part().isNitrousCase());
        FrameKind.EngineSize size = engine == null ? null : FrameKind.engine(engine.part());
        // Its back at the plate, whatever its length; and its crank in line with the pivot.
        boolean blower = engine != null && engine.part().isBlowerCase();
        double ahead = (size == null ? 0.0 : ((engine.part().isOwnBottle() ? NitrousShapes.half(engine) : size.half()) + (blower ? BlowerShapes.grown(engine) : 0.0F)) * pixel) - BACK;
        Vec3 at = Vec3.atBottomCenterOf(worldPosition).add(facing.getStepX() * ahead, HEIGHT, facing.getStepZ() * ahead);
        return new Spot(at, facing.toYRot() + (about ? 180.0F : 0.0F), pixel, level != null && level.isClientSide ? roll(partialTick) : turned * 90.0F, middle ? 0.0F : blower ? BlowerShapes.axis(engine.part()) : small && engine.part().isRadiatorCore() ? CoolingShapes.axis(engine) : AXIS);
    }

    /** How high the crank is in an engine's own shape, in its pixels. */
    public static final float AXIS = 3.4F;

    @Override
    public Vec3 middle() {
        return Vec3.atCenterOf(worldPosition);
    }

    @Override
    public Level workLevel() {
        return level;
    }

    @Override
    public boolean isGone() {
        return isRemoved() || engine == null;
    }

    @Override
    public boolean isInReach(Player player) {
        double reach = player.blockInteractionRange() + 2.0;
        return player.distanceToSqr(middle()) <= reach * reach;
    }

    @Override
    @Nullable
    public Component mayNot(Player player) {
        return player.mayBuild() ? null : Component.translatable("custom.reikocars.may_not");
    }

    @Override
    @Nullable
    public Component refusal(PartSlot slot, Fitted fitted) {
        if (engine == null) {
            return Component.translatable("custom.reikocars.stand_wants_block");
        }
        Component no = Engines.refusal(engine, slot, fitted.part());
        return no != null ? no : engine.part().isTurboCore() ? Turbos.unfit(engine.part(), fitted) : engine.part().isBlowerCase() ? com.reiko.cars.blower.Blowers.unfit(engine.part(), fitted) : engine.part().isFuelCase() ? FuelSystems.wrongSize(engine.part(), fitted) : engine.part().isCoolingCase() ? com.reiko.cars.cooling.CoolingSystem.wrongSize(engine, fitted) : null;
    }

    @Override
    @Nullable
    public PartSlot slotFor(CustomPart part, Vec3 from, Vec3 way) {
        PartSlot slot = engine == null ? PartSlot.of(part.kind()).getFirst() : Cases.slotFor(engine, part);
        return slot.isInside() ? slot : null;
    }

    @Override
    @Nullable
    public Component stuck(PartSlot slot) {
        return engine == null ? null : Engines.stuck(engine, slot);
    }

    /** An engine's as worn as its pistons are. */
    @Override
    public void settle(PartSlot slot, ItemStack stack) {
        if (slot == PartSlot.PISTONS) {
            condition = stack.getOrDefault(ModDataComponents.PART_CONDITION.get(), 1.0F);
        }
    }

    @Override
    public List<ItemStack> takeOff(PartSlot slot) {
        if (engine == null || !engine.inside().has(slot)) {
            return List.of();
        }
        ItemStack stack = CustomPartItem.stack(engine.inside().get(slot));
        if (slot == PartSlot.PISTONS && condition < 0.995F) {
            stack.set(ModDataComponents.PART_CONDITION.get(), Math.round(condition * 100.0F) / 100.0F);
            condition = 1.0F;
        }
        setBuild(engine.inside().without(slot));
        return List.of(stack);
    }

    @Override
    public int baseColor() {
        return engine == null ? 0 : engine.color();
    }

    @Override
    public void setBaseColor(int color) {
        if (engine != null) {
            engine = engine.withColor(color);
            changed();
        }
    }

    @Override
    public int rust(@Nullable PartSlot slot) {
        Fitted fitted = slot == null ? engine : build().get(slot);
        return fitted == null ? Rust.CLEAN : fitted.rust();
    }

    @Override
    public int rustLeft() {
        return build().rusty() + (rust(null) > Rust.CLEAN ? 1 : 0);
    }

    @Override
    @Nullable
    public Component hidden(@Nullable PartSlot slot) {
        return slot == null ? null : stuck(slot);
    }

    @Override
    public boolean brush(@Nullable PartSlot slot, boolean atOnce) {
        if (engine == null || !atOnce && !brushing.stroke(slot)) {
            return false;
        }
        int left = atOnce ? Rust.CLEAN : rust(slot) - 1;
        if (slot == null) {
            engine = engine.withRust(left);
            changed();
        } else {
            setBuild(build().with(slot, build().get(slot).withRust(left)));
        }
        return true;
    }

    @Override
    public List<BuildStats.Problem> problems() {
        return engine == null ? List.of() : Engines.problems(engine);
    }

    @Override
    public Component slotName(PartSlot slot) {
        return engine == null ? slot.displayName() : Engines.slotName(engine.part(), slot);
    }

    @Override
    public Component workName() {
        return engine == null ? getBlockState().getBlock().getName() : Engines.name(engine);
    }

    @Override
    public void worked(Player player) {
        if (engine != null && Engines.isFinished(engine)) {
            player.displayClientMessage(Component.translatable("custom.reikocars.engine_ready", Engines.name(engine)), true);
            if (player instanceof ServerPlayer builder && engine.part().isCase()) {
                com.reiko.cars.advancement.CarAdvancements.award(builder, switch (engine.part().kind()) {
                    case TRANSMISSION -> "gearbox_builder";
                    case DRIVETRAIN -> "driveline_builder";
                    case BOOST -> engine.part().isBlowerCase() ? "blower_builder" : "turbo_builder";
                    case INTAKE -> engine.part().isCarburetor() ? "carb_builder" : "injection_builder";
                    case PUMP -> "pump_builder";
                    case NITROUS -> "bottle_builder";
                    case NITROUS_STAGE -> "stage_builder";
                    case RADIATOR -> "radiator_builder";
                    case WATER_PUMP -> "waterpump_builder";
                    default -> "axle_builder";
                });
            } else if (player instanceof ServerPlayer builder) {
                com.reiko.cars.advancement.CarAdvancements.award(builder, "engine_builder");
                if (Engines.isMotor(engine.part())) {
                    com.reiko.cars.advancement.CarAdvancements.award(builder, "motor_builder");
                }
                if (engine.part().isBike()) {
                    com.reiko.cars.advancement.CarAdvancements.award(builder, "bike_engine_builder");
                }
                if (Engines.isTwoStroke(engine.part())) {
                    com.reiko.cars.advancement.CarAdvancements.award(builder, "two_stroke_builder");
                }
            }
        }
    }

    // ---- saving, and telling clients ----

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && level.isClientSide) {
            IN_SIGHT.add(this);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        IN_SIGHT.remove(this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (engine != null) {
            Fitted.CODEC.encodeStart(NbtOps.INSTANCE, engine).result().ifPresent(saved -> tag.put(ENGINE, saved));
            tag.putFloat(WORN, condition);
            com.reiko.cars.service.Service.save(tag, service);
            tag.putInt(TURNED, turned);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        engine = tag.contains(ENGINE) ? Fitted.CODEC.parse(NbtOps.INSTANCE, tag.get(ENGINE)).result().orElse(null) : null;
        condition = tag.contains(WORN) ? tag.getFloat(WORN) : 1.0F;
        service = com.reiko.cars.service.Service.load(tag);
        turned = Math.floorMod(tag.getInt(TURNED), 4);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
