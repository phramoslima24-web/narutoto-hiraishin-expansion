package com.narutotoaddon.hiraishin.logic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/** Procura um ponto seguro (chao solido, espaco livre, sem lava/fogo/liquido, dentro da borda) perto do alvo. */
public final class SafeTeleport {

    @Nullable
    public static Vec3 findSafe(ServerLevel level, Vec3 target, Player player) {
        BlockPos base = BlockPos.containing(target.x, target.y, target.z);
        // garante o chunk carregado antes de consultar blocos
        level.getChunk(base.getX() >> 4, base.getZ() >> 4);
        int[] dys = {0, 1, -1, 2, -2, 3, -3};
        for (int r = 0; r <= 3; r++) {
            for (int dy : dys) {
                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                            continue;
                        }
                        BlockPos feet = base.offset(dx, dy, dz);
                        if (isSafeStanding(level, feet, player)) {
                            return new Vec3(feet.getX() + 0.5D, feet.getY(), feet.getZ() + 0.5D);
                        }
                    }
                }
            }
        }
        return null;
    }

    public static boolean isSafeStanding(ServerLevel level, BlockPos feet, Player player) {
        if (level.isOutsideBuildHeight(feet) || level.isOutsideBuildHeight(feet.above())) {
            return false;
        }
        if (!level.getWorldBorder().isWithinBounds(feet)) {
            return false;
        }
        if (!level.hasChunkAt(feet)) {
            return false;
        }
        BlockPos below = feet.below();
        BlockState floor = level.getBlockState(below);
        if (floor.getCollisionShape(level, below).isEmpty() || hazard(floor)) {
            return false;
        }
        if (hazard(level.getBlockState(feet)) || hazard(level.getBlockState(feet.above()))) {
            return false;
        }
        AABB box = player.getType().getDimensions().makeBoundingBox(feet.getX() + 0.5D, feet.getY(), feet.getZ() + 0.5D);
        if (!level.noCollision(player, box)) {
            return false;
        }
        return !level.containsAnyLiquid(box);
    }

    public static boolean hazard(BlockState s) {
        return s.is(Blocks.LAVA) || s.is(BlockTags.FIRE) || s.is(Blocks.CACTUS) || s.is(Blocks.MAGMA_BLOCK)
                || s.is(Blocks.SWEET_BERRY_BUSH) || s.is(Blocks.WITHER_ROSE) || s.is(Blocks.POWDER_SNOW)
                || s.is(Blocks.COBWEB) || s.is(BlockTags.CAMPFIRES) || s.is(Blocks.POINTED_DRIPSTONE);
    }

    private SafeTeleport() {
    }
}
