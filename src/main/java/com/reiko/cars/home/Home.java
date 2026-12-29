package com.reiko.cars.home;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.bus.BenchSeatEntity;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Room;
import com.reiko.cars.trailer.CamperLife;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * What goes on in the back of a custom car that's a home, or a shop: its {@link Kitchen}, what its counter sells ({@link Ware}), and
 * whether that's open and its awning's out. Every custom car has one of these; with none of the parts on it, nothing goes on.
 *
 * <p>The parts, and where people lie, sit and stand among them, are {@link Room}'s to say. What's for sale comes out of the same
 * cupboards as everything else that's kept in the car.
 */
public final class Home {
    /** What can be sold besides anything that can be eaten: a cake, say. */
    public static final TagKey<Item> SOLD_TOO = TagKey.create(Registries.ITEM, ReikoCars.id("food_truck_wares"));

    // What it's doing, in the byte that clients are told.
    private static final int SERVING = 1;
    private static final int CAMPED = 2;
    private static final int COOKING = 4;
    private static final int MINDED = 8;
    /** Ticks between one look at what's left in the cupboards and the next. */
    private static final int TAKES_STOCK = 10;
    /** How near a wood stove somebody has to be to feel it, in blocks. */
    private static final double WARMS = 5.0;

    private final CustomCar car;
    private final Kitchen kitchen;
    private final VillagerCustomers villagers;
    /** What's for sale, on the server: in the order it was put on the menu. */
    private List<Ware> wares = new ArrayList<>();
    /** The same as clients have been told it, and what that was made out of. */
    private List<Ware> told = List.of();
    @Nullable
    private CompoundTag toldFrom;
    /** On a client: how long it's been since there was something to see come out of the roof. */
    private int puff;

    public Home(CustomCar car) {
        this.car = car;
        this.kitchen = new Kitchen(car);
        this.villagers = new VillagerCustomers(car);
    }

    public VillagerCustomers customers() {
        return villagers;
    }

    public Kitchen kitchen() {
        return kitchen;
    }

    private boolean is(int what) {
        return (car.homeFlags() & what) != 0;
    }

    private void set(int what, boolean on) {
        int flags = on ? car.homeFlags() | what : car.homeFlags() & ~what;
        if (flags != car.homeFlags()) {
            car.setHomeFlags(flags);
        }
    }

    /** Whether its counter's open. */
    public boolean isServing() {
        return is(SERVING);
    }

    /** Whether its awning's out. */
    public boolean isCamped() {
        return is(CAMPED);
    }

    /** Whether the lamps are on in there: there's somebody about. */
    public boolean isLit() {
        return isServing() || isCamped() || isCooking();
    }

    /** What packed {@code light} comes to with the lamps on. */
    public static int lit(int light) {
        return Math.max(light & 0xFFFF, 12 << 4) | light & 0xFFFF0000;
    }

    public boolean isCooking() {
        return is(COOKING);
    }

    /** Whether the kitchen's helping itself from the cupboards. */
    public boolean isMinded() {
        return is(MINDED);
    }

    public boolean has(PartSlot slot) {
        return car.build().has(slot);
    }

    private float stat(PartSlot slot, String stat) {
        CustomPart part = car.build().part(slot);
        return part == null ? 0.0F : part.stat(stat);
    }

    /** Whether {@code player} works there: whoever could open it if it were locked, or anyone at all if it's nobody's. */
    public boolean isStaff(Player player) {
        return car.owner() == null || car.holdsKeyFor(player);
    }

    /** The points called {@code name} in its room, in the world. */
    public List<Vec3> spots(String name) {
        return Room.points(car.layout(), name).stream().map(at -> PartPicker.toWorld(car, at)).toList();
    }

    // ---- somebody does something with it, on the server ----

