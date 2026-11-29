package br.com.japa.dbzur.core.progression;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;

public final class ProgressionCapability {
    public static final Capability<ICharacterProgression> PLAYER =
        CapabilityManager.get(new CapabilityToken<>() {
        });

    private ProgressionCapability() {
    }

    public static void register(RegisterCapabilitiesEvent event) {
        event.register(ICharacterProgression.class);
    }
}
