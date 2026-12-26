
package com.nyekwa.seasoncycle;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class DynamicSnow {

    private static final int CHECK_INTERVAL = 200;
    private static final int SEARCH_RADIUS = 6;
    private static final int MAX_SNOW_LAYERS = 8;

    private DynamicSnow() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % CHECK_INTERVAL != 0) {
                return;
            }

            ServerLevel level = server.overworld();

            if (SeasonCycleMod.getSeason(
                    level.getOverworldClockTime())
                    != SeasonCycleMod.Season.WINTER) {
                return;
            }

            if (!level.isRaining()) {
                return;
            }

            for (ServerPlayer player :
                    server.getPlayerList().getPlayers()) {

                if (player.serverLevel() != level) {
                    continue;
                }

                BlockPos center = player.blockPosition();

                for (int x = -SEARCH_RADIUS;
                     x <= SEARCH_RADIUS; x++) {

                    for (int z = -SEARCH_RADIUS;
                         z <= SEARCH_RADIUS; z++) {

                        for (int y = 2; y <= 12; y++) {

                            BlockPos roofPos = center.offset(x, y, z);
                            BlockPos snowPos = roofPos.above();

                            if (!level.isLoaded(snowPos)) {
                                continue;
                            }

                            BlockState roof =
                                    level.getBlockState(roofPos);

                            if (roof.isAir()
                                    || !roof.isFaceSturdy(
                                    level, roofPos, Direction.UP)) {
                                continue;
                            }

                            if (!level.isRainingAt(snowPos)) {
                                continue;
                            }

                            BlockState snow =
                                    level.getBlockState(snowPos);

                            if (snow.isAir()) {
                                level.setBlock(
                                        snowPos,
                                        Blocks.SNOW.defaultBlockState(),
                                        3
                                );
                            } else if (snow.is(Blocks.SNOW)) {
                                int layers = snow.getValue(
                                        SnowLayerBlock.LAYERS);

                                if (layers < MAX_SNOW_LAYERS) {
                                    level.setBlock(
                                            snowPos,
                                            snow.setValue(
                                                SnowLayerBlock.LAYERS,
                                                layers + 1),
                                            3
                                    );
                                }
                            }
                        }
                    }
                }
            }
        });
    }
}

}


