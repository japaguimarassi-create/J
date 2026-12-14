package com.originalverse.registry;

import com.originalverse.OriginalVerse;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.eventbus.api.IEventBus;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, OriginalVerse.MOD_ID);
    private static final Map<String, RegistryObject<Block>> ENTRIES = new LinkedHashMap<>();

    public static final RegistryObject<Block> ASHSTONE = solid("ashstone", MapColor.COLOR_BLACK, 2.0F);
    public static final RegistryObject<Block> ASHSTONE_BRICKS = solid("ashstone_bricks", MapColor.COLOR_GRAY, 2.2F);
    public static final RegistryObject<Block> CINERITE_ORE = solid("cinerite_ore", MapColor.COLOR_BLACK, 3.0F);
    public static final RegistryObject<Block> DEEP_CINERITE_ORE = solid("deep_cinerite_ore", MapColor.COLOR_BLACK, 4.0F);
    public static final RegistryObject<Block> EMBERGLASS_BLOCK = solid("emberglass_block", MapColor.COLOR_CYAN, 1.0F);
    public static final RegistryObject<Block> EMBERGLASS_TILES = solid("emberglass_tiles", MapColor.COLOR_CYAN, 1.2F);
    public static final RegistryObject<Block> SPIRIT_SOIL = solid("spirit_soil", MapColor.COLOR_GREEN, 0.7F);
    public static final RegistryObject<Block> SPIRIT_MOSS = solid("spirit_moss", MapColor.COLOR_GREEN, 0.6F);
    public static final RegistryObject<Block> FUNGAL_STONE = solid("fungal_stone", MapColor.COLOR_BROWN, 1.8F);
    public static final RegistryObject<Block> FUNGAL_GROWTH = solid("fungal_growth", MapColor.COLOR_GREEN, 0.8F);
    public static final RegistryObject<Block> CRYSTAL_SLATE = solid("crystal_slate", MapColor.COLOR_LIGHT_BLUE, 2.2F);
    public static final RegistryObject<Block> PRISM_CLUSTER = solid("prism_cluster", MapColor.COLOR_LIGHT_BLUE, 1.5F);
    public static final RegistryObject<Block> ABYSSAL_ROCK = solid("abyssal_rock", MapColor.COLOR_BLUE, 3.0F);
    public static final RegistryObject<Block> ABYSSAL_BRICKS = solid("abyssal_bricks", MapColor.COLOR_BLUE, 2.4F);
    public static final RegistryObject<Block> FERROUS_ORE = solid("ferrous_ore", MapColor.METAL, 3.0F);
    public static final RegistryObject<Block> FERROUS_BLOCK = solid("ferrous_block", MapColor.METAL, 4.0F);
    public static final RegistryObject<Block> RUNE_BRICKS = solid("rune_bricks", MapColor.COLOR_PURPLE, 2.0F);
    public static final RegistryObject<Block> RUNE_CARVED_STONE = solid("rune_carved_stone", MapColor.COLOR_PURPLE, 2.2F);
    public static final RegistryObject<Block> WEATHERED_BONE = solid("weathered_bone", MapColor.SAND, 1.2F);
    public static final RegistryObject<Block> BONE_TILES = solid("bone_tiles", MapColor.SAND, 1.5F);
    public static final RegistryObject<Block> RESONANT_STONE = solid("resonant_stone", MapColor.COLOR_MAGENTA, 2.2F);
    public static final RegistryObject<Block> FRACTURED_STONE = solid("fractured_stone", MapColor.COLOR_PURPLE, 2.8F);
    public static final RegistryObject<Block> TIDE_CORALSTONE = solid("tide_coralstone", MapColor.COLOR_CYAN, 1.7F);
    public static final RegistryObject<Block> VERDANT_HEARTWOOD = solid("verdant_heartwood", MapColor.WOOD, 2.0F);


    public static final RegistryObject<Block> ASHSTONE_POLISHED = solid("ashstone_polished", MapColor.COLOR_GRAY, 2.4F);
    public static final RegistryObject<Block> ASHSTONE_CRACKED = solid("ashstone_cracked", MapColor.COLOR_BLACK, 2.1F);
    public static final RegistryObject<Block> ASHSTONE_CARVED = solid("ashstone_carved", MapColor.COLOR_GRAY, 2.3F);
    public static final RegistryObject<Block> CINERITE_ORE_RICH = solid("cinerite_ore_rich", MapColor.COLOR_BLACK, 3.4F);
    public static final RegistryObject<Block> EMBERGLASS_PILLAR = solid("emberglass_pillar", MapColor.COLOR_CYAN, 1.4F);
    public static final RegistryObject<Block> SPIRIT_GRASS = solid("spirit_grass", MapColor.COLOR_GREEN, 0.5F);
    public static final RegistryObject<Block> SPIRIT_FLOWER_BLOCK = solid("spirit_flower_block", MapColor.COLOR_GREEN, 0.5F);
    public static final RegistryObject<Block> SPORESTONE_BRICKS = solid("sporestone_bricks", MapColor.COLOR_BROWN, 2.0F);
    public static final RegistryObject<Block> FUNGAL_CAP_BLOCK = solid("fungal_cap_block", MapColor.COLOR_GREEN, 0.8F);
    public static final RegistryObject<Block> CRYSTAL_LATTICE = solid("crystal_lattice", MapColor.COLOR_LIGHT_BLUE, 1.2F);
    public static final RegistryObject<Block> CRYSTAL_PILLAR = solid("crystal_pillar", MapColor.COLOR_LIGHT_BLUE, 2.1F);
    public static final RegistryObject<Block> PRISM_ARCH_BLOCK = solid("prism_arch_block", MapColor.COLOR_LIGHT_BLUE, 2.0F);
    public static final RegistryObject<Block> ABYSSAL_VENT = solid("abyssal_vent", MapColor.COLOR_BLUE, 2.5F);
    public static final RegistryObject<Block> ABYSSAL_PRISM_BLOCK = solid("abyssal_prism_block", MapColor.COLOR_BLUE, 2.3F);
    public static final RegistryObject<Block> FERROUS_PLATE = solid("ferrous_plate", MapColor.METAL, 3.5F);
    public static final RegistryObject<Block> FERROUS_GRATE = solid("ferrous_grate", MapColor.METAL, 2.8F);
    public static final RegistryObject<Block> STAR_IRON_ORE = solid("star_iron_ore", MapColor.METAL, 3.6F);
    public static final RegistryObject<Block> RUNE_ARCH_BLOCK = solid("rune_arch_block", MapColor.COLOR_PURPLE, 2.5F);
    public static final RegistryObject<Block> RUNE_SEAL_BLOCK = solid("rune_seal_block", MapColor.COLOR_PURPLE, 2.4F);
    public static final RegistryObject<Block> BONE_PILLAR = solid("bone_pillar", MapColor.SAND, 1.8F);
    public static final RegistryObject<Block> RESONANT_COLUMN = solid("resonant_column", MapColor.COLOR_MAGENTA, 2.5F);
    public static final RegistryObject<Block> FRACTURE_ANCHOR_BLOCK = solid("fracture_anchor_block", MapColor.COLOR_PURPLE, 3.0F);
    public static final RegistryObject<Block> TIDE_CORAL_BLOCK = solid("tide_coral_block", MapColor.COLOR_CYAN, 1.8F);
    public static final RegistryObject<Block> HEARTWOOD_PLANKS = solid("heartwood_planks", MapColor.WOOD, 1.8F);

    private ModBlocks() { }
    private static RegistryObject<Block> solid(String id, MapColor color, float hardness) {
        RegistryObject<Block> value = BLOCKS.register(id, () -> new Block(
                BlockBehaviour.Properties.of().mapColor(color).strength(hardness, hardness * 3.0F)
                        .sound(SoundType.STONE).requiresCorrectToolForDrops()));
        ENTRIES.put(id, value);
        return value;
    }
    public static void register(IEventBus bus) { BLOCKS.register(bus); }
    public static Map<String, RegistryObject<Block>> entries() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(ENTRIES));
    }
}
