package dev.turtywurty.gasapi.api.storage;

import dev.turtywurty.gasapi.api.GasVariant;

import java.util.function.Predicate;

public class PredicateSingleGasStorage extends SingleGasStorage {
    private final long capacity;
    private final Predicate<GasVariant> canInsert;
    private final Predicate<GasVariant> canExtract;

    public PredicateSingleGasStorage(long capacity, Predicate<GasVariant> canInsert, Predicate<GasVariant> canExtract) {
        this.capacity = capacity;
        this.canInsert = canInsert;
        this.canExtract = canExtract;
    }

    public PredicateSingleGasStorage(long capacity, Predicate<GasVariant> isValid) {
        this(capacity, isValid, isValid);
    }

    @Override
    protected long getCapacity(GasVariant variant) {
        return this.capacity;
    }

    @Override
    protected boolean canInsert(GasVariant variant) {
        return super.canInsert(variant) && this.canInsert.test(variant);
    }

    @Override
    protected boolean canExtract(GasVariant variant) {
        return super.canExtract(variant) && this.canExtract.test(variant);
    }
}
