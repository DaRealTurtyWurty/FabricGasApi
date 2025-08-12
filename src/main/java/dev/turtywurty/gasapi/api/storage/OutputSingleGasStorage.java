package dev.turtywurty.gasapi.api.storage;

import dev.turtywurty.gasapi.api.GasVariant;

import java.util.function.Predicate;

public class OutputSingleGasStorage extends PredicateSingleGasStorage {
    public OutputSingleGasStorage(long capacity, Predicate<GasVariant> canExtract) {
        super(capacity, $ -> false, canExtract);
    }

    public OutputSingleGasStorage(long capacity) {
        this(capacity, $ -> true);
    }
}
