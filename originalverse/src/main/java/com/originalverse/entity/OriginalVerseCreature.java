package com.originalverse.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class OriginalVerseCreature extends Zombie implements GeoEntity {
    private static final EntityDataAccessor<String> CREATURE_ID =
            SynchedEntityData.defineId(OriginalVerseCreature.class, EntityDataSerializers.STRING);
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.originalverse.creature.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.originalverse.creature.walk");
    private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("animation.originalverse.creature.attack");
    private static final RawAnimation HURT = RawAnimation.begin().thenPlay("animation.originalverse.creature.hurt");
    private static final RawAnimation SPECIAL = RawAnimation.begin().thenPlay("animation.originalverse.creature.special");
    private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);
    private int bossWindup = -1;

    public OriginalVerseCreature(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "locomotion", 3, state ->
                state.setAndContinue(state.isMoving() ? WALK : IDLE)));
        controllers.add(new AnimationController<>(this, "actions", 0, state -> PlayState.STOP)
                .triggerableAnim("attack", ATTACK)
                .triggerableAnim("hurt", HURT)
                .triggerableAnim("special", SPECIAL));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.animationCache;
    }


    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, SpawnGroupData groupData,
                                        CompoundTag dataTag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, spawnType, groupData, dataTag);
        if (spawnType == MobSpawnType.NATURAL || spawnType == MobSpawnType.CHUNK_GENERATION) {
            String biome = level.getBiome(blockPosition()).unwrapKey()
                    .map(key -> key.location().getPath()).orElse("plains");
            setCreatureId(selectNaturalArchetype(biome, random));
        }
        return result;
    }

    private static String selectNaturalArchetype(String biome, RandomSource random) {
        String[] options;
        if (biome.contains("desert") || biome.contains("badlands")) {
            options = new String[]{"cinder_mite", "drakelet", "ironback_grazer"};
        } else if (biome.contains("savanna")) {
            options = new String[]{"cinder_mite", "drakelet", "ironback_grazer"};
        } else if (biome.contains("dark_forest") || biome.contains("swamp") || biome.contains("mushroom")) {
            options = new String[]{"spore_walker", "hollow_stalker", "thorn_crawler"};
        } else if (biome.contains("forest") || biome.contains("jungle") || biome.contains("taiga")) {
            options = new String[]{"thorn_crawler", "spore_walker", "lumen_moth", "glass_stag"};
        } else if (biome.contains("meadow") || biome.contains("flower") || biome.contains("plains")) {
            options = new String[]{"lumen_moth", "glass_stag", "echo_wisp"};
        } else if (biome.contains("windswept") || biome.contains("jagged") || biome.contains("frozen")
                || biome.contains("stony") || biome.contains("snowy")) {
            options = new String[]{"storm_ray", "glass_stag", "resonant_beetle"};
        } else if (biome.contains("cave") || biome.contains("deep_dark")) {
            options = new String[]{"resonant_beetle", "hollow_stalker", "echo_wisp"};
        } else {
            options = new String[]{"cinder_mite", "echo_wisp", "thorn_crawler"};
        }
        return options[random.nextInt(options.length)];
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(CREATURE_ID, "cinder_mite");
    }

    public String getCreatureId() { return this.entityData.get(CREATURE_ID); }

    public void setCreatureId(String id) {
        CreatureCatalog.Definition definition = CreatureCatalog.find(id);
        if (definition == null) definition = CreatureCatalog.find("cinder_mite");
        this.entityData.set(CREATURE_ID, definition.id());
        this.setCustomName(net.minecraft.network.chat.Component.literal(definition.name()));
        this.setCustomNameVisible(definition.boss());
        AttributeInstance health = getAttribute(Attributes.MAX_HEALTH);
        AttributeInstance damage = getAttribute(Attributes.ATTACK_DAMAGE);
        AttributeInstance speed = getAttribute(Attributes.MOVEMENT_SPEED);
        double maxHealth = definition.boss() ? 110.0 : "large".equals(definition.size()) ? 42.0
                : "small".equals(definition.size()) ? 12.0 : 25.0;
        double attack = definition.boss() ? 13.0 : "large".equals(definition.size()) ? 7.0
                : "small".equals(definition.size()) ? 2.5 : 4.5;
        if (health != null) {
            health.setBaseValue(maxHealth);
            setHealth((float) maxHealth);
        }
        if (damage != null) damage.setBaseValue(attack);
        if (speed != null) speed.setBaseValue(definition.boss() ? 0.19 : 0.24);
        refreshDimensions();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        CreatureCatalog.Definition definition = CreatureCatalog.find(getCreatureId());
        if (definition == null) return super.getDimensions(pose);
        return switch (definition.size()) {
            case "small" -> EntityDimensions.scalable(0.55F, 0.85F);
            case "large" -> EntityDimensions.scalable(1.25F, 2.35F);
            case "boss" -> EntityDimensions.scalable(1.75F, 3.3F);
            default -> super.getDimensions(pose);
        };
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("originalverse_creature", getCreatureId());
        tag.putInt("originalverse_boss_windup", bossWindup);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setCreatureId(tag.getString("originalverse_creature"));
        bossWindup = tag.getInt("originalverse_boss_windup");
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity entity) {
        boolean hit = super.doHurtTarget(entity);
        if (hit && !level().isClientSide) this.triggerAnim("actions", "attack");
        if (hit && entity instanceof LivingEntity target) {
            switch (getCreatureId()) {
                case "cinder_mite", "ash_colossus" -> target.setSecondsOnFire(3);
                case "spore_walker", "mycelial_ancestor" -> target.addEffect(new MobEffectInstance(MobEffects.POISON, 70, 0));
                case "glass_stag", "prism_matriarch" -> target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 0));
                case "trench_maw", "abyssal_leviathan" -> target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 70, 0));
                case "rift_hound", "fracture_regent", "void_sentinel" ->
                        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 35, 1));
                case "storm_ray", "storm_herald" -> target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 18, 0));
                default -> { }
            }
        }
        return hit;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean damaged = super.hurt(source, amount);
        if (damaged && !level().isClientSide) this.triggerAnim("actions", "hurt");
        return damaged;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || !(level() instanceof ServerLevel serverLevel)) return;
        CreatureCatalog.Definition definition = CreatureCatalog.find(getCreatureId());
        if (definition == null || !definition.boss()) return;
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive() || distanceToSqr(target) > 64.0) {
            bossWindup = -1;
            return;
        }
        if (bossWindup < 0 && tickCount % 100 == 0) {
            bossWindup = 18;
            this.triggerAnim("actions", "special");
            serverLevel.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.2, getZ(), 18, 1.0, 0.2, 1.0, 0.06);
            serverLevel.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + 0.3, target.getZ(), 12, 0.5, 0.25, 0.5, 0.03);
        } else if (bossWindup > 0) {
            bossWindup--;
            if (bossWindup == 0) {
                AABB area = getBoundingBox().inflate(4.5, 2.0, 4.5);
                for (LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, area,
                        living -> living != this && living.isAlive() && !(living instanceof OriginalVerseCreature)
                                && !(living instanceof OriginalVerseNpc))) {
                    victim.hurt(damageSources().mobAttack(this), 7.0F);
                    victim.knockback(0.8, victim.getX() - getX(), victim.getZ() - getZ());
                }
                serverLevel.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.5, getZ(), 2, 1.3, 0.5, 1.3, 0.0);
                bossWindup = -1;
            }
        }
    }
}
