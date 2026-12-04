package net.pantrymoth.fallingstarsredux.event;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.pantrymoth.fallingstarsredux.Config;
import net.pantrymoth.fallingstarsredux.entity.ModEntities;
import net.pantrymoth.fallingstarsredux.entity.custom.StarEntity;

@EventBusSubscriber(modid = "fallingstarsredux")
public class StarSpawner {

    public static final GameRules.Key<GameRules.IntegerValue> STAR_SPAWN_CHANCE = GameRules.register(
            "starSpawnChance",
            GameRules.Category.SPAWNING,
            GameRules.IntegerValue.create(10)
    );

    public static final GameRules.Key<GameRules.IntegerValue> STAR_SPAWN_INTERVAL = GameRules.register(
            "starSpawnInterval",
            GameRules.Category.SPAWNING,
            GameRules.IntegerValue.create(1200)
    );

    private static final double MIN_SPAWN_DISTANCE = 64;
    private static final double MAX_SPAWN_DISTANCE = 180;
    private static final double SPAWN_HEIGHT_OFFSET = 180;

    private static final int MAX_SPAWN_ATTEMPTS = 10;
    private static final double TERMINAL_VELOCITY_Y = -1.96;

    public static void registerGameRules() {
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        int checkInterval = Math.max(1, level.getGameRules().getInt(STAR_SPAWN_INTERVAL));

        if (level.dimension() != Level.OVERWORLD || level.getGameTime() % checkInterval != 0) {
            return;
        }

        long timeOfDay = level.getDayTime() % 24000L;
        if (timeOfDay < 14000L || timeOfDay > 20000L) {
            return;
        }

        for (ServerPlayer player : level.players()) {
            if (player.isSpectator()) {
                continue;
            }

            if (!isPlayerOutside(level, player.blockPosition())) {
                continue;
            }

            double effectiveChance = calculateSpawnChance(level, player);

            if (level.random.nextDouble() < effectiveChance) {
                spawnStarNearPlayer(level, player);
            }
        }
    }

    private static boolean isPlayerOutside(ServerLevel level, BlockPos playerPos) {
        if (level.canSeeSky(playerPos)) {
            return true;
        }

        int surfaceY = level.getHeight(Heightmap.Types.WORLD_SURFACE, playerPos.getX(), playerPos.getZ());
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(playerPos.getX(), playerPos.getY(), playerPos.getZ());

        for (int y = playerPos.getY(); y < surfaceY; y++) {
            cursor.setY(y);
            BlockState state = level.getBlockState(cursor);

            if (state.isAir() || state.is(BlockTags.LEAVES) || !state.canOcclude()) {
                continue;
            }

            return false;
        }

        return true;
    }

    private static double calculateSpawnChance(ServerLevel level, ServerPlayer player) {
        int rulePercent = level.getGameRules().getInt(STAR_SPAWN_CHANCE);
        if (rulePercent <= 0) {
            return 0.0;
        }
        double baseChance = rulePercent / 100.0;

        BlockPos respawnPos = player.getRespawnPosition();
        ResourceKey<Level> respawnDim = player.getRespawnDimension();

        if (respawnPos == null || respawnDim != level.dimension()) {
            respawnPos = level.getSharedSpawnPos();
        }

        double distFromHome = Math.sqrt(player.blockPosition().distSqr(respawnPos));

        double minDist = Config.SPEC.isLoaded() ? Config.MIN_RESPAWN_BONUS_DIST.get() : 100.0;
        double maxDist = Config.SPEC.isLoaded() ? Config.MAX_RESPAWN_BONUS_DIST.get() : 1000.0;
        double maxMult = Config.SPEC.isLoaded() ? Config.MAX_RESPAWN_BONUS_MULT.get() : 0.15;

        double range = maxDist - minDist;
        double factor = range > 0
                ? Mth.clamp((distFromHome - minDist) / range, 0.0, 1.0)
                : (distFromHome >= minDist ? 1.0 : 0.0);

        double multiplier = 1.0 + (factor * maxMult);
        return baseChance * multiplier;
    }

    private static void spawnStarNearPlayer(ServerLevel level, ServerPlayer player) {
        RandomSource random = level.random;

        for (int attempt = 0; attempt < MAX_SPAWN_ATTEMPTS; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double distance = Mth.lerp(random.nextDouble(), MIN_SPAWN_DISTANCE, MAX_SPAWN_DISTANCE);

            double spawnX = player.getX() + Math.cos(angle) * distance;
            double spawnZ = player.getZ() + Math.sin(angle) * distance;

            if (isOverLiquid(level, Mth.floor(spawnX), Mth.floor(spawnZ))) {
                continue;
            }

            double spawnY = Math.min(player.getY() + SPAWN_HEIGHT_OFFSET, level.getMaxBuildHeight() - 5);

            StarEntity star = new StarEntity(ModEntities.STAR.get(), level);
            star.setPos(spawnX, spawnY, spawnZ);
            star.setDeltaMovement(new Vec3(0.0, TERMINAL_VELOCITY_Y, 0.0));

            level.addFreshEntity(star);
            return;
        }
    }

    private static boolean isOverLiquid(ServerLevel level, int x, int z) {
        int surfaceY = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
        BlockPos surfacePos = new BlockPos(x, surfaceY, z);
        FluidState fluidState = level.getFluidState(surfacePos);
        return fluidState.is(FluidTags.WATER) || fluidState.is(FluidTags.LAVA);
    }
}
