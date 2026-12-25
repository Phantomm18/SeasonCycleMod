package com.nyekwa.seasoncycle;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.commands.Commands;
import net.minecraft.world.level.Level;

public final class SeasonCycleMod implements ModInitializer {
    public static final String MOD_ID = "seasoncycle";
    // One season lasts 7 Minecraft days; all four seasons repeat every 28 days.
    private static final long DAYS_PER_SEASON = 7L;
    private static final long TICKS_PER_DAY = 24000L;
    private static long lastSeasonIndex = Long.MIN_VALUE;

    public enum Season { SPRING, SUMMER, AUTUMN, WINTER }

    public static Season getSeason(long worldTime) {
        long day = Math.floorDiv(worldTime, TICKS_PER_DAY);
        int index = (int) Math.floorMod(Math.floorDiv(day, DAYS_PER_SEASON), 4);
        return Season.values()[index];
    }

    public static Component seasonText(long worldTime) {
        Season season = getSeason(worldTime);
        String description = switch (season) {
            case SPRING -> "Spring — the world begins to bloom";
            case SUMMER -> "Summer — warm and green";
            case AUTUMN -> "Autumn — golden leaves and cool days";
            case WINTER -> "Winter — snow season";
        };
        return Component.literal("[Season Cycle] " + description);
    }

    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(this::onServerTick);
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(Commands.literal("season")
                .executes(context -> {
                    MinecraftServer server = context.getSource().getServer();
                    Level level = server.overworld();
                    context.getSource().sendSuccess(() -> seasonText(level.getOverworldClockTime()), false);
                    return 1;
                })
                .then(Commands.literal("next")
                    .executes(context -> {
                        MinecraftServer server = context.getSource().getServer();
                        long day = Math.floorDiv(server.overworld().getOverworldClockTime(), TICKS_PER_DAY);
                        Season current = getSeason(server.overworld().getOverworldClockTime());
                        Season next = Season.values()[(current.ordinal() + 1) % 4];
                        context.getSource().sendSuccess(() -> Component.literal("Next season: " + next.name()), false);
                        return 1;
                    }))));
    }

    private void onServerTick(MinecraftServer server) {
        if (server.overworld() == null) return;
        long time = server.overworld().getOverworldClockTime();
        long day = Math.floorDiv(time, TICKS_PER_DAY);
        long seasonIndex = Math.floorDiv(day, DAYS_PER_SEASON);
        if (lastSeasonIndex != Long.MIN_VALUE && seasonIndex != lastSeasonIndex) {
            Season season = getSeason(time);
            Component message = Component.literal("A new season has arrived: " + season.name() + "!");
            for (ServerPlayer player : server.getPlayerList().getPlayers()) player.sendSystemMessage(message);
        }
        lastSeasonIndex = seasonIndex;
    }
}
