package com.japa.long2.client;

import com.japa.long2.Long2Injector;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = Long2Injector.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class Long2Client {
    private static final KeyMapping OPEN_CONFIG =
            new KeyMapping("key.long2injector.config", GLFW.GLFW_KEY_K, "key.categories.misc");

    private Long2Client() {}

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_CONFIG);
    }

    @Mod.EventBusSubscriber(modid = Long2Injector.MOD_ID, value = Dist.CLIENT)
    public static final class ClientEvents {
        private ClientEvents() {}

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase == TickEvent.Phase.END && OPEN_CONFIG.consumeClick()) {
                Minecraft minecraft = Minecraft.getInstance();
                if (minecraft.screen == null) minecraft.setScreen(new Long2ConfigScreen());
            }
        }

        @SubscribeEvent
        public static void onScreenInit(ScreenEvent.Init.Post event) {
            if (event.getScreen() instanceof PauseScreen screen) {
                int x = screen.width / 2 - 100;
                int y = screen.height - 30;
                Button button = Button.builder(
                        net.minecraft.network.chat.Component.literal("Long² Injector"),
                        ignored -> Minecraft.getInstance().setScreen(new Long2ConfigScreen()))
                        .bounds(x, y, 200, 20).build();
                event.addListener(button);
            }
        }
    }
}
