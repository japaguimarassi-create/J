package com.japaguimarassi.arsenalanomaly;

import com.japaguimarassi.arsenalanomaly.config.ArsenalConfig;
import com.japaguimarassi.arsenalanomaly.injury.InjuryEvents;
import com.japaguimarassi.arsenalanomaly.injury.InjuryRecoveryEvents;
import com.japaguimarassi.arsenalanomaly.entity.ModEntities;
import com.japaguimarassi.arsenalanomaly.effect.ModEffects;
import com.japaguimarassi.arsenalanomaly.profile.ProfileRegistry;
import com.japaguimarassi.arsenalanomaly.profile.ProfileReloadEvents;
import com.japaguimarassi.arsenalanomaly.combat.CombatEvents;
import com.japaguimarassi.arsenalanomaly.integration.jjk.JujutsuCraftProfileProvider;
import com.japaguimarassi.arsenalanomaly.weapon.ModItems;
import com.japaguimarassi.arsenalanomaly.vengeance.VengeanceEvents;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(ArsenalAnomaly.MOD_ID)
public final class ArsenalAnomaly {
    public static final String MOD_ID = "arsenalanomaly";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public ArsenalAnomaly() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(modBus);
        ModEntities.ENTITY_TYPES.register(modBus);
        ModEffects.EFFECTS.register(modBus);
        modBus.addListener(ModEntities::registerAttributes);
        modBus.addListener(ModItems::addToCreativeTab);
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, ArsenalConfig.SPEC);
        ProfileRegistry.registerDefaults();
        ProfileRegistry.registerProvider(new JujutsuCraftProfileProvider());
        MinecraftForge.EVENT_BUS.register(new CombatEvents());
        MinecraftForge.EVENT_BUS.register(new InjuryEvents());
        MinecraftForge.EVENT_BUS.register(new InjuryRecoveryEvents());
        MinecraftForge.EVENT_BUS.register(new ProfileReloadEvents());
        MinecraftForge.EVENT_BUS.register(new VengeanceEvents());
        LOGGER.info("Arsenal Anomaly initialized");
    }
}
