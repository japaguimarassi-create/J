package com.originalverse.structure;

import com.originalverse.entity.OriginalVerseCreature;
import com.originalverse.entity.OriginalVerseNpc;
import com.originalverse.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class StructureService {
    private StructureService() { }

    public static int build(ServerPlayer player, String id) {
        StructureCatalog.Definition definition = StructureCatalog.find(id);
        if (definition == null) {
            player.sendSystemMessage(Component.literal("Estrutura desconhecida. Use /originalverse structures."));
            return 0;
        }

        ServerLevel level = player.serverLevel();
        Vec3 forward = new Vec3(player.getLookAngle().x, 0, player.getLookAngle().z);
        if (forward.lengthSqr() < 0.001) forward = new Vec3(0, 0, 1);
        forward = forward.normalize();

        BlockPos center = player.blockPosition().offset(
                (int) Math.round(forward.x * 7.0), -1,
                (int) Math.round(forward.z * 7.0));
        int radius = Math.max(definition.width(), definition.depth()) / 2 + 1;
        int maxY = center.getY() + definition.height() + 2;

        if (center.getY() <= level.getMinBuildHeight() || maxY >= level.getMaxBuildHeight()) {
            player.sendSystemMessage(Component.literal("Não há espaço vertical suficiente para construir aqui."));
            return 0;
        }

        BlockPos min = center.offset(-radius, 0, -radius);
        BlockPos max = center.offset(radius, definition.height() + 2, radius);
        if (!level.getWorldBorder().isWithinBounds(min) || !level.getWorldBorder().isWithinBounds(max)) {
            player.sendSystemMessage(Component.literal("A estrutura ficaria fora dos limites do mundo."));
            return 0;
        }
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (!level.hasChunkAt(pos)) {
                player.sendSystemMessage(Component.literal("Carregue a área ao redor antes de construir a estrutura."));
                return 0;
            }
        }

        switch (definition.kind()) {
            case "outpost" -> buildOutpost(level, center);
            case "nest" -> buildNest(level, center);
            case "arena" -> buildArena(level, center);
            case "shrine" -> buildShrine(level, center);
            default -> {
                player.sendSystemMessage(Component.literal("Tipo de estrutura sem construtor registrado."));
                return 0;
            }
        }

        int npcCount = 0;
        for (int i = 0; i < definition.npcs().size(); i++) {
            OriginalVerseNpc npc = ModEntities.NPC.get().create(level);
            if (npc == null) continue;
            npc.setArchetype(definition.npcs().get(i));
            double offset = (i - (definition.npcs().size() - 1) / 2.0) * 2.0;
            npc.moveTo(center.getX() + offset, center.getY() + 1, center.getZ() + 1,
                    player.getYRot(), 0);
            level.addFreshEntity(npc);
            npcCount++;
        }

        int creatureCount = 0;
        for (int i = 0; i < definition.creatures().size(); i++) {
            OriginalVerseCreature creature = ModEntities.CREATURE.get().create(level);
            if (creature == null) continue;
            creature.setCreatureId(definition.creatures().get(i));
            creature.setPersistenceRequired();
            double angle = (Math.PI * 2.0 * i) / Math.max(1, definition.creatures().size());
            double distance = definition.kind().equals("arena") ? 4.5 : 3.5;
            creature.moveTo(center.getX() + Math.cos(angle) * distance, center.getY() + 1,
                    center.getZ() + Math.sin(angle) * distance, player.getYRot(), 0);
            level.addFreshEntity(creature);
            creatureCount++;
        }

        player.sendSystemMessage(Component.literal("Estrutura construída: " + definition.name()
                + " | NPCs: " + npcCount + " | criaturas: " + creatureCount + "."));
        return 1;
    }

    private static void buildOutpost(ServerLevel level, BlockPos c) {
        fill(level, c, -5, 0, -5, 5, 0, 5, Blocks.SPRUCE_PLANKS.defaultBlockState());
        fill(level, c, -5, 1, -5, 5, 3, -5, Blocks.STONE_BRICKS.defaultBlockState());
        fill(level, c, -5, 1, 5, 5, 3, 5, Blocks.STONE_BRICKS.defaultBlockState());
        fill(level, c, -5, 1, -4, -5, 3, 4, Blocks.STONE_BRICKS.defaultBlockState());
        fill(level, c, 5, 1, -4, 5, 3, 4, Blocks.STONE_BRICKS.defaultBlockState());
        fill(level, c, -5, 4, -5, 5, 4, 5, Blocks.SPRUCE_PLANKS.defaultBlockState());
        clear(level, c, -1, 1, -5, 1, 2, -5);
        for (int x : new int[]{-5, 5}) for (int z : new int[]{-5, 5})
            fill(level, c, x, 1, z, x, 4, z, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState());
        place(level, c, -3, 2, -3, Blocks.LANTERN.defaultBlockState());
        place(level, c, 3, 2, -3, Blocks.LANTERN.defaultBlockState());
        place(level, c, -3, 1, 3, Blocks.CRAFTING_TABLE.defaultBlockState());
        place(level, c, 3, 1, 3, Blocks.CAMPFIRE.defaultBlockState());
        place(level, c, 0, 1, 0, Blocks.SMITHING_TABLE.defaultBlockState());
    }

    private static void buildNest(ServerLevel level, BlockPos c) {
        for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) {
            if (x * x + z * z <= 40) place(level, c, x, 0, z, Blocks.DEEPSLATE_TILES.defaultBlockState());
            if (x * x + z * z >= 29 && x * x + z * z <= 42) {
                place(level, c, x, 1, z, Blocks.COBBLED_DEEPSLATE.defaultBlockState());
                if ((x + z) % 3 == 0) place(level, c, x, 2, z, Blocks.BASALT.defaultBlockState());
            }
        }
        place(level, c, 0, 1, 0, Blocks.MAGMA_BLOCK.defaultBlockState());
        place(level, c, 0, 2, 0, Blocks.SOUL_FIRE.defaultBlockState());
        for (int[] p : new int[][]{{-3,-3},{3,-3},{-3,3},{3,3}})
            place(level, c, p[0], 1, p[1], Blocks.SHROOMLIGHT.defaultBlockState());
    }

    private static void buildArena(ServerLevel level, BlockPos c) {
        fill(level, c, -8, 0, -8, 8, 0, 8, Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
        for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) {
            if (x * x + z * z >= 49 && x * x + z * z <= 74)
                place(level, c, x, 1, z, Blocks.OBSIDIAN.defaultBlockState());
            if (x * x + z * z <= 4)
                place(level, c, x, 1, z, Blocks.CRYING_OBSIDIAN.defaultBlockState());
        }
        for (int[] p : new int[][]{{-6,-6},{6,-6},{-6,6},{6,6}}) {
            fill(level, c, p[0], 1, p[1], p[0], 5, p[1], Blocks.POLISHED_BLACKSTONE.defaultBlockState());
            place(level, c, p[0], 6, p[1], Blocks.SOUL_LANTERN.defaultBlockState());
        }
        place(level, c, 0, 1, 0, Blocks.CRYING_OBSIDIAN.defaultBlockState());
    }

    private static void buildShrine(ServerLevel level, BlockPos c) {
        fill(level, c, -4, 0, -4, 4, 0, 4, Blocks.QUARTZ_BLOCK.defaultBlockState());
        fill(level, c, -3, 1, -3, 3, 1, 3, Blocks.SMOOTH_QUARTZ.defaultBlockState());
        for (int[] p : new int[][]{{-3,-3},{3,-3},{-3,3},{3,3}}) {
            fill(level, c, p[0], 2, p[1], p[0], 4, p[1], Blocks.QUARTZ_PILLAR.defaultBlockState());
            place(level, c, p[0], 5, p[1], Blocks.SEA_LANTERN.defaultBlockState());
        }
        place(level, c, 0, 2, 0, Blocks.BEACON.defaultBlockState());
        place(level, c, 0, 1, 2, Blocks.GLOWSTONE.defaultBlockState());
    }

    private static void fill(ServerLevel level, BlockPos center, int x1, int y1, int z1,
                              int x2, int y2, int z2, BlockState state) {
        for (int x = x1; x <= x2; x++) for (int y = y1; y <= y2; y++)
            for (int z = z1; z <= z2; z++) place(level, center, x, y, z, state);
    }

    private static void clear(ServerLevel level, BlockPos center, int x1, int y1, int z1,
                              int x2, int y2, int z2) {
        fill(level, center, x1, y1, z1, x2, y2, z2, Blocks.AIR.defaultBlockState());
    }

    private static void place(ServerLevel level, BlockPos center, int x, int y, int z, BlockState state) {
        BlockPos position = center.offset(x, y, z);
        if (level.getWorldBorder().isWithinBounds(position) && level.isInWorldBounds(position)
                && level.hasChunkAt(position)) {
            level.setBlock(position, state, 3);
        }
    }
}
