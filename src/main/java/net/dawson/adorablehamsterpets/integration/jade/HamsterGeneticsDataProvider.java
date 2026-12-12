package net.dawson.adorablehamsterpets.integration.jade;

import net.dawson.adorablehamsterpets.AdorableHamsterPets;
import net.dawson.adorablehamsterpets.entity.custom.HamsterEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IServerDataProvider;

enum HamsterGeneticsDataProvider implements IServerDataProvider<EntityAccessor> {
    INSTANCE;

    private static final Identifier UID = Identifier.fromNamespaceAndPath(AdorableHamsterPets.MOD_ID, "hamster_genetics");

    @Override
    public Identifier getUid() {
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, EntityAccessor accessor) {
        if (accessor.getEntity() instanceof HamsterEntity hamster) {
            data.put("HamsterGenome", hamster.getGenome().saveToNbt());
            data.putLong("TotalAgeTicks", hamster.totalAgeTicks);
            data.putInt("AggressionState", hamster.getAggressionState().ordinal());
            data.putBoolean("RedstoneFevered", hamster.hasRedstoneFever());
            data.putInt("RedstoneFeverRecoveryStage", hamster.getRedstoneFeverRecoveryStage());
            data.putInt("AcornFluteSuccessfulMounts", hamster.getFluteProgressState().getSuccessfulMounts());
        }
    }
}
