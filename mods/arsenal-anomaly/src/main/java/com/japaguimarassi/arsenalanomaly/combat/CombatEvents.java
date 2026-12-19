package com.japaguimarassi.arsenalanomaly.combat;

import com.japaguimarassi.arsenalanomaly.config.ArsenalConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;

public final class CombatEvents {
    private static final String ENERGY_TAG = "arsenalanomaly_cursed_energy";
    private static final String LAST_HIT_TAG = "arsenalanomaly_last_melee_hit";
    private static final String COMBO_TAG = "arsenalanomaly_melee_combo";
    private static final String JJK_MOD_ID = "jujutsucraft";

    public static boolean isJjkLoaded() {
        return ModList.get().isLoaded(JJK_MOD_ID);
    }

    public static boolean imbuementAvailable() {
        return isJjkLoaded() && ArsenalConfig.JJK_IMBUEMENT_ENABLED.get();
    }

    @SubscribeEvent
    public void onPlayerAttack(AttackEntityEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || !(event.getTarget() instanceof LivingEntity target)
                || player.isSpectator() || !player.isAlive()) {
            return;
        }
        if (!player.getMainHandItem().isEmpty()) {
            return;
        }

        event.setCanceled(true);
        long now = player.level().getGameTime();
        var data = player.getPersistentData();
        long last = data.getLong(LAST_HIT_TAG);
        if (now - last < 7L) {
            return;
        }
        int combo = now - last <= 28L ? Math.min(4, data.getInt(COMBO_TAG) + 1) : 1;
        data.putLong(LAST_HIT_TAG, now);
        data.putInt(COMBO_TAG, combo);

        float damage = 2.0F + (combo - 1) * 0.45F;
        if (imbuementAvailable() && spendEnergy(player)) {
            damage *= (float) ArsenalConfig.CURSED_DAMAGE_MULTIPLIER.get().doubleValue();
            player.displayClientMessage(Component.translatable("message.arsenalanomaly.cursed_imbued", energy(player)), true);
        }
        target.hurt(player.damageSources().playerAttack(player), damage);
        player.swing(InteractionHand.MAIN_HAND, true);
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide || !imbuementAvailable()) {
            return;
        }
        Player player = event.player;
        if (player.tickCount % 20 != 0) {
            return;
        }
        int cap = ArsenalConfig.CURSED_ENERGY_CAPACITY.get();
        int current = energy(player);
        if (current < cap) {
            player.getPersistentData().putInt(ENERGY_TAG, Math.min(cap, current + 1));
        }
    }

    public static boolean spendEnergy(Player player) {
        if (!imbuementAvailable()) {
            return false;
        }
        int cost = ArsenalConfig.CURSED_ENERGY_COST.get();
        int current = energy(player);
        if (current < cost) {
            return false;
        }
        player.getPersistentData().putInt(ENERGY_TAG, current - cost);
        return true;
    }

    public static int energy(Player player) {
        int cap = ArsenalConfig.CURSED_ENERGY_CAPACITY.get();
        if (!player.getPersistentData().contains(ENERGY_TAG)) {
            player.getPersistentData().putInt(ENERGY_TAG, cap);
        }
        return Math.max(0, Math.min(cap, player.getPersistentData().getInt(ENERGY_TAG)));
    }
}
