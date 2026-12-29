package com.reiko.cars.mixin;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** How long what a player's riding has been off the ground for: a server that doesn't allow flying throws them out after four seconds, tornado or no. */
@Mixin(ServerGamePacketListenerImpl.class)
public interface VehicleFloatAccessor {
    @Accessor("aboveGroundVehicleTickCount")
    void reikocars$setVehicleFloating(int ticks);
}
