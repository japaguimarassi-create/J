package br.com.japa.dbzur.core.actors;

import br.com.japa.dbzur.DragonBlockZUltraRemake;
import br.com.japa.dbzur.core.universe.PlanetaryBodyEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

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
                    return ActorEntity.this.isHostile() && super.canUse();
                }

                @Override
                public boolean canContinueToUse() {
                    return ActorEntity.this.isHostile() && super.canContinueToUse();
                }
            });
            goalSelector.addGoal(6, new RandomStrollGoal(this, 0.9D));
            goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
            goalSelector.addGoal(8, new RandomLookAroundGoal(this));
            targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true) {
                @Override
                public boolean canUse() {
                    return ActorEntity.this.isHostile() && super.canUse();
                }
            });
        }

        public boolean configureProfile(String id) {
            return applyProfile(id, true);
        }

        private boolean applyProfile(String id, boolean resetHealth) {
            ActorProfile profile = ActorProfile.find(id).orElse(null);
            if (profile == null) {
                return false;
            }
            entityData.set(PROFILE_ID, profile.id());
            entityData.set(HOSTILE, profile.hostile());
            applyAttribute(Attributes.MAX_HEALTH, profile.maxHealth());
            applyAttribute(Attributes.ATTACK_DAMAGE, profile.attackDamage());
            applyAttribute(Attributes.MOVEMENT_SPEED, profile.movementSpeed());
            applyAttribute(Attributes.FOLLOW_RANGE, profile.followRange());
            applyAttribute(Attributes.ARMOR, profile.armor());
            if (resetHealth) {
                setHealth((float) profile.maxHealth());
            }
            return true;
        }

        private void applyAttribute(Attribute attribute, double value) {
            if (!Double.isFinite(value)) {
                return;
            }
            AttributeInstance instance = getAttribute(attribute);
            if (instance != null) {
                instance.setBaseValue(value);
            }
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

        @Override
        protected InteractionResult mobInteract(Player player, InteractionHand hand) {
            if (!level().isClientSide && !isHostile()) {
                player.sendSystemMessage(Component.literal(getProfile().dialogue()));
                return InteractionResult.CONSUME;
            }
            return super.mobInteract(player, hand);
        }

        @Override
        public Component getName() {
            return Component.literal(getProfile().displayName());
        }

        @Override
        public void addAdditionalSaveData(CompoundTag tag) {
            super.addAdditionalSaveData(tag);
            tag.putString("ActorProfile", getProfileId());
        }

        @Override
        public void readAdditionalSaveData(CompoundTag tag) {
            super.readAdditionalSaveData(tag);
            String id = tag.getString("ActorProfile");
            if (!id.isBlank()) {
                applyProfile(id, false);
            }
        }

        @Override
        public Packet<ClientGamePacketListener> getAddEntityPacket() {
            return NetworkHooks.getEntitySpawningPacket(this);
        }
    }
}
