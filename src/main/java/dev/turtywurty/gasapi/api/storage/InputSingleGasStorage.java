package dev.turtywurty.gasapi.api.storage;

import dev.turtywurty.gasapi.api.GasVariant;

import java.util.function.Predicate;

public class InputSingleGasStorage extends PredicateSingleGasStorage {
    public InputSingleGasStorage(long capacity, Predicate<GasVariant> canInsert) {
        super(capacity, canInsert, $ -> false);
    }

    public InputSingleGasStorage(long capacity) {
        this(capacity, $ -> true);
    }
}
