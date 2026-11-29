package br.com.japa.dbzur.core.universe;

import br.com.japa.dbzur.DragonBlockZUltraRemake;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class PlanetaryBodyEntity extends Entity {
    private static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
        DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, DragonBlockZUltraRemake.MOD_ID);
    private static final EntityDataAccessor<String> PLANET_ID =
        SynchedEntityData.defineId(PlanetaryBodyEntity.class, EntityDataSerializers.STRING);

    public static final RegistryObject<EntityType<PlanetaryBodyEntity>> TYPE = ENTITY_TYPES.register(
        "planetary_body",
        () -> EntityType.Builder.of(PlanetaryBodyEntity::new, MobCategory.MISC)
            .sized(4.0F, 4.0F)
            .clientTrackingRange(64)
            .updateInterval(20)
            .build("dbzur:planetary_body")
    );

    public PlanetaryBodyEntity(EntityType<? extends PlanetaryBodyEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
        setInvulnerable(true);
    }

    public static void register(IEventBus bus) {
        ENTITY_TYPES.register(bus);
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(PLANET_ID, "earth_like");
    }

    public String getPlanetId() {
        return entityData.get(PLANET_ID);
    }

    public boolean setPlanetId(String id) {
        if (id == null || !id.matches("[a-z0-9_./-]{1,96}")) {
            return false;
        }
        entityData.set(PLANET_ID, id);
        return true;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setPlanetId(tag.getString("PlanetId"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putString("PlanetId", getPlanetId());
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 4096.0D * 4096.0D;
    }
}
