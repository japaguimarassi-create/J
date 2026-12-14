package com.originalverse.domain;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class SpeciesCatalog {
    private static final List<SpeciesDefinition> ALL = List.of(
        s("human","Human",EnergyDiscipline.NONE,50,50,75,"Frontier","Scholar","Wayfarer","Old Blood"),
        s("emberkin","Emberkin",EnergyDiscipline.CINARY_CORE,56,53,76,"Furnace","Candleflame","Wildfire","Ashen Ember"),
        s("cinerian","Cinerian",EnergyDiscipline.CINARY_CORE,72,35,68,"Volcanic Ash","Cold Ash","Black Ash","Glass Ash"),
        s("glassborn","Glassborn",EnergyDiscipline.RESONANCE,43,55,82,"Prism","Obsidian Glass","Opal","Stormglass"),
        s("mycelian","Mycelian",EnergyDiscipline.VERDANT_PULSE,54,41,79,"Grove Network","Spore Crown","Pale Hyphae","Rotwood"),
        s("abyssari","Abyssari",EnergyDiscipline.TIDAL_PRESSURE,61,58,70,"Trench","Reef","Pressure-Born","Undertow"),
        s("ferrosanguine","Ferrosanguine",EnergyDiscipline.RESONANCE,70,39,67,"Ironblood","Coppervein","Starsteel","Quicksilver"),
        s("resonant","Resonant",EnergyDiscipline.RESONANCE,49,65,83,"Bell Choir","Faultsong","Whisperwave","Thunder Pulse"),
        s("riftbound","Riftbound",EnergyDiscipline.VOID_TENSION,46,75,88,"Foldwalker","Shardskin","Far-Step","Null Seam"),
        s("verdant","Verdant",EnergyDiscipline.VERDANT_PULSE,59,47,80,"Heartwood","Thornbloom","Moss Crown","Sunleaf"),
        s("draconic","Draconic",EnergyDiscipline.MANA,77,45,86,"Wyrmcrest","Coilscale","Furnace Lung","Cloud Serpent"),
        s("astral","Astral",EnergyDiscipline.SPIRIT_ESSENCE,45,63,91,"Dawn Orbit","Moonwake","Starfall","Eclipse"),
        s("umbral","Umbral",EnergyDiscipline.VOID_TENSION,42,76,81,"Nightglass","Dusk Veil","Shade Mantle","Black Lantern"),
        s("tideborn","Tideborn",EnergyDiscipline.TIDAL_PRESSURE,55,62,72,"Saltblood","Deep Current","Foamcrest","Raincaller"),
        s("skyrend","Skyrend",EnergyDiscipline.AERIAL_FLOW,44,82,77,"Gale Wing","Stormfeather","High Thermals","Cloudpiercer"),
        s("hollowborn","Hollowborn",EnergyDiscipline.SPIRIT_ESSENCE,64,39,75,"Empty Vessel","Echo Husk","Quiet Marrow","Last Breath"),
        s("wyrmblood","Wyrmblood",EnergyDiscipline.MANA,73,48,84,"Ember Scale","Frost Scale","Verdigris Scale","Sunscale"),
        s("lumenborn","Lumenborn",EnergyDiscipline.LUMEN,47,59,89,"Beacon","Aurora","Lanternheart","White Dawn")
    );
    private static final Map<String, SpeciesDefinition> BY_ID = ALL.stream()
            .collect(Collectors.toUnmodifiableMap(SpeciesDefinition::id, Function.identity()));
    private SpeciesCatalog() { }
    private static SpeciesDefinition s(String id,String name,EnergyDiscipline energy,int v,int a,int p,String... lineages) {
        return new SpeciesDefinition(id,name,List.of(lineages),energy,v,a,p);
    }
    public static List<SpeciesDefinition> all() { return ALL; }
    public static SpeciesDefinition find(String id) { return BY_ID.get(id); }
}
