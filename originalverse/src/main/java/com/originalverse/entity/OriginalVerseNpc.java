package com.originalverse.entity;

import com.originalverse.network.NetworkHandler;
import com.originalverse.npc.NpcCatalog;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import java.util.List;

public final class OriginalVerseNpc extends PathfinderMob {
    private static final EntityDataAccessor<String> ARCHETYPE =
            SynchedEntityData.defineId(OriginalVerseNpc.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> VARIANT =
            SynchedEntityData.defineId(OriginalVerseNpc.class, EntityDataSerializers.STRING);

    public OriginalVerseNpc(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0)
                .add(Attributes.MOVEMENT_SPEED, 0.20)
                .add(Attributes.FOLLOW_RANGE, 18.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.35);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ARCHETYPE, "frontier_guard");
        this.entityData.define(VARIANT, "watch");
    }

    public void setArchetype(String id) {
        NpcCatalog.Definition definition = NpcCatalog.find(id);
        if (definition == null) definition = NpcCatalog.find("frontier_guard");
        this.entityData.set(ARCHETYPE, definition.id());
        this.entityData.set(VARIANT, definition.skinVariant());
        this.setCustomName(Component.literal(definition.name()));
        this.setCustomNameVisible(true);
    }

    public String getArchetype() { return this.entityData.get(ARCHETYPE); }
    public String getSkinVariant() { return this.entityData.get(VARIANT); }

    @Override
    protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("originalverse_npc", getArchetype());
        tag.putString("originalverse_npc_skin", getSkinVariant());
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setArchetype(tag.getString("originalverse_npc"));
        if (tag.contains("originalverse_npc_skin")) this.entityData.set(VARIANT, tag.getString("originalverse_npc_skin"));
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (!this.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
            NetworkHandler.openNpcMenu(serverPlayer, this, NpcCatalog.actions(getArchetype()));
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }
}
