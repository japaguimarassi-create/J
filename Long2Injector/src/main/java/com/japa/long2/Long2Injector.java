package com.japa.long2;

import com.japa.long2.config.Long2Config;
import com.japa.long2.core.Long128;
import com.japa.long2.runtime.Long2Runtime;
import com.japa.long2.scan.StartupCompatibilityScanner;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(Long2Injector.MOD_ID)
public final class Long2Injector {
    public static final String MOD_ID = "long2injector";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public Long2Injector() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Long2Config.SPEC);
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(this::onCommonSetup);
        MinecraftForge.EVENT_BUS.register(new RuntimeCompatibilityService());
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        applyConfiguredDefault();
        if (Long2Config.STARTUP_SCAN.get()) {
            event.enqueueWork(StartupCompatibilityScanner::scanInstalledMods);
        }
        LOGGER.info("Long² startup initialized: discovery={}, runtimeAdapters={}, mode={}",
                Long2Config.STARTUP_SCAN.get(), Long2Config.RUNTIME_ADAPTERS.get(), Long2Config.MODE.get());
    }

    public static void applyConfiguredDefault() {
        try {
            long high = Long.parseLong(Long2Config.INITIAL_HIGH.get().trim());
            long low = Long.parseLong(Long2Config.INITIAL_LOW.get().trim());
            Long2Runtime.setDefaultValue(new Long128(high, low));
        } catch (NumberFormatException ex) {
            LOGGER.error("Invalid Long² default words; using zero", ex);
            Long2Runtime.setDefaultValue(Long128.ZERO);
        }
    }
}
