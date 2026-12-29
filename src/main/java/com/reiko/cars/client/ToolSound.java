package com.reiko.cars.client;

import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.welding.HeldToolItem;
import com.reiko.cars.welding.Torch;
import com.reiko.cars.welding.WelderItem;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/** A grinder's scream or an arc's crackle, looping where whoever's holding it is, for as long as they are. */
public final class ToolSound extends AbstractTickableSoundInstance {
    private static final Map<Player, ToolSound> PLAYING = new WeakHashMap<>();

    private final Player player;
    private final boolean arc;

    private ToolSound(Player player, boolean arc) {
        super(arc ? ModSounds.ARC.get() : ModSounds.GRIND.get(), SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
        this.player = player;
        this.arc = arc;
        this.looping = true;
        this.delay = 0;
        follow();
    }

    /** The torch {@code player} is holding to something, or null if they aren't. */
    @Nullable
    static Torch working(Player player) {
        return player.isAlive() && player.isUsingItem() && player.getUseItem().getItem() instanceof HeldToolItem ? Torch.of(player) : null;
    }

    static void tick(Minecraft minecraft) {
        PLAYING.values().removeIf(AbstractTickableSoundInstance::isStopped);
        for (Player player : minecraft.level.players()) {
            Torch torch = working(player);
            if (torch == null || torch.touching() == null && player.getUseItem().getItem() instanceof WelderItem || player.distanceToSqr(minecraft.player) > 40.0 * 40.0) {
                continue;
            }
            ToolSound sound = PLAYING.get(player);
            if (sound == null || !minecraft.getSoundManager().isActive(sound)) {
                ToolSound fresh = new ToolSound(player, player.getUseItem().getItem() instanceof WelderItem);
                PLAYING.put(player, fresh);
                minecraft.getSoundManager().play(fresh);
            }
        }
    }

    @Override
    public void tick() {
        Torch torch = player.isRemoved() ? null : working(player);
        if (torch == null || arc != player.getUseItem().getItem() instanceof WelderItem || arc && torch.touching() == null) {
            stop();
            return;
        }
        follow();
        // (A grinder that's off the metal sings a good deal higher, and quieter.)
        boolean biting = torch.touching() != null;
        volume = arc ? 0.6F : biting ? 0.7F : 0.35F;
        pitch = arc ? 0.95F + 0.1F * torch.heat(player.level().getGameTime()) : biting ? 1.0F : 1.3F;
    }

    private void follow() {
        x = player.getX();
        y = player.getEyeY() - 0.3;
        z = player.getZ();
    }
}