    /** Somebody's bare hand on what's in {@code slot}, or on it while they're sneaking, for the {@code other} thing it does. */
    public void use(ServerPlayer player, PartSlot slot, boolean other) {
        if (isServing() && !isStaff(player)) { // (whatever they were pointing at, they're a customer)
            CounterMenu.open(player, car);
            return;
        }
        if (!car.canBeUsedBy(player)) {
            say(player, Component.translatable("car.reikocars.not_yours", car.ownerName()));
            return;
        }
        switch (slot) {
            case BED -> CamperLife.sleep(player, car);
            case KITCHEN, CUPBOARDS -> HomeMenu.open(player, car);
            case MENU_BOARD -> {
                if (has(PartSlot.COUNTER)) {
                    CounterMenu.open(player, car);
                } else {
                    say(player, Component.translatable("home.reikocars.no_counter"));
                }
            }
            case COUNTER -> {
                if (other || !isServing()) {
                    serve(player, !isServing());
                } else {
                    CounterMenu.open(player, car);
                }
            }
            case AWNING -> {
                int chair = other || !isCamped() ? -1 : chairAt(player);
                if (chair >= 0) {
                    sit(player, chair);
                } else {
                    camp(player, !isCamped());
                }
            }
            case NOOK -> {
                if (stat(PartSlot.NOOK, "crafts") > 0.0F) {
                    craft(player);
                } else if (stat(PartSlot.NOOK, "sits") > 0.0F) {
                    say(player, Component.translatable("home.reikocars.booth"));
                } else {
                    say(player, Component.translatable("home.reikocars.warm"));
                }
            }
            default -> {
            }
        }
    }

    /** Opens for business, or shuts. */
    public boolean serve(ServerPlayer player, boolean open) {
        if (!has(PartSlot.COUNTER) || open == isServing()) {
            return false;
        }
        if (open && !mayStop(player)) {
            return false;
        }
        if (open && car.owner() == null) {
            car.setOwner(player); // (somebody has to be paid)
        }
        set(SERVING, open);
        takeStock();
        shutter(open);
        if (open) {
            say(player, Component.translatable(wares.isEmpty() ? "home.reikocars.open_empty" : "home.reikocars.open"));
            CarAdvancements.award(player, "food_truck");
        } else {
            say(player, Component.translatable("home.reikocars.shut"));
        }
        return true;
    }

    private void shutter(boolean open) {
        noise(PartSlot.COUNTER, open ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.IRON_TRAPDOOR_CLOSE, 0.8F, 0.8F);
        if (open) {
            noise(PartSlot.COUNTER, SoundEvents.NOTE_BLOCK_BELL.value(), 0.8F, 1.6F);
        }
    }

    /** Rolls the awning out, or in. */
    public boolean camp(ServerPlayer player, boolean out) {
        if (!has(PartSlot.AWNING) || out == isCamped()) {
            return false;
        }
        if (out && !mayStop(player)) {
            return false;
        }
        set(CAMPED, out);
        noise(PartSlot.AWNING, SoundEvents.LADDER_STEP, 0.9F, out ? 0.7F : 0.6F);
        noise(PartSlot.AWNING, SoundEvents.WOOL_PLACE, 1.0F, out ? 0.8F : 0.7F);
        if (out) {
            CarAdvancements.award(player, "camped");
        }
        return true;
    }

    /** Whether it's standing where it could stay a while; tells them if it isn't. */
    private boolean mayStop(ServerPlayer player) {
        boolean parked = !car.isMoving() && !car.isPassenger() && !car.isOnDyno() && !car.isOnLift();
        if (!parked) {
            say(player, Component.translatable("home.reikocars.park_first"));
        }
        return parked;
    }

    public void mind(boolean minded) {
        set(MINDED, minded && kitchen.burners() > 0);
    }

