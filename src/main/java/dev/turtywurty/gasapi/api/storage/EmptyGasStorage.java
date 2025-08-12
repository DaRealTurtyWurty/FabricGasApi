package dev.turtywurty.gasapi.api.storage;

import dev.turtywurty.gasapi.api.GasVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

public class EmptyGasStorage extends SingleGasStorage {
    public static final EmptyGasStorage INSTANCE = new EmptyGasStorage();

    @Override
    protected long getCapacity(GasVariant variant) {
        return 0;
    }

    @Override
    public long insert(GasVariant insertedVariant, long maxAmount, TransactionContext transaction) {
        return 0;
    }

    @Override
    public long extract(GasVariant extractedVariant, long maxAmount, TransactionContext transaction) {
        return 0;
    }

    @Override
    public long getAmount() {
        return 0;
    }

    @Override
    public boolean supportsInsertion() {
        return false;
    }

    @Override
    public boolean supportsExtraction() {
        return false;
    }
}
