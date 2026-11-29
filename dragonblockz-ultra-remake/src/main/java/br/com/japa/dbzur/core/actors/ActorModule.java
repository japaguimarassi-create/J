package br.com.japa.dbzur.core.actors;

import br.com.japa.dbzur.DragonBlockZUltraRemake;
import br.com.japa.dbzur.core.progression.ICharacterProgression;
import br.com.japa.dbzur.core.progression.LongStat;
import br.com.japa.dbzur.core.progression.ProgressionCapability;
import br.com.japa.dbzur.core.progression.TrainingService;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumSet;
import java.util.UUID;

public final class ActorModule {
    private static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
        DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, DragonBlockZUltraRemake.MOD_ID);

    public static final RegistryObject<EntityType<ActorEntity>> ACTOR = ENTITY_TYPES.register(
        "actor",
        () -> EntityType.Builder.of(ActorEntity::new, MobCategory.CREATURE)
            .sized(0.68F, 1.95F)
            .clientTrackingRange(12)
            .build("dbzur:actor")
    );

    private ActorModule() {
    }

    public static void register(IEventBus modEventBus) {
        ENTITY_TYPES.register(modEventBus);
    }

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ACTOR.get(), ActorEntity.createAttributes().build());
    }

    public static final class ActorEntity extends PathfinderMob {
        private static final EntityDataAccessor<String> PROFILE_ID =
            SynchedEntityData.defineId(ActorEntity.class, EntityDataSerializers.STRING);
        private static final EntityDataAccessor<Boolean> HOSTILE =
            SynchedEntityData.defineId(ActorEntity.class, EntityDataSerializers.BOOLEAN);
        private UUID allyOwner;
        private boolean allyFollowing = true;

        public ActorEntity(EntityType<? extends ActorEntity> type, Level level) {
            super(type, level);
            setPersistenceRequired();
        }

        public static AttributeSupplier.Builder createAttributes() {
            return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.ATTACK_DAMAGE, 1.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.FOLLOW_RANGE, 16.0D)
                .add(Attributes.ARMOR, 0.0D);
        }

        @Override
        protected void defineSynchedData() {
            super.defineSynchedData();
            entityData.define(PROFILE_ID, "galactic_soldier");
            entityData.define(HOSTILE, false);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15D, true) {
                @Override
                public boolean canUse() {
                    return (ActorEntity.this.isHostile() || ActorEntity.this.isAlly() && allyOwner != null)
                        && super.canUse();
                }

                @Override
                public boolean canContinueToUse() {
                    return (ActorEntity.this.isHostile() || ActorEntity.this.isAlly() && allyOwner != null)
                        && super.canContinueToUse();
                }
            });
            goalSelector.addGoal(2, new FollowOwnerGoal());
            goalSelector.addGoal(6, new RandomStrollGoal(this, 0.9D) {
                @Override
                public boolean canUse() {
                    return !ActorEntity.this.isAlly() && super.canUse();
                }
            });
            goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
            goalSelector.addGoal(8, new RandomLookAroundGoal(this));

            targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true) {
                @Override
                public boolean canUse() {
                    return ActorEntity.this.isHostile() && super.canUse();
                }
            });
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Monster.class, true) {
                @Override
                public boolean canUse() {
                    return ActorEntity.this.isAlly() && allyOwner != null && super.canUse();
                }
            });
            targetSelector.addGoal(3, new HurtByTargetGoal(this) {
                @Override
                public boolean canUse() {
                    return ActorEntity.this.isAlly() && allyOwner != null && super.canUse();
                }
            });
        }

        public boolean configureProfile(String id) {
            return applyProfile(id, true);
        }

        private boolean applyProfile(String id, boolean resetHealth) {
            ActorProfile profile = ActorProfile.find(id).orElse(null);
            if (profile == null) return false;
            entityData.set(PROFILE_ID, profile.id());
            entityData.set(HOSTILE, profile.isEnemy());
            applyAttribute(Attributes.MAX_HEALTH, profile.maxHealth());
            applyAttribute(Attributes.ATTACK_DAMAGE, profile.attackDamage());
            applyAttribute(Attributes.MOVEMENT_SPEED, profile.movementSpeed());
            applyAttribute(Attributes.FOLLOW_RANGE, profile.followRange());
            applyAttribute(Attributes.ARMOR, profile.armor());
            if (!profile.isAlly()) {
                allyOwner = null;
                allyFollowing = true;
            }
            if (resetHealth) setHealth((float) profile.maxHealth());
            return true;
        }

        private void applyAttribute(Attribute attribute, double value) {
            if (!Double.isFinite(value)) return;
            AttributeInstance instance = getAttribute(attribute);
            if (instance != null) instance.setBaseValue(value);
        }

        public String getProfileId() {
            return entityData.get(PROFILE_ID);
        }

        public ActorProfile getProfile() {
            return ActorProfile.find(getProfileId()).orElseGet(() -> ActorProfile.fallback(getProfileId()));
        }

        public boolean isHostile() {
            return entityData.get(HOSTILE);
        }

        public boolean isAlly() {
            return getProfile().isAlly();
        }

        @Override
        public boolean isAlliedTo(Entity entity) {
            if (super.isAlliedTo(entity)) return true;
            if (allyOwner != null && allyOwner.equals(entity.getUUID())) return true;
            return entity instanceof ActorEntity other && allyOwner != null && allyOwner.equals(other.allyOwner);
        }

        @Override
        protected InteractionResult mobInteract(Player player, InteractionHand hand) {
            if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            if (level().isClientSide) return InteractionResult.SUCCESS;
            ActorProfile profile = getProfile();
            if (profile.isMaster()) {
                interactWithMaster(player, profile);
                return InteractionResult.CONSUME;
            }
            if (profile.isAlly()) {
                interactWithAlly(player, profile);
                return InteractionResult.CONSUME;
            }
            if (!profile.isEnemy()) {
                player.sendSystemMessage(Component.literal(profile.dialogue()));
                return InteractionResult.CONSUME;
            }
            return super.mobInteract(player, hand);
        }

        private void interactWithMaster(Player player, ActorProfile profile) {
            if (!player.isShiftKeyDown()) {
                player.sendSystemMessage(Component.literal(profile.displayName() + ": " + profile.dialogue()));
                player.sendSystemMessage(Component.literal(
                    "Lesson: +" + profile.trainingUnits() + " " + profile.trainingStat()
                    + " for " + profile.trainingCost() + " TP. Hold SHIFT and interact to train."
                ));
                return;
            }
            ICharacterProgression progression = player.getCapability(ProgressionCapability.PLAYER).orElse(null);
            if (progression == null) {
                player.sendSystemMessage(Component.literal("Your progression data is not available."));
                return;
            }
            if (progression.getValue(LongStat.POWER_LEVEL) < profile.minimumPower()) {
                player.sendSystemMessage(Component.literal(
                    "You need power level " + profile.minimumPower() + " to learn from this master."
                ));
                return;
            }
            LongStat stat = LongStat.byKey(profile.trainingStat()).orElse(null);
            if (stat == null) {
                player.sendSystemMessage(Component.literal("This master's lesson is not configured correctly."));
                return;
            }
            TrainingService.Result result = TrainingService.train(
                progression, stat, profile.trainingUnits(), profile.trainingCost(), 0L
            );
            player.sendSystemMessage(Component.literal(
                result.success()
                    ? profile.displayName() + " trained your " + stat.key() + ". New value: "
                        + result.resultingValue() + ". TP spent: " + result.cost() + "."
                    : "Training failed: " + result.reason().replace('_', ' ') + "."
            ));
        }

        private void interactWithAlly(Player player, ActorProfile profile) {
            if (allyOwner == null) {
                allyOwner = player.getUUID();
                allyFollowing = true;
                player.sendSystemMessage(Component.literal(
                    profile.displayName() + " joined your team and will follow you. Shift-right-click to make them stay."
                ));
                return;
            }
            if (!allyOwner.equals(player.getUUID())) {
                player.sendSystemMessage(Component.literal(
                    profile.displayName() + " is already travelling with another player."
                ));
                return;
            }
            if (player.isShiftKeyDown()) {
                allyFollowing = !allyFollowing;
                getNavigation().stop();
                player.sendSystemMessage(Component.literal(
                    profile.displayName() + (allyFollowing ? " will follow you." : " will stay here.")
                ));
            } else {
                player.sendSystemMessage(Component.literal(
                    profile.displayName() + (allyFollowing ? " is following you." : " is staying here.")
                ));
            }
        }

        @Override
        public Component getName() {
            return Component.literal(getProfile().displayName());
        }

        @Override
        public void addAdditionalSaveData(CompoundTag tag) {
            super.addAdditionalSaveData(tag);
            tag.putString("ActorProfile", getProfileId());
            tag.putBoolean("AllyFollowing", allyFollowing);
            if (allyOwner != null) tag.putUUID("AllyOwner", allyOwner);
        }

        @Override
        public void readAdditionalSaveData(CompoundTag tag) {
            super.readAdditionalSaveData(tag);
            String id = tag.getString("ActorProfile");
            if (!id.isBlank()) applyProfile(id, false);
            allyOwner = tag.hasUUID("AllyOwner") ? tag.getUUID("AllyOwner") : null;
            allyFollowing = !tag.contains("AllyFollowing") || tag.getBoolean("AllyFollowing");
        }

        @Override
        public Packet<ClientGamePacketListener> getAddEntityPacket() {
            return NetworkHooks.getEntitySpawningPacket(this);
        }

        private Player getAllyOwner() {
            return allyOwner == null ? null : level().getPlayerByUUID(allyOwner);
        }

        private final class FollowOwnerGoal extends Goal {
            private Player owner;

            private FollowOwnerGoal() {
                setFlags(EnumSet.of(Goal.Flag.MOVE));
            }

            @Override
            public boolean canUse() {
                if (!ActorEntity.this.isAlly() || !allyFollowing || allyOwner == null || level().isClientSide) return false;
                owner = getAllyOwner();
                return owner != null && distanceToSqr(owner) > 4.0D;
            }

            @Override
            public boolean canContinueToUse() {
                return ActorEntity.this.isAlly() && allyFollowing && owner != null
                    && owner.isAlive() && distanceToSqr(owner) > 2.25D;
            }

            @Override
            public void tick() {
                if (owner != null && (ActorEntity.this.tickCount % 10 == 0 || getNavigation().isDone())) {
                    getNavigation().moveTo(owner, Math.max(getProfile().movementSpeed() * 1.2D, 0.65D));
                }
            }

            @Override
            public void stop() {
                owner = null;
                getNavigation().stop();
            }
        }
    }
}