    /** Opens the workbench: a crafting table's screen, for as long as they stay near it. */
    private void craft(ServerPlayer player) {
        player.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inventory, p) -> new CraftingMenu(id, inventory, ContainerLevelAccess.create(car.level(), car.blockPosition())) {
            @Override
            public boolean stillValid(Player who) {
                return !car.isRemoved() && has(PartSlot.NOOK) && car.isInReach(who);
            }
        }, Component.translatable("container.crafting")));
    }

    // ---- the camp ----

    /** Which of the chairs under the awning {@code player}'s looking at, or -1. */
    private int chairAt(Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 way = player.getLookAngle();
        List<Vec3> chairs = chairs();
        int best = -1;
        double nearest = 0.75;
        for (int i = 0; i < chairs.size(); i++) {
            Vec3 to = chairs.get(i).add(0.0, 0.2, 0.0).subtract(eye);
            double off = to.distanceTo(way.scale(Math.max(0.0, to.dot(way))));
            if (off < nearest && to.lengthSqr() < 30.0) {
                nearest = off;
                best = i;
            }
        }
        return best;
    }

    /** How high the seats of the chairs under an awning are, in blocks. */
    private static final double CHAIR = 7.0 / 16.0;

    /** Where people sit under the awning; nowhere while that's rolled in. */
    public List<Vec3> chairs() {
        return !isCamped() ? List.of() : spots("camp_chairs").stream().limit((long) stat(PartSlot.AWNING, "chairs")).map(at -> new Vec3(at.x, car.getY() + CHAIR, at.z)).toList();
    }

    /** Sits {@code player} in chair {@code chair}, unless there's somebody in it. */
    public void sit(ServerPlayer player, int chair) {
        List<Vec3> chairs = chairs();
        if (player.isPassenger() || player.isSleeping() || chair < 0 || chair >= chairs.size()) {
            return;
        }
        Vec3 at = chairs.get(chair);
        Level level = car.level();
        if (!level.getEntitiesOfClass(BenchSeatEntity.class, new AABB(at, at).inflate(0.4)).isEmpty()) {
            say(player, Component.translatable("trailer.reikocars.camper.chair_taken"));
            return;
        }
        BenchSeatEntity seat = BenchSeatEntity.campChair(level, at, car.getYRot() - 90.0F); // facing away from the car
        level.addFreshEntity(seat);
        if (!player.startRiding(seat, true)) {
            seat.discard();
            return;
        }
        player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,
                at.add(Vec3.directionFromRotation(0.0F, car.getYRot() - 90.0F).scale(6.0)).add(0.0, player.getEyeHeight(), 0.0));
    }

    // ---- the shop ----

    /** Whether {@code stack} is the sort of thing a food truck sells. */
    public static boolean isSold(ItemStack stack) {
        return !stack.isEmpty() && (stack.has(DataComponents.FOOD) || stack.is(SOLD_TOO));
    }

    /** How many different things there's room for on the counter. */
    public int most() {
        return (int) stat(PartSlot.COUNTER, "sells");
    }

    /** What's for sale, for how much and how many there are: as it is, on the server, and as they've been told it, on a client. */
    public List<Ware> wares() {
        if (!car.level().isClientSide) {
            return wares;
        }
        CompoundTag tag = car.menuTag();
        if (tag != toldFrom) {
            toldFrom = tag;
            told = Ware.load(tag, car.registryAccess());
        }
        return told;
    }

    /** What's in the cupboards that could be sold, and isn't on the menu: one of each. */
    public List<ItemStack> unsold() {
        List<ItemStack> out = new ArrayList<>();
        SimpleContainer cupboards = car.bed();
        for (int slot = 0; slot < car.storageRows() * 9; slot++) {
            ItemStack stack = cupboards.getItem(slot);
            if (isSold(stack) && wares.stream().noneMatch(ware -> ware.is(stack)) && out.stream().noneMatch(other -> ItemStack.isSameItemSameComponents(other, stack))) {
                out.add(stack.copyWithCount(1));
            }
        }
        return out;
    }

    private int count(ItemStack item) {
        int count = 0;
        SimpleContainer cupboards = car.bed();
        for (int slot = 0; slot < car.storageRows() * 9; slot++) {
            ItemStack stack = cupboards.getItem(slot);
            if (ItemStack.isSameItemSameComponents(stack, item)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    /** Sells {@code item} for {@code price} cents from now on, or stops selling it, for less than nothing. False if there's no more room on the menu. */
    public boolean price(ItemStack item, long price) {
        List<Ware> next = new ArrayList<>(wares);
        int at = -1;
        for (int i = 0; i < next.size(); i++) {
            at = next.get(i).is(item) ? i : at;
        }
        if (price < 0) {
            if (at >= 0) {
                next.remove(at);
            }
        } else if (at >= 0) {
            next.set(at, new Ware(next.get(at).item(), price, next.get(at).stock()));
        } else if (next.size() >= most()) {
            return false;
        } else {
            next.add(new Ware(item.copyWithCount(1), price, count(item)));
        }
        wares = next;
        tell();
        return true;
    }

    /** Takes one of {@code ware} out of the cupboards; empty if there's none left. */
    ItemStack takeOne(Ware ware) {
        SimpleContainer cupboards = car.bed();
        for (int slot = car.storageRows() * 9 - 1; slot >= 0; slot--) {
            if (ware.is(cupboards.getItem(slot))) {
                ItemStack one = cupboards.removeItem(slot, 1);
                takeStock();
                return one;
            }
        }
        return ItemStack.EMPTY;
    }

    /** Counts what's left of everything, and tells everybody if that's changed. */
    public void takeStock() {
        boolean changed = false;
        List<Ware> next = new ArrayList<>(wares.size());
        for (Ware ware : wares) {
            Ware now = ware.withStock(count(ware.item()));
            changed |= now != ware;
            next.add(now);
        }
        if (changed) {
            wares = next;
            tell();
        }
    }

    private void tell() {
        car.setMenuTag(Ware.save(wares, car.registryAccess()));
    }

    // ---- as time goes by ----

    /** On the server, a tick in which it's gone {@code blocks}. */
    public void tick(double blocks) {
        if (!Room.isLivedIn(car.build()) && kitchen.burners() == 0) {
            return;
        }
        set(COOKING, kitchen.tick(isMinded()));
        if ((isServing() || isCamped()) && (blocks > 0.05 || car.isPassenger())) { // off it goes, with whatever was out
            packUp();
        }
        if (car.tickCount % TAKES_STOCK == 0 && !wares.isEmpty()) {
            takeStock();
        }
        if (isServing()) {
            villagers.tick();
        }
        if (car.tickCount % 40 == 0 && stat(PartSlot.NOOK, "cosy") > 0.0F && car.standingStill()) {
            for (Player player : car.level().getEntitiesOfClass(Player.class, car.getBoundingBox().inflate(WARMS), Player::isAlive)) {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, true, false, true));
            }
        }
    }

    /** Shuts the counter and rolls the awning in, in a hurry. */
    private void packUp() {
        if (isServing()) {
            shutter(false);
        }
        if (isCamped()) {
            noise(PartSlot.AWNING, SoundEvents.WOOL_PLACE, 1.0F, 0.7F);
        }
        set(SERVING, false);
        set(CAMPED, false);
        if (car.getControllingPassenger() instanceof ServerPlayer driver) {
            say(driver, Component.translatable("home.reikocars.packed_up"));
        }
    }

    /** Something's just come off the stove. */
    void cooked(ItemStack what) {
        noise(kitchen.slot(), SoundEvents.NOTE_BLOCK_BELL.value(), 0.35F, 1.9F);
        if (car.level() instanceof ServerLevel level) {
            ServerPlayer owner = car.owner() == null ? null : level.getServer().getPlayerList().getPlayer(car.owner());
            if (owner != null && owner.level() == level && owner.distanceToSqr(car) < 256.0) {
                CarAdvancements.award(owner, kitchen.slot() == PartSlot.DRAWERS ? "tailgate_cooking" : "home_cooking");
            }
        }
    }

    /** Something's gone on the car, or come off it: what's no longer there isn't open, and what was on it is on the ground. */
    public void fit() {
        if (!has(PartSlot.COUNTER)) {
            set(SERVING, false);
        }
        if (!has(PartSlot.AWNING)) {
            set(CAMPED, false);
        }
        int burners = kitchen.burners();
        SimpleContainer stove = kitchen.items();
        for (int slot = 0; slot < Kitchen.SLOTS; slot++) {
            if (!stove.getItem(slot).isEmpty() && (burners == 0 || slot != Kitchen.FUEL && slot % Kitchen.MOST >= burners)) {
                car.spawnAtLocation(stove.removeItemNoUpdate(slot), 0.6F);
            }
        }
        if (burners == 0) {
            set(COOKING, false);
            set(MINDED, false);
        }
        while (wares.size() > most()) {
            wares = new ArrayList<>(wares.subList(0, most()));
            tell();
        }
    }

    /** What was on the stove, when the car's broken up. */
    public void spill() {
        net.minecraft.world.Containers.dropContents(car.level(), car, kitchen.items());
    }

    /** On a client: smoke out of the roof, and the sound of something frying. */
    public void clientTick() {
        boolean stove = stat(PartSlot.NOOK, "cosy") > 0.0F && Math.abs(car.displaySpeed()) < 0.03;
        if (!isCooking() && !stove || --puff > 0) {
            return;
        }
        puff = 7 + car.getRandom().nextInt(9);
        Vec3 hob = isCooking() && kitchen.slot() == PartSlot.DRAWERS ? drawerTop() : null;
        if (hob != null) {
            car.level().addParticle(ParticleTypes.SMOKE, hob.x, hob.y, hob.z, 0.0, 0.03, 0.0);
        }
        for (Vec3 at : spots("vent")) {
            car.level().addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y, at.z, 0.0, 0.035, 0.0);
        }
        if (isCooking() && car.getRandom().nextInt(3) == 0) {
            Vec3 at = car.partPosition(kitchen.slot());
            car.level().playLocalSound(at.x, at.y, at.z, SoundEvents.SMOKER_SMOKE, SoundSource.BLOCKS, 0.9F, 0.9F + car.getRandom().nextFloat() * 0.2F, false);
        }
    }

    /** Over the rings in a drawer that's out. */
    private Vec3 drawerTop() {
        float[] middle = car.layout().middle(PartSlot.DRAWERS, car.build().part(PartSlot.DRAWERS));
        return middle == null ? null : PartPicker.toWorld(car, new float[] {middle[0], middle[1] + 6.0F, car.frame().tail + 8.0F});
    }

    static void say(Player player, Component message) {
        player.displayClientMessage(message, true);
    }

    void noise(PartSlot slot, SoundEvent sound, float volume, float pitch) {
        Vec3 at = car.partPosition(slot);
        car.level().playSound(null, at.x, at.y, at.z, sound, SoundSource.NEUTRAL, volume, pitch);
    }

    // ---- saved ----

    public CompoundTag save() {
        CompoundTag tag = Ware.save(wares, car.registryAccess());
        if (car.homeFlags() != 0) {
            tag.putInt("Doing", car.homeFlags());
        }
        if (kitchen.burners() > 0) {
            tag.put("Kitchen", kitchen.save(car.registryAccess()));
        }
        return tag;
    }

    public void load(CompoundTag tag) {
        wares = Ware.load(tag, car.registryAccess());
        tell();
        car.setHomeFlags(tag.getInt("Doing"));
        kitchen.load(tag.getCompound("Kitchen"), car.registryAccess());
    }

    /** What's worth keeping of it when the car's put away in an item: what it sells, and for how much. */
    public CompoundTag menu() {
        return Ware.save(wares, car.registryAccess());
    }
}
