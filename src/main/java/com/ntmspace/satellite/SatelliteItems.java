package com.ntmspace.satellite;

import com.hbm.items.ISatChip;
import com.hbm.saveddata.satellites.Satellite;
import com.hbm.saveddata.satellites.SatelliteType;
import com.hbm.saveddata.satellites.XSatelliteRegistry;
import com.ntmspace.orbit.Orbit;
import com.ntmspace.orbit.OrbitalStation;
import com.ntmspace.rocket.RocketParts;
import dev.golem.core.world.Compat;
import dev.golem.core.world.ItemClicks;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A satellite's settings on sneak-use and deployment from a station for payloads of at most sixteen tonnes. */
public final class SatelliteItems {

    private static final int HAND_LAUNCH_MASS = 16_000;
    private static boolean installed;

    private SatelliteItems() {}

    public static synchronized void init() {
        if (installed) return;
        installed = true;
        SatelliteSettings.init();
        ItemClicks.register((player, hand) -> {
            var stack = player.getItemInHand(hand);
            return use(stack, XSatelliteRegistry.typeFor(stack), player.level(), player, hand);
        });
    }

    public static boolean byHand(SatelliteType type) {
        var part = RocketParts.get(XSatelliteRegistry.stackFor(type));
        return part != null && part.mass() <= HAND_LAUNCH_MASS;
    }

    public static InteractionResult use(ItemStack stack, SatelliteType type, Level level, Player player, InteractionHand hand) {
        if (player.isSpectator() || player.getItemInHand(hand) != stack || stack.isEmpty()
                || XSatelliteRegistry.typeFor(stack) != type) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (type == null || !SpaceSatellites.hasSettings(type)) return InteractionResult.TRY_WITH_EMPTY_HAND;

        if (player.isShiftKeyDown()) {
            if (player instanceof ServerPlayer serverPlayer) SatelliteSettings.open(serverPlayer, hand);
            return InteractionResult.SUCCESS;
        }

        if (!byHand(type) || !Orbit.inOrbit(level)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (level instanceof ServerLevel server) {
            var station = OrbitalStation.getStationFromPosition(server.getServer(), player.getBlockX(), player.getBlockZ());
            var target = server.getServer().getLevel(Orbit.levelOf(station.orbiting));
            if (target == null) return InteractionResult.TRY_WITH_EMPTY_HAND;
            Satellite.orbit(target, stack, ISatChip.getFreqS(stack), player.getX(), player.getY(), player.getZ());
            Compat.systemMessage(player, Component.translatable("chat.ntmspace.satellite.launched"));
        }
        stack.shrink(1);
        return InteractionResult.SUCCESS;
    }
}
