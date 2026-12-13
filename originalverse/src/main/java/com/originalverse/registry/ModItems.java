package com.originalverse.registry;

import com.originalverse.OriginalVerse;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, OriginalVerse.MOD_ID);
    private static final Map<String, RegistryObject<Item>> ENTRIES = new LinkedHashMap<>();

    public static final RegistryObject<Item> CINARY_CORE = item("cinerary_core");
    public static final RegistryObject<Item> CINARY_SHARD = item("cinerary_shard");
    public static final RegistryObject<Item> SPIRIT_SHARD = item("spirit_shard");
    public static final RegistryObject<Item> RUNE_SEAL = item("rune_seal");
    public static final RegistryObject<Item> PRISM_FRAGMENT = item("prism_fragment");
    public static final RegistryObject<Item> ABYSSAL_PEARL = item("abyssal_pearl");
    public static final RegistryObject<Item> FERROUS_INGOT = item("ferrous_ingot");
    public static final RegistryObject<Item> RESONANT_CHIME = item("resonant_chime");
    public static final RegistryObject<Item> MYCELIUM_SPORE = item("mycelium_spore");
    public static final RegistryObject<Item> LINEAGE_TOKEN = item("lineage_token");
    public static final RegistryObject<Item> HYBRID_SIGIL = item("hybrid_sigil");
    public static final RegistryObject<Item> AWAKENING_EMBER = item("awakening_ember");


    public static final RegistryObject<Item> CINARY_DUST = item("cinerary_dust");
    public static final RegistryObject<Item> REFINED_CINERITE = item("refined_cinerite");
    public static final RegistryObject<Item> ASHGLASS_SHARD = item("ashglass_shard");
    public static final RegistryObject<Item> SPIRIT_ESSENCE_VIAL = item("spirit_essence_vial");
    public static final RegistryObject<Item> ANCIENT_RUNE = item("ancient_rune");
    public static final RegistryObject<Item> PRISM_CORE = item("prism_core");
    public static final RegistryObject<Item> ABYSSAL_SCALE = item("abyssal_scale");
    public static final RegistryObject<Item> STAR_IRON_INGOT = item("star_iron_ingot");
    public static final RegistryObject<Item> RESONANT_TUNING_FORK = item("resonant_tuning_fork");
    public static final RegistryObject<Item> MYCELIAL_SEED = item("mycelial_seed");
    public static final RegistryObject<Item> VOID_FRAGMENT = item("void_fragment");
    public static final RegistryObject<Item> DRACONIC_FANG = item("draconic_fang");

    private ModItems() { }
    private static RegistryObject<Item> item(String id) {
        RegistryObject<Item> value = ITEMS.register(id, () -> new Item(new Item.Properties()));
        ENTRIES.put(id, value);
        return value;
    }
    public static void register(IEventBus bus) { ITEMS.register(bus); }
    public static Map<String, RegistryObject<Item>> entries() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(ENTRIES));
    }
}
