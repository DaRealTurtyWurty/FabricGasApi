package dev.turtywurty.gasapi.api.storage;

import dev.turtywurty.gasapi.api.GasVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleVariantStorage;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;

import java.util.Objects;

public abstract class SingleGasStorage extends SingleVariantStorage<GasVariant> {
    public static SingleGasStorage withFixedCapacity(long capacity, Runnable onChange) {
        StoragePreconditions.notNegative(capacity);
        Objects.requireNonNull(onChange, "onChange may not be null");

        return new SingleGasStorage() {
            @Override
            protected long getCapacity(GasVariant variant) {
                return capacity;
            }

            @Override
            protected void onFinalCommit() {
                onChange.run();
            }
        };
    }

    @Override
    protected GasVariant getBlankVariant() {
        return GasVariant.blank();
    }

    public void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup wrapperLookup) {
        SingleVariantStorage.readNbt(this, GasVariant.CODEC, GasVariant::blank, nbt, wrapperLookup);
    }

    public void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup wrapperLookup) {
        SingleVariantStorage.writeNbt(this, GasVariant.CODEC, nbt, wrapperLookup);
    }
}
