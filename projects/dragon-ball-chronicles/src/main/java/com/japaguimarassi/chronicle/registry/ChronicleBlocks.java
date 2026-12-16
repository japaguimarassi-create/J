package com.japaguimarassi.chronicle.registry;

import com.japaguimarassi.chronicle.ChronicleMod;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ChronicleBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ChronicleMod.MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ChronicleMod.MOD_ID);

    public static final RegistryObject<Block> KAME_CORAL_PLASTER = register("kame_coral_plaster",
        MapColor.COLOR_PINK, 1.6F, 6.0F, SoundType.STONE);
    public static final RegistryObject<Block> CAPSULE_COMPOSITE = register("capsule_composite",
        MapColor.QUARTZ, 2.2F, 8.0F, SoundType.METAL);
    public static final RegistryObject<Block> CAPSULE_BLUE_PANEL = register("capsule_blue_panel",
        MapColor.COLOR_BLUE, 2.0F, 8.0F, SoundType.METAL);
    public static final RegistryObject<Block> NAMEKIAN_CARVED_STONE = register("namekian_carved_stone",
        MapColor.COLOR_GREEN, 2.0F, 7.0F, SoundType.STONE);
    public static final RegistryObject<Block> RED_RIBBON_ALLOY = register("red_ribbon_alloy",
        MapColor.COLOR_RED, 3.0F, 10.0F, SoundType.METAL);
    public static final RegistryObject<Block> DIVINE_SANDSTONE = register("divine_sandstone",
        MapColor.SAND, 1.8F, 6.0F, SoundType.STONE);
    public static final RegistryObject<Block> KI_CRYSTAL_ORE = register("ki_crystal_ore",
        MapColor.COLOR_CYAN, 3.0F, 5.0F, SoundType.AMETHYST);
    public static final RegistryObject<Block> RED_TERRACE_TILE = register("red_terrace_tile",
        MapColor.COLOR_RED, 1.8F, 6.0F, SoundType.STONE);

    public static final RegistryObject<Block> KAME_CORAL_BRICK = register("kame_coral_brick",
        MapColor.COLOR_PINK, 1.6F, 6.0F, SoundType.STONE);
    public static final RegistryObject<Block> NAMEKIAN_STONE_BRICK = register("namekian_stone_brick",
        MapColor.COLOR_GREEN, 2.0F, 7.0F, SoundType.STONE);

    private ChronicleBlocks() {
    }

    private static RegistryObject<Block> register(String name, MapColor color, float hardness, float resistance, SoundType sound) {
        RegistryObject<Block> block = BLOCKS.register(name,
            () -> new Block(BlockBehaviour.Properties.of().mapColor(color).strength(hardness, resistance).sound(sound)));
        ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
    }
}
