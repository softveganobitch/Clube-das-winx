package fadas;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

/** Clone ilusório da fada: anda, olha em volta e gesticula. */
public class Ilusao extends PathfinderMob {
    private static final EntityDataAccessor<Optional<UUID>> DONO =
            SynchedEntityData.defineId(Ilusao.class, EntityDataSerializers.OPTIONAL_UUID);

    public Ilusao(EntityType<? extends Ilusao> tipo, Level level) { super(tipo, level); }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.28);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(DONO, Optional.empty());
    }

    public void setDono(UUID id) { entityData.set(DONO, Optional.of(id)); }

    public UUID getDono() { return entityData.get(DONO).orElse(getUUID()); }

    @Override
    public void aiStep() {
        updateSwingTime();
        super.aiStep();
    }
}
