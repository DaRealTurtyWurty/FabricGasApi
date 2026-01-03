package dev.turtywurty.gasapi.api.storage.item;

import dev.turtywurty.gasapi.api.GasVariant;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.base.ExtractionOnlyStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public class FullItemGasStorage implements ExtractionOnlyStorage<GasVariant>, SingleSlotStorage<GasVariant> {
    private final ContainerItemContext context;
    private final Item fullItem;
    private final Function<ItemVariant, ItemVariant> fullToEmptyMapping;
    private final GasVariant containedGas;
    private final long containedAmount;

    public FullItemGasStorage(ContainerItemContext context, Item fullItem, GasVariant containedGas, long containedAmount) {
        this(context, fullVariant -> ItemVariant.of(fullItem, fullVariant.getComponentsPatch()), containedGas, containedAmount);
    }

    public FullItemGasStorage(ContainerItemContext context, Function<ItemVariant, ItemVariant> fullToEmptyMapping, GasVariant containedGas, long containedAmount) {
        StoragePreconditions.notBlankNotNegative(containedGas, containedAmount);

        this.context = context;
        this.fullItem = context.getItemVariant().getItem();
        this.fullToEmptyMapping = fullToEmptyMapping;
        this.containedGas = containedGas;
        this.containedAmount = containedAmount;
    }

    @Override
    public long extract(GasVariant resource, long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notBlankNotNegative(resource, maxAmount);

        if(!context.getItemVariant().isOf(fullItem)) return 0;

        if(resource.equals(containedGas) && maxAmount >= containedAmount) {
            ItemVariant emptyItem = fullToEmptyMapping.apply(context.getItemVariant());
            if(context.exchange(emptyItem, 1, transaction) == 1) {
                return containedAmount;
            }
        }

        return 0;
    }

    @Override
    public boolean isResourceBlank() {
        return getResource().isBlank();
    }

    @Override
    public GasVariant getResource() {
        return context.getItemVariant().isOf(fullItem) ? containedGas : GasVariant.blank();
    }

    @Override
    public long getAmount() {
        return context.getItemVariant().isOf(fullItem) ? containedAmount : 0;
    }

    @Override
    public long getCapacity() {
        return getAmount();
    }

    @Override
    public String toString() {
        return "FullItemGasStorage{" +
                "context=" + context +
                ", fullItem=" + fullItem +
                ", containedGas=" + containedGas +
                ", containedAmount=" + containedAmount +
                '}';
    }
}
