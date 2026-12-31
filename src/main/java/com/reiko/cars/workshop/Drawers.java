package com.reiko.cars.workshop;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.repair.RepairJobs;
import com.reiko.cars.service.ServiceItem;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/** Which drawer things go in, on a truck that sorts them, and putting them there. */
public final class Drawers {
    /** A drawer of them. */
    public enum Shelf {
        /** Everything there is, whichever drawer it's in. */
        ALL, ENGINE, WHEELS, BODY, INTERIOR, WIRING, TOOLS, OTHER;

        public Component displayName() {
            return Component.translatable("workshop.reikocars.shelf." + name().toLowerCase(Locale.ROOT));
        }

        public boolean takes(ItemStack stack) {
            return this == ALL || of(stack) == this;
        }

        /** The one {@code stack} goes in. */
        public static Shelf of(ItemStack stack) {
            CustomPart part = CustomPartItem.of(stack);
            if (part != null) {
                return of(part.kind());
            }
            if (stack.getItem() instanceof ServiceItem item) {
                return switch (item.kind) {
                    case SCAN_TOOL, SOCKET_WRENCH, PAN -> TOOLS;
                    case PADS -> WHEELS;
                    case COIL, FAULT_PART -> WIRING;
                    default -> ENGINE;
                };
            }
            com.reiko.cars.car.CarCondition.Part fixes = RepairJobs.partFor(stack);
            if (fixes != null) {
                return switch (fixes) {
                    case OIL, ENGINE -> ENGINE;
                    case TIRES, BRAKES -> WHEELS;
                    default -> BODY;
                };
            }
            if (stack.is(ModItems.FIBERGLASS_CLOTH.get()) || stack.is(ModItems.CARBON_CLOTH.get()) || stack.is(ModItems.ARAMID_CLOTH.get()) || stack.is(ModItems.EPOXY_RESIN.get())
                    || stack.is(ModItems.PANEL_MOLD.get())) { // (what panels are laid up out of, and in)
                return BODY;
            }
            boolean ours = BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals(ReikoCars.MODID);
            return stack.isDamageableItem() || ours && stack.getMaxStackSize() == 1 ? TOOLS : OTHER;
        }

        private static Shelf of(PartKind kind) {
            return switch (kind) {
                case BRAKE, BRAKE_BALANCE, RIM, TIRE, AXLE, EXTRA_AXLE, TRAILER_BRAKES -> WHEELS;
                case BATTERY -> WIRING;
                default -> switch (kind.group) {
                    case MECHANICAL, ENGINE, TURBO, COOLING, BLOWER, FUEL, NITROUS, GEARS, WILD, BIKE, FARM -> ENGINE;
                    case WHEELS, TOY_WHEELS -> WHEELS;
                    case INTERIOR, CAMPER -> INTERIOR;
                    case WIRING, ELECTRIC, SECURITY, ASSISTS, EMERGENCY -> WIRING;
                    default -> BODY;
                };
            };
        }
    }

    private Drawers() {
    }

    /** Puts {@code stack} in the first {@code size} places of {@code in}, with others like it as far as it goes; returns what's left over. */
    public static ItemStack put(Container in, int size, ItemStack stack) {
        ItemStack left = stack.copy();
        for (int slot = 0; slot < size && !left.isEmpty(); slot++) {
            ItemStack there = in.getItem(slot);
            if (!there.isEmpty() && ItemStack.isSameItemSameComponents(there, left)) {
                int fits = Math.min(left.getCount(), Math.min(in.getMaxStackSize(), there.getMaxStackSize()) - there.getCount());
                if (fits > 0) {
                    there.grow(fits);
                    left.shrink(fits);
                    in.setChanged();
                }
            }
        }
        for (int slot = 0; slot < size && !left.isEmpty(); slot++) {
            if (in.getItem(slot).isEmpty() && in.canPlaceItem(slot, left)) {
                in.setItem(slot, left);
                left = ItemStack.EMPTY;
            }
        }
        return left;
    }

    /** Whether there's any of {@code stack}'s sort in there already. */
    public static boolean has(Container in, int size, ItemStack stack) {
        for (int slot = 0; slot < size; slot++) {
            if (ItemStack.isSameItem(in.getItem(slot), stack)) {
                return true;
            }
        }
        return false;
    }
}
