package com.japaguimarassi.arsenalanomaly.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

public final class ArsenalNpc extends PathfinderMob {
    private final Faction faction;

    public ArsenalNpc(EntityType<? extends ArsenalNpc> type, Level level, Faction faction) {
        super(type, level);
        this.faction = faction;
        setPersistenceRequired();
        setCustomName(Component.literal(faction == Faction.BANDIT ? "Bandit" : "Police"));
        setCustomNameVisible(true);
    }

    public Faction getFaction() {
        return faction;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.1);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, faction == Faction.POLICE ? 1.15 : 1.1, true));
        goalSelector.addGoal(7, new RandomStrollGoal(this, 0.8));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(9, new RandomLookAroundGoal(this));

        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(
                this,
                ArsenalNpc.class,
                10,
                true,
                false,
                target -> target.getFaction() != faction
        ));

        if (faction == Faction.BANDIT) {
            targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(
                    this,
                    Player.class,
                    10,
                    true,
                    false,
                    player -> !player.isCreative() && !player.isSpectator()
            ));
        }
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (target instanceof ArsenalNpc npc && npc.getFaction() == faction) {
            return false;
        }
        if (target instanceof Player player && faction == Faction.POLICE
                && !player.getLastHurtMobTimestampEquals(tickCount)) {
            return super.canAttack(target);
        }
        return super.canAttack(target);
    }
}
