package com.originalverse.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;

import java.util.List;

public final class CreatureSpawnDirector {
    private CreatureSpawnDirector() { }

    public static String choose(ServerLevel level, BlockPos position, RandomSource random) {
        ResourceLocation biome = level.getBiome(position).unwrapKey()
                .map(key -> key.location()).orElse(new ResourceLocation("minecraft", "plains"));
        String path = biome.getPath();
        List<String> common;
        String rareBoss;
        switch (path) {
            case "badlands", "eroded_badlands", "wooded_badlands" -> {
                common = List.of("cinder_mite", "cinder_mite", "cinder_mite", "ash_colossus");
                rareBoss = "ash_colossus";
            }
            case "stony_peaks", "jagged_peaks", "frozen_peaks", "windswept_forest" -> {
                common = List.of("glass_stag", "glass_stag", "prism_matriarch");
                rareBoss = "prism_matriarch";
            }
            case "dark_forest", "old_growth_birch_forest", "mushroom_fields" -> {
                common = List.of("spore_walker", "spore_walker", "mycelial_ancestor");
                rareBoss = "mycelial_ancestor";
            }
            case "dripstone_caves", "lush_caves", "deep_dark" -> {
                common = List.of("resonant_beetle", "echo_wisp", "echo_wisp", "forgotten_oracle");
                rareBoss = "forgotten_oracle";
            }
            case "jungle", "bamboo_jungle", "sparse_jungle", "old_growth_taiga" -> {
                common = List.of("thorn_crawler", "thorn_crawler", "verdant_warden");
                rareBoss = "verdant_warden";
            }
            case "windswept_hills", "windswept_gravelly_hills", "windswept_savanna",
                    "savanna_plateau", "savanna" -> {
                common = List.of("ironback_grazer", "drakelet", "storm_ray", "storm_herald");
                rareBoss = "storm_herald";
            }
            case "meadow", "sunflower_plains", "plains", "flower_forest" -> {
                common = List.of("lumen_moth", "lumen_moth", "lumen_moth");
                rareBoss = "lumen_moth";
            }
            case "taiga", "snowy_taiga", "grove", "snowy_slopes" -> {
                common = List.of("hollow_stalker", "echo_wisp", "forgotten_oracle");
                rareBoss = "forgotten_oracle";
            }
            case "end_highlands", "end_midlands", "small_end_islands" -> {
                common = List.of("rift_hound", "rift_hound", "fracture_regent", "void_sentinel");
                rareBoss = "void_sentinel";
            }
            default -> {
                return "cinder_mite";
            }
        }
        int roll = random.nextInt(100);
        if (roll < 2) return rareBoss;
        String selected = common.get(random.nextInt(common.size()));
        if (CreatureCatalog.find(selected) == null) return "cinder_mite";
        return selected;
    }
}
